-- Jobly disposable database only. No provider requests, persistent users, or real credentials.
\set ON_ERROR_STOP on
begin;
do $test$
declare
 w uuid:=gen_random_uuid(); outsider uuid:=gen_random_uuid(); staff uuid:=gen_random_uuid();
 lead_user uuid:=gen_random_uuid(); other uuid:=gen_random_uuid(); i integer;
 key1 text:=repeat('a',64); key2 text:=repeat('b',64); key3 text:=repeat('c',64);
 key4 text:=repeat('d',64); user_hash text; cid uuid:=gen_random_uuid();
 post1 uuid:=gen_random_uuid();post2 uuid:=gen_random_uuid();post3 uuid:=gen_random_uuid();
 room uuid:=gen_random_uuid();minutes uuid:=gen_random_uuid();task uuid:=gen_random_uuid();aud text;
 before_change boolean;msg jsonb; r jsonb; ticket jsonb; ref jsonb; dav uuid; claim_key uuid;
begin
 if exists(select 1 from public.wm_accounts) or current_database()<>'wm_disposable'
    then raise exception 'isolated test database required';end if;
 insert into public.wm_workspaces(id,kind,name) values (w,'enterprise','Inside'),(outsider,'enterprise','Outside');
 insert into public.wm_room_entitlements(workspace_id,enabled,plan,valid_until)
 values(w,true,'premium',now()+interval '5 days'),(outsider,true,'premium',now()+interval '5 days');
 insert into auth.users(id) values(staff),(lead_user),(other);
 insert into public.wm_accounts(id,auth_user_id,login_id,auth_alias,display_name)
 values(staff,staff,'WM-EMPLOYEE','staff@example.test','Staff'),(lead_user,lead_user,'WM-PROMOTER','lead@example.test','Lead'),(other,other,'WM-OUTSIDER','other@example.test','Other');
 insert into public.wm_memberships(account_id,workspace_id,role)
 values(staff,w,'staff'),(lead_user,w,'promoteur'),(other,outsider,'staff');
 insert into public.wm_device_sessions(account_id,installation_id,workspace_id,token_hash,expires_at)
 values(staff,gen_random_uuid(),w,key1,now()+interval '1 hour'),(lead_user,gen_random_uuid(),w,key2,now()+interval '1 hour'),
 (other,gen_random_uuid(),outsider,key3,now()+interval '1 hour'),(staff,gen_random_uuid(),w,key4,now()+interval '1 hour');


 before_change:=current_setting('wm.before_change')='yes';
 update public.wm_memberships set agency_name='Douala' where account_id=staff;
 insert into public.wm_company_posts(id,workspace_id,author_id,kind,body,agency_key) values
   (post1,w,lead_user,'announcement','Confidential announcement',null),
   (post2,w,lead_user,'news','Confidential news','douala'),
   (post3,w,lead_user,'news','Excluded audience','bafoussam');
 insert into public.wm_periodic_preferences(account_id,workspace_id,member_role,cadence,enabled,next_start)
 values(lead_user,w,'promoteur','weekly',true,current_date);
 insert into public.wm_periodic_reports(account_id,workspace_id,member_role,cadence,period_start,period_end,metrics)
 values(lead_user,w,'promoteur','weekly',current_date-7,current_date,'{"private":42}');
 insert into public.wm_rooms(id,workspace_id,host_id,revision,state)
 values(room,w,lead_user,1,jsonb_build_object('id',room,'workspaceId',w,'hostId',lead_user,'revision',1,'status','ended','participants','[]'::jsonb));
 insert into public.wm_minutes_eligibility(room_id,premium,closed_at,retain_until,snapshot) values(room,true,now(),now()+interval '1 day','{}') on conflict do nothing;
 insert into public.wm_minutes_versions(id,room_id,version,author_id,body,approved_at,published_at)
 values(minutes,room,1,lead_user,'Confidential minutes',now(),now());
 insert into public.wm_minutes_recipients(version_id,account_id) values(minutes,staff);
 insert into public.wm_tasks(id,room_id,version_id,assignee_id,created_by,title,due_at) values(task,room,minutes,staff,lead_user,'Confidential task',now()+interval '1 hour');
 if public.wm_notices_v2(key1,'task:'||task||':1')->>'read' is distinct from 'true'
 or public.wm_notices_v2(key1,'minutes:'||minutes)->>'read' is distinct from 'true' then raise exception 'initial acknowledgements';end if;
 update public.wm_tasks set due_at=now()-interval '1 minute' where id=task;
 foreach user_hash in array array[key1,key2,key3] loop
   msg:=jsonb_build_object('platform','android','fingerprint',user_hash,'ciphertext',repeat('x',48),'iv',repeat('i',16));
   if public.wm_push_device_action(user_hash,'register',msg)->>'enabled' is distinct from 'true' then raise exception 'fixture device';end if;
 end loop;
 if public.wm_notices_v2(key1)::text like '%Confidential announcement%' or public.wm_notices_v2(key2)::text like '%private%' then raise exception 'company content leaked';end if;
 if (select count(*) from jsonb_array_elements(public.wm_notices_v2(key1)->'items') x where x->>'read_at' is null)<>3
 or (select count(*) from jsonb_array_elements(public.wm_notices_v2(key2)->'items') x where x->>'read_at' is null)<>1
 or jsonb_array_length(public.wm_notices_v2(key3)->'items')<>0 then raise exception 'unexpected inbox';end if;
 r:=public.wm_push_claim(25);
 if before_change then
  if jsonb_array_length(r->'items')<>0 then raise exception 'expected old mismatch';end if;
  raise notice 'PASS reproduced four missed device notices';
  return;
 end if;
 if jsonb_array_length(r->'items') is distinct from 4 or jsonb_array_length(public.wm_push_claim(25)->'items') is distinct from 0 then raise exception 'delivery count or duplicate';end if;
 for ticket in select value from jsonb_array_elements(r->'items') loop
  if (ticket - 'id' - 'claim_token')<>'{}' then raise exception 'claim must be opaque';end if;
  dav:=(ticket->>'id')::uuid;claim_key:=(ticket->>'claim_token')::uuid;
  select notice_key into strict aud from public.wm_push_deliveries where id=dav;
  msg:=public.wm_push_target(dav,claim_key);
  if msg is null or not (msg ? 'remaining_ms') or (msg->>'remaining_ms')::bigint not between 120000 and 300000 or (msg-'ciphertext'-'iv'-'fingerprint'-'remaining_ms')<>'{}' or msg->>'fingerprint' is distinct from (case when aud like 'periodic:%' then key2 else key1 end)
  then raise exception 'incorrect projection or recipient';end if;
  if aud='company:'||post1 then
   update public.wm_company_posts set removed_at=clock_timestamp() where id=post1;
  elsif aud='company:'||post2 then
   update public.wm_memberships set agency_name='Kribi' where account_id=staff;
  elsif aud like 'periodic:%' then
   update public.wm_room_entitlements set enabled=false where workspace_id=w;
  elsif aud='task:'||task||':1:overdue' then
   if public.wm_notices_v2(key1,aud)->>'read' is distinct from 'true' then raise exception 'task read';end if;
  else raise exception 'unexpected notice';end if;
  if public.wm_push_target(dav,claim_key) is not null then raise exception 'eligibility not rechecked';end if;
  if not public.wm_push_finish(dav,claim_key,'cancelled',null,'SCOPE_LOST',false) then raise exception 'cancel';end if;
  update public.wm_room_entitlements set enabled=true where workspace_id=w;
 end loop;
 if jsonb_array_length(public.wm_push_claim(25)->'items') is distinct from 0 then raise exception 'cancelled claim replay';end if;
 raise notice 'PASS four eligible notices, opaque claims, authors and outsiders excluded, no duplicates, removal, agency, entitlement and read rechecked';
end $test$;
rollback;
