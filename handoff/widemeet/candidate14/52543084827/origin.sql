create function public.wm_quote(p_kind text,p_offer text,p_period text,p_capacity integer)
returns integer language sql immutable security invoker set search_path=pg_catalog,public as $wm$
 select case
 when p_kind='enterprise' and p_offer='access' and p_capacity=20 and p_period='month' then 5000
 when p_kind='enterprise' and p_offer='access' and p_capacity=20 and p_period='year' then 50000
 when p_kind='enterprise' and p_offer='premium' and p_capacity=50 and p_period='month' then 10000
 when p_kind='enterprise' and p_offer='premium' and p_capacity=50 and p_period='year' then 100000
 when p_kind='individual' and p_offer='pass' and p_period='once' and p_capacity in (20,50,100) then case p_capacity when 20 then 1000 when 50 then 3000 else 5000 end
 else null end
$wm$;
revoke all on function public.wm_quote(text,text,text,integer) from public,anon,authenticated;
grant execute on function public.wm_quote(text,text,text,integer) to service_role;
