import test from 'node:test'
import assert from 'node:assert/strict'
import { resolve } from 'node:path'
import { pathToFileURL } from 'node:url'
import { readFileSync } from 'node:fs'

globalThis.fetch = async () => { throw Error('REAL_NETWORK_DISABLED') }
const jobly = path => import(pathToFileURL(resolve('supabase/functions',path)).href)
const {funnel} = await import('./offer-funnel.mjs')
const {discoveryParser} = await jobly('discover-jobs/exhaustive-crawler.ts')
const {discoverSlice} = await jobly('discover-jobs/discovery-window.ts')
const {FNE_LIST} = await jobly('discover-jobs/cm-public.ts')
const {resolveEffectivePublicationDate} = await jobly('_shared/job-freshness.ts')

const now = '2026-12-29T06:42:22.316Z'
const day = 86400000
const at = ms => new Date(Date.parse(now)+ms).toISOString()
const candidate = Object.freeze({short:true,undatedClose:true})
const detail = n => '/offre/NET-OE-2098-'+String(n).padStart(6,'0')
const url = n => new URL(detail(n),FNE_LIST).href
const text = n => 'Vérifier les stocks et coordonner les livraisons en agence. '.padEnd(n,'x').slice(0,n).trimEnd().padEnd(n,'x')
const html = (n,closing='Date de validité 05 janvier 2027') =>
  '<h1>Responsable logistique</h1> Missions / Tâches '+text(n)+
  ' Vous devez être connecté Résumé de l’offre Lieu de travail Douala Salaire — Date de dépôt 28 décembre 2026 '+closing
const parse = (n,i,deadline) => discoveryParser.extractHtmlItem(html(n,deadline),url(i),'fne')
const build = (x={},i=0) => ({
  ...parse(135,i+1),fixture:true,grant:'LAB_CM_ONLY',authentic:true,market:'CM',
  scope:'LOCAL',verifiedKind:'EMPLOI',employerVerified:true,explicitRole:true,missionVerified:true,
  absenceVerified:false,estimated:false,open:true,outcome:'OK',firstIssue:true,
  entitled:true,matchPercent:21,requisition:'lab-'+(i+1),...x
})
const reason = (x,p=candidate)=>funnel([build(x)],now,p).decisions[0].reason

test('CM — permissions archivées, aucune autorisation réelle inventée',()=>{
  const rows = readFileSync('docs/qualification/JOBLY-CM-DROITS-20261229.tsv','utf8')
    .trim().split(/\r?\n/).slice(1).map(x=>x.split('\t'))
  assert.equal(rows.length,55)
  assert.ok(rows.every(r=>r[0]==='CM' && r.at(-1)==='NON'))
  assert.equal(rows.filter(r=>r[3]==='OUVERT_CONDITIONNEL').length,4)
  for(const r of rows) assert.equal(reason({grant:r[3]}),'NO_GRANT')
})

test('Seuils FNE observés avec le vrai parseur et la vraie fenêtre, HTTP intégralement doublé', async t=>{
  const sizes=[59,60,119,120,135,135]
  const deadlines=[undefined,undefined,undefined,undefined,'','Date de validité 31 février 2027']
  const bodies=sizes.map((n,i)=>html(n,deadlines[i]))
  const map = new Map([
    [new URL('/robots.txt',FNE_LIST).href,'User-agent: *\nDisallow: /private'],
    [FNE_LIST,bodies.map((_,i)=>'<a href="'+detail(i+1)+'">x</a>').join('')],
    ...bodies.map((body,i)=>[url(i+1),body])
  ])
  let calls=0
  t.mock.method(globalThis,'fetch',async u=>{
    assert.ok(map.has(u),'Strict allowlist of static fixtures')
    calls++
    return new Response(map.get(u))
  })
  const source = {key:'fne',name:'Fixture',captureMode:'http',countries:['CM'],url:FNE_LIST,enabled:true,status:'active'}
  const actual=await discoverSlice(source,'CM',{k:'fne',cap:6,state:{},token:'lab'},Date.now()+10000)
  assert.equal(calls,8)
  assert.deepEqual(actual.items.map(x=>x.url),[url(4)])
  const rows = bodies.map((body,i)=>build({...discoveryParser.extractHtmlItem(body,url(i+1),'fne'),
    absenceVerified:i===4},i))
  assert.deepEqual(rows.map(x=>x.description.length),sizes)
  assert.equal(rows[3].published,'2026-12-27T23:00:00.000Z')
  assert.equal(rows[3].deadline,'2027-01-05T22:59:59.999Z')
  const kept=p=>funnel(rows,now,p).decisions.flatMap((d,i)=>d.stage==='visible'?[rows[i].url]:[])
  assert.deepEqual(kept({}),actual.items.map(x=>x.url))
  assert.deepEqual(kept({short:true}),[2,3,4].map(url))
  assert.deepEqual(kept({undatedClose:true}),[4,5].map(url))
  assert.deepEqual(kept(candidate),[2,3,4,5].map(url))
})

