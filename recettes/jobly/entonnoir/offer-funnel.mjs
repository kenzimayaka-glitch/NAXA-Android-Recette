// Laboratory only. No network, provider, credential, database, scheduling or deployment dependencies.
import { resolve } from 'node:path'
import { pathToFileURL } from 'node:url'
const jobly = path => import(pathToFileURL(resolve('supabase/functions', path)).href)
const { publicationDecision } = await jobly('discover-jobs/publication-decision.ts')
const { resolveApplicationReadiness } = await jobly('_shared/application-readiness.ts')
const { isGenericRecruitmentTitle } = await jobly('job-harvest-process/processor-logic.ts')
const { fneLink } = await jobly('discover-jobs/cm-public.ts')
const DAY = 86400000
const stages = ['acquisition','parse','dedup','publication','lecture','visible']
const safeInstant = iso => typeof iso === 'string' && Number.isFinite(Date.parse(iso)) &&
  new Date(iso).toISOString() === iso

// Restrict relaxation to a confirmed, dated, open vacancy with independent role, employer
// and mission evidence. AUTRE by itself is never employment evidence.
function decision(x, policy, seen, now) {
  const stop = (stage,reason) => ({stage,reason})
  if (x.fixture !== true || x.grant !== 'LAB_CM_ONLY' || x.market !== 'CM')
    return stop('acquisition','NO_GRANT')
  if (x.authentic !== true || !x.url || fneLink(x.url,'detail') !== x.url)
    return stop('acquisition','UNVERIFIED_SOURCE')
  if (x.outcome !== 'OK') return stop('acquisition','NOT_ACQUIRED')

  const title = x.title?.trim(), length = x.description?.trim().length ?? 0
  if (!title || title.length < 4 || !length || length > 32000) return stop('parse','CONTENT')
  if (isGenericRecruitmentTitle(title) || x.explicitRole !== true) return stop('parse','GENERIC')
  if (x.verifiedKind !== 'EMPLOI') return stop('parse','NOT_EMPLOYMENT')
  if (x.open !== true) return stop('parse','OPEN_NOT_CONFIRMED')
  if (x.estimated !== false || !safeInstant(x.published)) return stop('parse','REAL_PUBLICATION_REQUIRED')
  if (x.deadline !== null && !safeInstant(x.deadline)) return stop('parse','BAD_DEADLINE')
  const substantiated = x.missionVerified === true && x.employerVerified === true
  const short = length < 120
  if (short && !(policy.short === true && length >= 60 && substantiated &&
    ['EMPLOI','AUTRE'].includes(x.opportunityType))) return stop('parse','SHORT')
  if (!short && x.opportunityType !== 'EMPLOI') return stop('parse','KIND_REVIEW')
  if (!x.deadline && !(policy.undatedClose === true && x.absenceVerified === true && substantiated))
    return stop('parse','NO_DEADLINE')
  if (!x.location?.trim()) return stop('parse','MISSING_LOCATION')
  if (!['LOCAL','REMOTE_CM'].includes(x.scope)) return stop('parse','MARKET_UNPROVEN')
  if (!x.requisition?.trim()) return stop('dedup','NO_IDENTITY')
  if (seen.urls.has(x.url) || seen.ids.has(x.requisition)) return stop('dedup','DUPLICATE')

  const v = publicationDecision(x,'fne','CM',now,x.prior)
  if (v.reason) return stop('publication',v.reason)
  if (v.countryCode !== 'CM') return stop('publication','COUNTRY_REVIEW')
  // An edit or a republication cannot count as fresh even under another link.
  seen.urls.add(x.url)
  seen.ids.add(x.requisition)
  const age = Date.parse(now) - Date.parse(v.sourcePublishedAt)
  const new30 = age >= 0 && age < 30 * DAY && !x.prior && x.firstIssue === true
  const accepted = { new30, scope:x.scope }
  if (x.entitled !== true) return {...stop('lecture','ACCESS'),...accepted}
  if (x.contractFilter && x.contractFilter !== x.contractType) return {...stop('lecture','FILTER'),...accepted}
  // Never substitute the canonical source URL for a separate application form.
  const readiness = resolveApplicationReadiness({applicationUrl:x.applicationUrl})
  return { ...stop('visible',readiness.applicationAvailability),...accepted,
    matched50: x.matchPercent >= 50, nativeSubmission: false }
}

export function funnel(rows,now,policy={}) {
  if (!safeInstant(now)) throw Error('INVALID_REFERENCE_TIME')
  const seen = {urls:new Set(),ids:new Set()}
  const decisions = rows.map(x => decision(x,policy,seen,now))
  const reasons = Object.create(null)
  for (const d of decisions) reasons[d.reason]=(reasons[d.reason]??0)+1
  const through = Object.fromEntries(stages.map((name,i) =>
    [name,decisions.filter(d=>stages.indexOf(d.stage)>i || d.stage==='visible').length]))
  const stock = decisions.filter(x=>x.scope)
  const new30 = stock.filter(x=>x.new30)
  return { decisions, summary:{lab:true,total:rows.length,through,reasons,
    new30:new30.length, local30:new30.filter(x=>x.scope==='LOCAL').length,
    remote30:new30.filter(x=>x.scope==='REMOTE_CM').length,
    matched50:stock.filter(x=>x.matched50).length} }
}
