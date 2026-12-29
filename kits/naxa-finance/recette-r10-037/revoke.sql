begin;
select lab.check_it(lab.staff(1,'withdraw')='{"ok":true,"revision":23}');
select lab.check_it(lab.staff(1,'activate')='{"ok":false}');
select lab.check_it(lab.staff(2,'plan')='{"ok":false}');
select lab.check_it(lab.read_denied());
select lab.check_it((select count(*)=2 from private.finance_status_rights where revoked is not null));
select lab.check_it((select count(*)=1 from private.finance_access where can_write=false));
select lab.check_it((select count(*)=1 from private.finance_postings where payload='LAB-SEALED'));
select lab.check_it(not exists(select from famille_core.payment_intents));
select lab.check_it((select array_agg(action_code order by id) filter(where reason='allowed')=
 array['finance.activate','finance.plan','finance.health','finance.support','finance.plan','finance.read.plan','finance.read.health','finance.withdraw']
 from naxa_control_private.action_log));
select lab.check_it((select array_agg(actor order by id) filter(where reason='allowed')=
 array[lab.id(1),lab.id(2),lab.id(3),lab.id(4),lab.id(2),lab.id(401),lab.id(401),lab.id(1)]
 from naxa_control_private.action_log));
select lab.check_it(not exists(select from naxa_control_private.action_log where reason not in ('allowed','denied') or (reason='allowed' and target<>lab.id(150))));
commit;
