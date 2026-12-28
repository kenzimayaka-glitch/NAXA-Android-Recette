-- Measurement only. No user, body, URL or feed content is returned.
with windows as (
  select market,checked_at,expires_at,next_at,state,raw_count,items
  from public.jobly_market_feeds where market <> 'LOCK'
), live as (
  select w.market, x->>'key' k, v.code
  from windows w cross join lateral jsonb_array_elements(items) x
  cross join lateral jsonb_array_elements_text(x->'eligible') v(code)
  where state='OK' and expires_at>now() and (x->>'listedAt')::timestamptz >now()-interval '30 days'
), countries as (select unnest(array['AO','BF','BI','BJ','BW','CD','CF','CG','CI','CM','CV','DJ','DZ','EG','ER','ET','GA','GH','GM','GN','GQ','GW','KE','KM','LR','LS','LY','MA','MG','ML','MR','MU','MW','MZ','NA','NE','NG','RW','SC','SD','SL','SN','SO','SS','ST','SZ','TD','TG','TN','TZ','UG','ZA','ZM','ZW']) code)
select jsonb_build_object(
 'as_of',now(),
 'feeds',(select jsonb_agg(jsonb_build_object('feed',market,'state',state,'raw',raw_count,'retained',jsonb_array_length(items),'checked',checked_at,'expires',expires_at,'next',next_at) order by market) from windows),
 'by_country',(select jsonb_object_agg(c.code,(select count(distinct k) from live l where l.code=c.code)) from countries c),
 'continental_feed_keys',(select count(distinct k) from live),
 'cms_renderable',(select jsonb_array_length(public.jobly_publisher_market('CM'))),
 'certified_first_publications',0
) as summary;
