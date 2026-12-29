"""Cas isolés, aucune dépendance réseau. Lancer depuis ce dossier sur le banc réservé."""
import unittest
from dataclasses import replace
from preflight import (ArchiveBinding, Closed, CREATE, DRIVE, Delivery, GrantReview, ProductBinding,
                       drive_review, load_metadata, review, wide_preview)


class Review(unittest.TestCase):
    def test_plan_closed(self):
        reg = load_metadata()
        self.assertEqual(len({x["project"] for x in reg.values()}), 8)
        self.assertEqual({k for k, x in reg.items() if x["drive"]}, {"NAXA+", "Loyable", "GrillaD", "Kiosko"})
        for app, row in reg.items():
            a = GrantReview(row["project"], True, True, True, True, None, False, True)
            self.assertEqual(review(app, a), "inspect_policy")
            self.assertEqual(review(app, replace(a, effective_permissions=frozenset())), "plan_create_only_binding")
            b = replace(a, effective_permissions=frozenset({CREATE}))
            self.assertEqual(review(app, b), "reuse_subject_to_review")
            self.assertEqual(review(app, replace(b, workload_bound=False)), "inspect_sender_and_target")
            self.assertEqual(review(app, replace(b, project_exclusive=False)), "inspect_sender_and_target")
            self.assertEqual(review(app, replace(b, inherited_or_conditional_unresolved=True)), "inspect_policy")
            self.assertEqual(review(app, replace(b, effective_permissions={CREATE, "iam.other"})), "stop_unexpected_rights")
            with self.assertRaises(Closed):
                review("fixture-unlisted", b)
            with self.assertRaises(Closed):
                review(app, replace(b, target="fixture-other"))

    def test_widemeet_code12(self):
        b = ProductBinding("naxameet","cm.naxa.widemeet","fixture-o","fixture-s","fixture-a",
                           "fixture-session","fixture-install",1,"fixture-w","fr",1,1)
        d = Delivery(b, "00000000-0000-4000-8000-000000000001", "fixture-kind", "fixture-k", 1120)
        args = dict(now=1000, consent=True, permission=True, channel=True, authorized=True, unread=True,
                    signed_in=True, pending=True, session_bound=True, provider_can_shorten_ttl=False)
        self.assertEqual(wide_preview(d, d, **args),
                         {"android":{"ttl":"120s"},"data":{"app_id":"WIDEMEET","notification_id":d.delivery}})
        for field in vars(b):
            other = replace(b, **{field: 2 if type(getattr(b,field)) is int else "fixture-b"})
            with self.assertRaises(Closed):
                wide_preview(d, replace(d, binding=other), **args)
        for field in ("consent","permission","channel","authorized","unread","signed_in","pending","session_bound"):
            with self.assertRaises(Closed):
                wide_preview(d, d, **{**args,field:False})
        for change in (dict(now=1120),dict(now=1001),dict(now=1121,provider_can_shorten_ttl=True)):
            with self.assertRaises(Closed):
                wide_preview(d, d, **{**args, **change})
        shortened = wide_preview(d,d,**{**args,"now":1118,"provider_can_shorten_ttl":True})
        self.assertEqual(shortened["android"], {"ttl":"2s"})
        for bad in (replace(d, notice=d.delivery),replace(d,delivery="fixture-k"),
                    replace(d,binding=replace(b,project="fixture-other"))):
            with self.assertRaises(Closed):
                wide_preview(bad,bad,**args)

    def test_drive_individual(self):
        signed = dict(scopes=frozenset({DRIVE}),consent=True,owner_authorized=True,format_verified=True,
                      authenticated_encryption=True,operation="restore",confirmed=True)
        for app,row in load_metadata().items():
            a = ArchiveBinding(app,"org","site","fixture-a","person","google-fixture","app-client",1,
                               "old-folder","fixture-format","v1","fixture-domain")
            if not row["drive"]:
                with self.assertRaises(Closed):
                    drive_review(a,a,**signed)
                continue
            self.assertEqual(drive_review(a,a,**signed),"review_only")
            for name in vars(a):
                with self.assertRaises(Closed):
                    drive_review(a,replace(a,**{name:2 if name=="consent_generation" else "other"}),**signed)
            for name in ("confirmed","consent","owner_authorized","format_verified","authenticated_encryption"):
                with self.assertRaises(Closed):
                    drive_review(a,a,**{**signed,name:False})
            with self.assertRaises(Closed):
                drive_review(a,a,**{**signed,"scopes":frozenset({DRIVE,"https://www.googleapis.com/auth/drive"})})


if __name__ == "__main__":
    unittest.main()
