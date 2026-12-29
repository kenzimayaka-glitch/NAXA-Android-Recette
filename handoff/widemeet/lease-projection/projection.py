"""Pure projection of the lease in milliseconds. No provider or token."""
from preflight import ProductBinding, Delivery, Closed, wide_preview, load_metadata
from dataclasses import replace
import sys, json

def project(clock, lifetime, change, dynamic):
    meta = load_metadata()['WideMeet']
    b = ProductBinding(meta['project'],meta['android'],'fixture-o','fixture-s','fixture-a',
                       'fixture-session','fixture-install',1,'fixture-w','fr',1,1)
    d = Delivery(b,'00000000-0000-4000-8000-000000000001','fixture-kind','fixture-k',lifetime//1000)
    current = d
    if change == 'generation':
        current = replace(d, binding=replace(b, generation=2))
    if change == 'session':
        current = replace(d, binding=replace(b, session='other'))
    if change == 'extension':
        current = replace(d, expires=d.expires+10)
    args = dict.fromkeys(('consent','permission','channel','authorized','unread','signed_in','pending','session_bound'),True)
    if change in args:
        args[change]=False
    try:
        return wide_preview(d, current, now=(clock+999)//1000, provider_can_shorten_ttl=dynamic, **args)
    except Closed:
        return None

if __name__=='__main__':
    print(json.dumps([project(*values) for values in json.load(sys.stdin)]))