const prior={createdAt:at(-day),countryCode:'CM',isActive:true}
const cases = [
  [{},'SOURCE_ONLY'],
  [{applicationUrl:'https://fixture.invalid/form',scope:'REMOTE_CM',matchPercent:50},'DIRECT'],
  [{grant:'PRESENTATION',open:false},'NO_GRANT'],
  [{authentic:false},'UNVERIFIED_SOURCE'],
  [{outcome:'WORKER_RESOURCE_LIMIT'},'NOT_ACQUIRED'],
  [{title:'SIGN IN'},'GENERIC'],
  [{verifiedKind:'STAGE'},'NOT_EMPLOYMENT'],
  [{open:false},'OPEN_NOT_CONFIRMED'],
  [{published:null},'REAL_PUBLICATION_REQUIRED'],
  [{estimated:true},'REAL_PUBLICATION_REQUIRED'],
  [{deadline:'2026-02-30T00:00:00.000Z'},'BAD_DEADLINE'],
  [{description:text(59)},'SHORT'],
  [{description:text(60),opportunityType:'AUTRE'},'SHORT','SOURCE_ONLY'],
  [{description:text(119),opportunityType:'AUTRE'},'SHORT','SOURCE_ONLY'],
  [{description:text(119),missionVerified:false},'SHORT'],
  [{description:text(120),language:'ar',salary:null,contractType:null},'SOURCE_ONLY'],
  [{deadline:null,absenceVerified:true},'NO_DEADLINE','SOURCE_ONLY'],
  [{deadline:null,absenceVerified:false},'NO_DEADLINE'],
  [{deadline:null,absenceVerified:true,employerVerified:false},'NO_DEADLINE'],
  [{scope:'WORLDWIDE'},'MARKET_UNPROVEN'],
  [{location:''},'MISSING_LOCATION'],
  [{location:'Dakar'},'MARKET_CONFLICT'],
  [{location:'inconnu'},'LOCATION_REVIEW'],
  [{requisition:'lab-1'},'DUPLICATE'],
  [{url:url(2)},'DUPLICATE'],
  [{published:at(1)},'PUBLICATION_DATE_IN_FUTURE'],
  [{published:at(-70*day)},'SOURCE_PUBLICATION_OVER_2_MONTHS'],
  [{deadline:at(-1)},'DEADLINE_PASSED'],
  [{prior:{...prior,isActive:false}},'INACTIVE_REVIEW'],
  [{prior:{...prior,sourcePublishedAt:at(-day)}},'PUBLICATION_CHANGED'],
  [{prior:{...prior,deadline:at(day)}},'DEADLINE_EXTENSION_REVIEW'],
  [{contractFilter:'CDI',contractType:null},'FILTER'],
  [{entitled:false},'ACCESS'],
  [{published:at(-30*day)},'SOURCE_ONLY'],
  [{firstIssue:false},'SOURCE_ONLY'],
  [{prior},'SOURCE_ONLY'],
  [{language:'en',deadline:now},'SOURCE_ONLY'],
  [{applicationUrl:'https://user@fixture.invalid/form'},'SOURCE_ONLY']
]
const rows = Object.freeze(cases.map(([x],i)=>Object.freeze(build(x,i))))
test('CM — même corpus, premier motif exclusif, conversion et retour immédiat au témoin',()=>{
  const before=funnel(rows,now), after=funnel(rows,now,candidate)
  for (const [run,changed] of [[before,false],[after,true]]) {
    assert.deepEqual(run.decisions.map(x=>x.reason),cases.map(([,a,b])=>changed&&b?b:a))
    const s=run.summary
    assert.equal(Object.values(s.reasons).reduce((a,b)=>a+b),rows.length)
    assert.equal(s.local30+s.remote30,s.new30)
    assert.equal(s.remote30,1)
    assert.equal(s.matched50,1)
    assert.equal(s.through.publication-s.through.lecture,2)
    assert.equal(s.through.visible,s.reasons.SOURCE_ONLY+s.reasons.DIRECT)
    assert.ok(run.decisions.every(d=>!d.nativeSubmission))
    assert.equal(run.decisions[0].matched50,false)
    assert.equal(run.decisions[0].stage,'visible')
    assert.equal(run.decisions[33].new30,false)
    assert.equal(run.decisions[34].new30,false)
    assert.equal(run.decisions[35].new30,false)
  }
  assert.deepEqual(before.summary.through,{acquisition:35,parse:20,dedup:18,publication:10,lecture:8,visible:8})
  assert.deepEqual(after.summary.through,{acquisition:35,parse:23,dedup:21,publication:13,lecture:11,visible:11})
  assert.equal(before.summary.new30,7)
  assert.equal(after.summary.new30-before.summary.new30,3)
  assert.equal(after.summary.through.visible-before.summary.through.visible,3)
  assert.deepEqual(funnel(rows,now),before)
  console.log('CM_SYNTHETIC_ONLY',JSON.stringify({before:before.summary,after:after.summary}))
})

