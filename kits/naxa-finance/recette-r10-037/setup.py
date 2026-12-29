import pathlib,re
d=pathlib.Path('.')
def src(n):return (d/(n+'.sql')).read_text()
def fn(n,k):
 s=src(n)
 b=re.search(r'create (?:or replace )?function [^\n(]*\.'+k+r'\(',s,re.I).start()
 tag=re.search(r'\$\w*\$',s[b:])[0]+';'
 return s[b:s.index(tag,b)+len(tag)]
def part(n,a,b):
 s=src(n)
 return s[s.index(a):s.index(b,s.index(a))]
print(part('bridge37','begin;','alter table private.finance_exercises'))
print(src('schema'))
print(part('v1','create table naxa_control_private.action_log','create function naxa_control_private.operator_role'))
print(part('v1','create table naxa_control_private.account_decisions','create function naxa_control_private.account_decide'))
for n,k in [('staff_lifecycle_v3','operator_eligible'),('staff_password_v13','session_allowed'),('staff_password_v13','staff_password_session'),('staff_password_v13','operator_role'),('pv8','native_client_admin'),('scope_boundary_v1','scoped_active_app'),('staff_mn01_v17','staff_dashboard'),('v1','account_decide')]:
 print(fn(n,k))
print(part('dossier_rpc','create table private.finance_status_rights','alter table private.finance_packages'))
print(fn('dossier_rpc','finance_scope'))
print("revoke all on function public.finance_scope(uuid,text) from public,anon,authenticated;")
print(fn('v1','dashboard'))
print(fn('staff_lifecycle_v3','naxa_control_dashboard'))
print(fn('v1','naxa_control_account_decide'))
print(src('control'))
print(src('lab'))
