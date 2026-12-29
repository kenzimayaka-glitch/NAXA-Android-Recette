"""Offline reconciliation only. No identity, ticket or commercial receipt emitted."""
import json, sys
from pathlib import Path
BASE=Path(__file__).resolve().parent
sys.path[:0]=[str(BASE),str(BASE.parent/'queue-d597ec70'),str(BASE.parent/'library-4e28d763')]
from recover4 import historical, SHA, SIZE, CERT
from gate import canonical, need, sha, install_gate
from candidate import validate_manifest, check_binding, check_unsigned
from strict import independent_readback, FIELDS

def compare(m, t, original, btp):
    historical()
    validate_manifest(m,t)
    need(original['sha256']==SHA and original['size']==SIZE and
         original['previousVersion']==4 and original['nextVersion']==5 and
         m['signature']['certificateSHA256']==CERT,'predecessor')
    need(set(t['delivery']['runtimeBindings'])==FIELDS and len(FIELDS)==42,'schema')
    required=set(t['delivery']['requiredLocator'])
    need(required=={'libraryId','fileId','versionId'},'locator-schema')
    # A receipt from a different product cannot provide Vigil identity or activation.
    return dict(comparisonOnly=True, source=t['source']['ref'], priorSha256=SHA,
                samePackage=btp.get('package')==m['package'],
                sameCertificate=btp.get('certificateSHA256')==CERT,
                missingLibraryLocator=sorted(required-set(btp['fieldNames'])),
                libraryOwnershipAndPrivacyEstablished=False,
                independentReservationEstablished=False,
                identityDecision=t['admission']['identityDecision'],
                adapterReady=t['delivery']['adapterReady'],
                signingPermittedByThisReview=False)

def compare_after_independent_authentication(*, manifest, template, bindings, observed,
        created, independent_locator, independent_bytes, installed, install_proof, unsigned, clock):
    """Internal consistency only. The trusted controller must supply observed and independent_*.
    This function cannot authenticate them, unlock a run, reserve, consume, or accept a receipt.
    Never pass caller-supplied JSON as a trusted controller.
    """
    check_unsigned(unsigned)
    check_binding(bindings,observed,template,manifest,clock())
    install_gate(bindings,install_proof)
    need(sha(canonical(install_proof))==bindings['installProof'],'install-digest')
    independent_readback(bindings,created,independent_locator,independent_bytes,installed)
    check_binding(bindings,observed,template,manifest,clock())
    return None

if __name__=='__main__':
    def read(name):
        return json.loads((BASE/name).read_bytes())
    report=compare(read('../queue-d597ec70/manifest.json'),read('../queue-d597ec70/handoff.inactive.json'),
                   read('../queue-9b90c527/upgrade-from.json'),read('comparison-btp.json'))
    print(json.dumps(report,sort_keys=True))