test('Une route source n’est jamais une autorisation native et les protections restent prioritaires',()=>{
  for(const applicationUrl of ['','file:///x','javascript:void(0)','http://user@fixture.invalid','https://:pass@fixture.invalid'])
    assert.equal(reason({applicationUrl}),'SOURCE_ONLY')
  for(const x of [{grant:null},{open:false},{authentic:false},{estimated:true},{prior:{...prior,isActive:false}},
    {verifiedKind:'STAGE'},{deadline:at(-1)},{scope:'UNKNOWN'},{explicitRole:false},{title:'Job alerts'}]){
    assert.notEqual(reason({description:text(99),...x}),'SOURCE_ONLY')
  }
  assert.equal(reason({description:text(60),opportunityType:'FORMATION'}),'SHORT')
  assert.equal(reason({description:text(32001)}),'CONTENT')
  assert.equal(reason({title:'DRH'}),'CONTENT')
  assert.equal(reason({description:text(32000)}),'SOURCE_ONLY')
})

test('Frontières UTC réelles de stock distinctes du flux daté',()=>{
  const visible = x=>resolveEffectivePublicationDate({now,createdAt:null,firstHarvestAt:null,
    sourcePublishedAt:null,deadline:null,...x}).visible
  assert.equal(visible({firstHarvestAt:at(-30*day)}),true)
  assert.equal(visible({firstHarvestAt:at(-30*day-1)}),false)
  assert.equal(visible({sourcePublishedAt:'2026-10-29T06:42:22.316Z'}),true)
  assert.equal(visible({sourcePublishedAt:'2026-10-29T06:42:22.315Z'}),false)
  assert.equal(visible({sourcePublishedAt:at(-day),deadline:now}),true)
  assert.equal(visible({sourcePublishedAt:at(-day),deadline:at(-1)}),false)
})

test('Archive déjà détenue — seules les dates des sept références historiques sont examinées',()=>{
  const source=readFileSync('supabase/functions/discover-jobs/exhaustive-crawler.ts','utf8')
  const block=source.split('const verifiedSourceItems:')[1].split('for(const item of verifiedSourceItems')[0]
  const dates=[...block.matchAll(/deadline:"([^"]+)",published:(null|"[^"]+")/g)]
  assert.equal(dates.length,7)
  for(const [,deadline,published] of dates) {
    const v=resolveEffectivePublicationDate({deadline,sourcePublishedAt:JSON.parse(published),
      firstHarvestAt:null,createdAt:null,now})
    assert.equal(v.expiredByDeadline,true)
    assert.equal(v.visible,false)
  }
})

test('Recapture réelle — aucun nouveau crédit pour une reprise, aucune réouverture de quarantaine',async()=>{
  const {recaptureDecision}=await jobly('job-harvest-ingest/recapture.mjs')
  const old={status:'PROCESSED',title:'Assistant',externalId:'synthetic',updatedAt:at(-day),
    discoveredAt:at(-day),publishedAt:at(-day),applicationProfile:{publicationDateEstimated:false}}
  const edit={...old,title:'Assistant logistique'}
  assert.equal(recaptureDecision(old,{...old,discoveredAt:now}),'same')
  assert.equal(recaptureDecision(old,edit),'change')
  for (const status of ['QUARANTINED','EXPIRED','FAILED'])
    assert.equal(recaptureDecision({...old,status},edit),'review')
  assert.equal(recaptureDecision({...old,status:'PROCESSING'},edit),'busy')
  assert.equal(recaptureDecision(old,{...edit,applicationProfile:{publicationDateEstimated:true}}),'review')
})
