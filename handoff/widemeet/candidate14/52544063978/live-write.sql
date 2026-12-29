CREATE OR REPLACE FUNCTION public.wm_live_caption_write(p_room uuid,p_recording uuid,p_offset bigint,p_end bigint,p_language text,p_original text,p_english text,p_uncertain boolean)
returns boolean language plpgsql security invoker set search_path=pg_catalog,public as $wm$
declare policy jsonb; r public.wm_recording_runs%rowtype;
begin
 -- Same room lock as mutations; recheck policy after inference, before exposure.
 perform 1 from public.wm_rooms where id=p_room for update;
 if not found then return false;end if;
 policy:=public.wm_recording_policy(p_room);
 select * into r from public.wm_recording_runs where id=p_recording and room_id=p_room and phase='active' and disposition='retain' for share;
 if not found or policy->>'permitted' is distinct from 'true' or policy->>'request_id' is distinct from r.request_id::text then return false;end if;
 if p_offset is null or p_end is null or p_offset<0 or p_end<=p_offset or p_end-p_offset>12000 or p_end>28800000
 or p_language is null or p_language!~'^[a-z]{2,3}$' or p_original is null or length(p_original)>4000
 or length(p_english)>4000 or p_uncertain is null then return false;end if;
 insert into public.wm_live_captions(room_id,recording_id,offset_ms,end_ms,language,original_text,english_text,uncertain,expires_at)
 values(p_room,p_recording,p_offset,p_end,p_language,p_original,p_english,p_uncertain,clock_timestamp()+interval '15 seconds')
 on conflict(room_id) do update set recording_id=excluded.recording_id,offset_ms=excluded.offset_ms,end_ms=excluded.end_ms,
 language=excluded.language,original_text=excluded.original_text,english_text=excluded.english_text,uncertain=excluded.uncertain,expires_at=excluded.expires_at
 where wm_live_captions.recording_id<>excluded.recording_id or wm_live_captions.end_ms<excluded.end_ms;
 return found;
end $wm$;