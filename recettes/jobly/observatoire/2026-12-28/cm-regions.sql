-- Aggregate only. Conservative lexical probe. No geocoding or mutation.
with h as (select "jobId", min("discoveredAt") first_at from public."JobHarvestCapture" group by 1), cm as (
 select j."applicationReady", j."normalizedContent" is not null as normalized,
 lower(trim(coalesce(j."languageOriginal",j."language",''))) lang,
 lower(trim(coalesce(j."remoteMode"::text,''))) mode,
 lower(trim(coalesce(j."aiSector"::text,''))) sector,
 translate(lower(coalesce(j.location,'')), 'éèêëàâùûôöîïç','eeeeaauuooiic') loc,
 j."sourcePublishedAt" is not null dated
 from public."Job" j left join h on h."jobId"::text=j.id::text
 where j."countryCode"='CM' and j."isActive" and coalesce(j."opportunityType",'EMPLOI')='EMPLOI'
 and (j."deadline" is null or j."deadline">now())
 and coalesce(j."sourcePublishedAt",h.first_at,j."createdAt")<=now() and
 (case when j."sourcePublishedAt" is null then coalesce(h.first_at,j."createdAt")+interval '30 days' else j."sourcePublishedAt"+interval '2 months' end)>now()
), regions(code,names) as (values
 ('AD','adamaoua|adamawa|ngaoundere'),('CE','centre|center|central region|yaounde|mbalmayo|obala'),
 ('ES','est|east|bertoua|batouri'),('EN','extreme nord|extreme-nord|far north|far-north|maroua|kousseri'),
 ('LT','littoral|douala|edea|nkongsamba|bonanjo|bonaberi'),('NO','nord|north|garoua'),
 ('NW','nord ouest|nord-ouest|northwest|north west|north-west|bamenda|kumbo'),
 ('OU','ouest|west|bafoussam|dschang|foumban'),('SU','sud|south|ebolowa|kribi'),
 ('SW','sud ouest|sud-ouest|southwest|south west|south-west|buea|limbe|kumba')
), matched as (
 select cm.*, r.hits from cm cross join lateral (
 select array_agg(code order by code) hits from regions
 where (case when code in ('NO','OU','SU') then regexp_replace(loc,'(extreme[ -]nord|far[ -]north|nord[ -]ouest|north[ -]west|sud[ -]ouest|south[ -]west)',' ','g') else loc end) ~ ('\m('||names||')\M')) r
), split as (
 select *,case when cardinality(hits)=1 then hits[1] else 'ND' end rc from matched
)
select code,count(rc) n,count(rc)filter(where "applicationReady") ready,count(rc)filter(where lang='fr') fr,count(rc)filter(where lang='en') en,count(rc)filter(where lang='pt') pt,count(distinct nullif(sector,'')) sectors
from (select code from regions union all select 'ND') codes left join split on rc=code group by code order by code;

-- Diagnostic language signals only. Never print content or assume ground truth.
with h as (select "jobId", min("discoveredAt") first_at from public."JobHarvestCapture" group by 1), cm as (
 select j."applicationReady", j."normalizedContent" is not null as normalized,
 lower(trim(coalesce(j."languageOriginal",j."language",''))) lang, lower(concat(j.title,' ',left(j.description,3000))) body,
 lower(trim(coalesce(j."remoteMode"::text,''))) mode,
 lower(trim(coalesce(j."aiSector"::text,''))) sector,
 translate(lower(coalesce(j.location,'')), 'éèêëàâùûôöîïç','eeeeaauuooiic') loc,
 j."sourcePublishedAt" is not null dated
 from public."Job" j left join h on h."jobId"::text=j.id::text
 where j."countryCode"='CM' and j."isActive" and coalesce(j."opportunityType",'EMPLOI')='EMPLOI'
 and (j."deadline" is null or j."deadline">now())
 and coalesce(j."sourcePublishedAt",h.first_at,j."createdAt")<=now() and
 (case when j."sourcePublishedAt" is null then coalesce(h.first_at,j."createdAt")+interval '30 days' else j."sourcePublishedAt"+interval '2 months' end)>now()
) select lang,count(*) n,count(*) filter(where body ~ '\m(dans|pour|ceci|recrutement|emploi|entreprise|contrat|postuler|candidature|poste|recherche|offre|travail)\M') french_signals, count(*) filter(where body ~ '\m(para|trabalho|não|emprego|contratação|candidatos|experiência|estamos|português|vagas|anúncio|recrutamento)\M') portuguese_signals, count(*) filter(where body ~ '\m(work|the|employer|recruitment|candidates|seeking|working|application|job|company|your)\M') english_signals from cm group by 1;
