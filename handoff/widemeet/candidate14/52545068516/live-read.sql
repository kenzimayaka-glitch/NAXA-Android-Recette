CREATE OR REPLACE FUNCTION public.wm_live_caption_read(p_hash text,p_room uuid,p_language text)
returns jsonb language plpgsql security invoker set search_path=pg_catalog,public as $wm$
declare a record; state jsonb; policy jsonb; c public.wm_live_captions%rowtype; chosen text;
begin
 if p_language is null or p_language not in ('original','fr','en','ff','es','it','zh','wes','ewo','dua','bas','bbj','bum','bax','ybb','mhk','ar','pt','de') then return null;end if;
 select * into a from public.wm_room_actor_for(p_hash,p_room);
 if not found then return null;end if;
 state:=public.wm_room_read(p_hash,p_room);
 if state is null or state->>'status' is distinct from 'open' or (state->>'endMs')::bigint<=floor(extract(epoch from clock_timestamp())*1000)::bigint
 or not exists(select 1 from jsonb_array_elements(state->'participants') p where p->>'memberId'=a.account_id::text and p->>'response'='accepted'
 and p->>'excluded'='false' and p->>'consent'='true' and (state->>'lobbyRequired' is distinct from 'true' or a.account_id::text=state->>'hostId' or p->>'lobbyStatus'='admitted')) then return null;end if;
 policy:=public.wm_recording_policy(p_room);
 if policy->>'permitted' is distinct from 'true' then return jsonb_build_object('status','unavailable');end if;
 select x.* into c from public.wm_live_captions x join public.wm_recording_runs r on r.id=x.recording_id and r.room_id=x.room_id
 where x.room_id=p_room and x.expires_at>clock_timestamp() and r.phase='active' and r.disposition='retain' and r.request_id::text=policy->>'request_id';
 if not found then return jsonb_build_object('status','waiting');end if;
 chosen:=case when p_language='en' and c.english_text is not null and c.english_text<>'' then 'en' else c.language end;
 return jsonb_build_object('status','ready','recording_id',c.recording_id,'start_ms',c.offset_ms,'end_ms',c.end_ms,'source_language',c.language,
 'language',chosen,'original',c.original_text,'text',case when chosen='en' and c.language<>'en' then c.english_text else c.original_text end,
 'fallback',p_language<>'original' and p_language<>chosen,'uncertain',c.uncertain,'ttl_ms',greatest(0,least(15000,floor(extract(epoch from(c.expires_at-clock_timestamp()))*1000)::integer)));
end $wm$;