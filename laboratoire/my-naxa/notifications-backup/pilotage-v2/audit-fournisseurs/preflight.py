"""Préflight hors ligne du hub. Aucun SDK, jeton, envoi, accès au stockage ou appel IAM."""
from dataclasses import dataclass
from pathlib import Path
import json
from uuid import UUID


class Closed(ValueError):
    pass


def check(ok):
    if not ok:
        raise Closed("relecture obligatoire")


FCM = "https://www.googleapis.com/auth/firebase.messaging"
CREATE = "cloudmessaging.messages.create"
DRIVE = "https://www.googleapis.com/auth/drive.file"
# Le registre et ce verrou sont revus ensemble. Ne pas découvrir de projets automatiquement.
PINS = {
    "Services": [
        "naxa-services",
        "cm.naxa.naxaservices"
    ],
    "WideMeet": [
        "naxameet",
        "cm.naxa.widemeet"
    ],
    "Jobly": [
        "jobly-276db",
        "com.jobly.android"
    ],
    "BootiK": [
        "bootik-819ae",
        "cm.naxa.bootik"
    ],
    "NAXA+": [
        "naxatechnologie",
        "cm.naxa.app"
    ],
    "Loyable": [
        "loyable-5a66e",
        "cm.naxa.loyable"
    ],
    "Kiosko": [
        "kiosko-675fb",
        "cm.naxa.kiosko"
    ],
    "GrillaD": [
        "grillad",
        "cm.naxa.grillad"
    ]
}
DRIVE_APPS = frozenset(("Kiosko", "GrillaD", "NAXA+", "Loyable"))


def load_metadata():
    data = json.loads(Path(__file__).with_name("registre.json").read_text("utf-8"))
    check(data["version"] == 1 and data["mode"] == "metadata_only")
    check(data["sender"] == dict(project=None, service_account=None, effective_iam=None,
                                 workload_binding=None, scope=FCM, target_permission=CREATE,
                                 delivery_enabled=False))
    rows = data["products"]
    check(len(rows) == len(PINS) and {r["app"] for r in rows} == set(PINS))
    for row in rows:
        name = row["app"]
        check([row["project"], row["android"]] == PINS[name])
        check(row["central_binding"] is None and row["current_registration"] is None)
        drv = row["drive"]
        check((drv is not None) == (name in DRIVE_APPS))
        if drv is not None:
            check(drv["scope"] == DRIVE and drv["transfer_enabled"] is False)
            check(drv["oauth_client_verified_now"] is None and drv["user_consent_verified_now"] is None)
    return {row["app"]: row for row in rows}


@dataclass(frozen=True)
class GrantReview:
    """Constats agrégés d'un contrôleur IAM, jamais des valeurs de jetons."""
    target: str
    sender_verified: bool
    workload_bound: bool
    sender_api: bool
    project_exclusive: bool
    effective_permissions: frozenset | None
    inherited_or_conditional_unresolved: bool
    custom_role_supported: bool


def review(app, record):
    row = load_metadata().get(app)
    check(row and row["project"] == record.target)
    # Aucune fabrication d'un binding à partir d'une validation passée.
    if record.inherited_or_conditional_unresolved is not False or record.effective_permissions is None:
        return "inspect_policy"
    if not all(x is True for x in (record.sender_verified, record.workload_bound,
                                   record.sender_api, record.project_exclusive)):
        return "inspect_sender_and_target"
    if record.effective_permissions == frozenset({CREATE}):
        return "reuse_subject_to_review"
    if record.effective_permissions:
        return "stop_unexpected_rights"
    return "plan_create_only_binding" if record.custom_role_supported is True else "stop_role_review"


@dataclass(frozen=True)
class ProductBinding:
    # Valeurs synthétiques, fournies par le port produit. Ne pas transmettre au hub.
    project: str
    package: str
    organisation: str
    site: str
    subject: str
    session: str
    installation: str
    generation: int
    workspace: str
    language: str
    preference_revision: int
    registration_revision: int


@dataclass(frozen=True)
class Delivery:
    binding: ProductBinding
    delivery: str
    kind: str
    notice: str
    expires: int


def wide_preview(reserved, current, *, now, consent, permission, channel, authorized, unread,
                 signed_in, pending, session_bound, provider_can_shorten_ttl):
    """Projection du seul message de données Android, après relecture locale par WideMeet.
    'pending' exige la réservation atomique du produit, jamais un accusé du hub.
    Sans identifiant d'installation utilisable par FCM, ce résultat est non expédiable.
    """
    check(type(reserved) is Delivery and reserved == current and type(current) is Delivery)
    b = current.binding
    row = load_metadata()["WideMeet"]
    check(type(b) is ProductBinding and b.project == row["project"] and b.package == row["android"])
    check(all(isinstance(x, str) and x.strip() for x in (
        b.organisation, b.site, b.subject, b.session, b.installation, b.workspace, b.language,
        current.notice, current.kind)))
    check(all(type(n) is int and n > 0 for n in (b.generation, b.preference_revision, b.registration_revision)))
    check(all(x is True for x in (consent, permission, channel, authorized, unread,
                                  signed_in, pending, session_bound)))
    check(type(now) is int and type(current.expires) is int and 0 < now < current.expires)
    ttl = min(120, current.expires - now)
    # Le transport historique envoie 120 s fixes. Refuser sa réutilisation si le bail est plus court.
    check(ttl == 120 or provider_can_shorten_ttl is True)
    try:
        check(type(current.delivery) is str and str(UUID(current.delivery)) == current.delivery)
        check(UUID(current.delivery).int != 0 and current.delivery != current.notice)
    except (TypeError, ValueError, AttributeError):
        raise Closed("référence non admissible") from None
    return {"data": {"app_id": "WIDEMEET", "notification_id": current.delivery},
            "android": {"ttl": str(ttl) + "s"}}


@dataclass(frozen=True)
class ArchiveBinding:
    app: str
    organisation: str
    site: str
    owner: str
    profile: str
    google_account: str
    oauth_client: str
    consent_generation: int
    folder: str
    archive_format: str
    version: str
    key_domain: str


def drive_review(approved, current, *, scopes, consent, owner_authorized, format_verified,
                 authenticated_encryption, operation, confirmed=False):
    """Compare les références opaques du produit avant une opération, sans les exporter."""
    check(type(approved) is ArchiveBinding and type(current) is ArchiveBinding and approved == current)
    row = load_metadata().get(current.app)
    check(row and row["drive"] and scopes == frozenset({DRIVE}))
    check(all(x is True for x in (consent, owner_authorized, format_verified, authenticated_encryption)))
    check(type(current.consent_generation) is int and current.consent_generation > 0)
    check(all(isinstance(value, str) and value.strip() for k, value in vars(current).items()
              if k != "consent_generation"))
    check(operation in ("preview", "backup", "restore"))
    check(operation != "restore" or confirmed is True)
    return "review_only"
