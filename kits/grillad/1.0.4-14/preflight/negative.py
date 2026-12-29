from preflight import bind, digest
from copy import deepcopy
import json, pathlib

plan=json.loads(pathlib.Path('plan.json').read_text())
sample=json.loads(pathlib.Path('observation.json').read_text())
assert len(plan['procedures'])==9
assert sample['source_sha']==plan['source_sha'] and sample['tree']==plan['tree']
assert sample['source_private'] is False and sample['executor_private'] is False
assert not any(plan['authority'].values())
cases=0
def refuse(p,o,reason):
    global cases
    try:
        bind(p,o)
    except ValueError as e:
        assert str(e)==reason,(str(e),reason)
        cases+=1
    else:
        raise AssertionError(reason)

# Current public pair, then each hypothetical change without authority.
refuse(plan,sample,'visibility')
refuse(plan,{**sample,'executor_private':True},'visibility')
refuse(plan,{**sample,'source_private':True},'visibility')
refuse(plan,{**sample,'source_private':True,'executor_private':True},'authority:source_repo_id')
for field in ('source_sha','tree'):
    refuse(plan,{**sample,field:'0'*40},'source')
refuse(plan,{**sample,'policy':'0'*64},'policy')
for name in plan['procedures']:
    p=deepcopy(plan)
    del p['procedures'][name]
    refuse(p,sample,'matrix')
    for _ in plan['procedures'][name]['jobs']:
        p=deepcopy(plan)
        p['procedures'][name]['jobs'].remove(_)
        refuse(p,sample,'matrix')
refuse({**plan,'activated':True},sample,'inert')
refuse({**plan,'can_sign':True},sample,'inert')
refuse({**plan,'code':13},sample,'scope')
print('G14_PREFLIGHT',cases,'reject only')
