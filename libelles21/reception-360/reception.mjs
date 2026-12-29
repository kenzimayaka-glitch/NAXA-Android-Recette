// NAXA 360 · P0. Only for the operator checking a confirmed Cloudflare Production deployment.
// No publishing, credentials, cookies, redirects, STAFF access or business calls.
import {readFileSync} from 'node:fs'
import {createHash} from 'node:crypto'
const digest = b => createHash('sha256').update(b).digest('hex')
function requireThat(condition, reason) { if (!condition) throw Error(reason) }
async function receive() {
  const [deployment,mode,...extra]=process.argv.slice(2)
  requireThat(mode==='--read-static-only' && !extra.length && /^[a-f0-9]{8}-(?:[a-f0-9]{4}-){3}[a-f0-9]{12}$/.test(deployment),'Production UUID and explicit read-only opt-in required')
  const prefix=deployment.slice(0,8)
  requireThat(!['c9af0bef','e2362440'].includes(prefix),'Known preview or rollback')
  const list=readFileSync(new URL('./360.sha256',import.meta.url))
  requireThat(digest(list)==='74767d29eda86c3cb7d86c357b6b07145bbbd7c04ca26067f6b697b8b04747ba','Manifest mismatch')
  const files=new Map(list.toString('utf8').trimEnd().split('\n').map(line=>{
    const [hash,path]=line.split('  ')
    return [path,hash]
  }))
  requireThat(files.size===35 && files.delete('_headers'),'Unexpected file set')
  const first='control-release.json'
  const paths=[first,...Array.from(files.keys()).filter(p=>p!==first)]
  const results=[]
  for(const host of [prefix+'.naxa-control.pages.dev','naxa-control.pages.dev']) {
    let matched=0, headers=0
    for(const path of paths) {
      const url='https://'+host+'/'+(path==='index.html'?'':path)
      const response=await fetch(url,{method:'GET',redirect:'manual',credentials:'omit',cache:'no-store',signal:AbortSignal.timeout(15000)})
      requireThat(response.status===200 && response.url===url,host+' '+path+' HTTP '+response.status)
      const body=Buffer.from(await response.arrayBuffer())
      requireThat(digest(body)===files.get(path),host+' '+path+' hash mismatch')
      if(path===first) requireThat(JSON.parse(body.toString('utf8')).commit==='eb418275cd06aae4fcde83e35237b438b9049216','Wrong build')
      if([first,'sw.js','manifest.webmanifest','index.html'].includes(path)){
        const cc=(response.headers.get('cache-control')??'').toLowerCase().split(',').map(t=>t.trim())
        requireThat(cc.includes('no-cache') && cc.includes('must-revalidate'),host+' '+path+' cache policy')
        headers++
      }
      matched++
    }
    results.push({host,matched,headers})
  }
  console.log(JSON.stringify({observedAt:new Date().toISOString(),deploymentProvidedByOperator:deployment,scope:'Static resources only',manifest:digest(list),results}))
}
receive().catch(e=>{console.error('STOP · '+e.message);process.exitCode=1})
