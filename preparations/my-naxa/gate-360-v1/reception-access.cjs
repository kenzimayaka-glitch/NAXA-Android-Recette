'use strict'
// The operator controls an interactive Chrome session. No storageState, trace or download.
const {createHash}=require('node:crypto')
const digest=b=>createHash('sha256').update(b).digest('hex')
const root='naxa-control.pages.dev', manifest='control-release.json'
const old='5c94982cba5c1e53e4891d696a03536e45b2bc0f', current='eb418275cd06aae4fcde83e35237b438b9049216'
const prior={
 [manifest]:"8c3e745c29e9b92f14a79f8ae93b426d806bb4341178e1399333e2d36950a8ee",
 "index.html":"2ec564a70ef751088416ed6bfb6f8da24e31d84eeec0109f59efa0f140b90d73",
 "sw.js":"cbe32caa2bee1a031dfb0756586425f4d2f038cb2ff9baeb86cde3f9f021f561",
 "assets/index-BvGY4RCT.js":"a3f75f405e65737a2dd59daeb693ea52ed71ce4385c5f8bfec56f706c7b98289",
 "assets/ClientProvisionPanel-DT2mDYtD.js":"8b4a4e81f64bdf7e2d84f9cd5a2009a956674c55a714da7e9227f7777d250215"}
const shaList='74767d29eda86c3cb7d86c357b6b07145bbbd7c04ca26067f6b697b8b04747ba'
class Stop extends Error {}
function check(ok,why){if(!ok)throw new Stop(why)}
function resources(buf) {
  check(digest(buf)===shaList,'INDEX')
  const files=Object.fromEntries(buf.toString('utf8').trim().split('\n').map(line=>line.split('  ').reverse()))
  check(Object.keys(files).length===35 && files._headers && files[manifest],'INVENTORY')
  delete files._headers
  return files
}
function targets(args,files) {
  if(args.length===1 && args[0]==='--before')
    return [[root,prior,old],['e2362440.'+root,prior,old],['c9af0bef.'+root,files,current]]
  check(args.length===2 && args[0]==='--after' && /^[0-9a-f]{8}(?:-[0-9a-f]{4}){3}-[0-9a-f]{12}$/.test(args[1]),'UUID')
  const prefix=args[1].slice(0,8)
  check(!['e2362440','c9af0bef'].includes(prefix),'WRONG_STAGE')
  return [[prefix+'.'+root,files,current],[root,files,current]]
}
async function receive(context,host,files,commit){
  const keys=[manifest,...Object.keys(files).filter(k=>k!==manifest)]
  let hashes=0,caches=0
  for(const path of keys) {
    const url='https://'+host+'/'+(path==='index.html'?'':path)
    const r=await context.request.get(url,{maxRedirects:0,timeout:15000,headers:{'Cache-Control':'no-cache','Accept-Encoding':'identity'}})
    try {
      check(r.status()===200 && r.url()===url,'ACCESS_OR_REDIRECT')
      const body=await r.body()
      check(digest(body)===files[path],'HASH')
      if(path===manifest)check(JSON.parse(body.toString()).commit===commit,'COMMIT')
      if(path.startsWith('assets/Control360Panel-'))check(body.includes('data-control360') && body.includes('v1'),'PANEL')
      if([manifest,'index.html','manifest.webmanifest','sw.js'].includes(path)){
        const cache=(r.headers()['cache-control']||'').toLowerCase().split(',').map(v=>v.trim())
        check(cache.includes('no-cache')&&cache.includes('must-revalidate'),'CACHE')
        caches++
      }
      hashes++
    } finally {await r.dispose()}
  }
  return {host,hashes,caches,commit}
}
async function main(){
  const files=resources(require('node:fs').readFileSync(require('node:path').join(__dirname,'360.sha256')))
  const items=targets(process.argv.slice(2),files)
  const {chromium}=require('playwright')
  const browser=await chromium.launch({channel:'chrome',headless:false})
  const report=[]
  try{
    const ctx=await browser.newContext({acceptDownloads:false,serviceWorkers:'block'})
    for(const [host,set,commit] of items) {
      if(host!==root) {
        const url='https://'+host+'/'+manifest
        const page=await ctx.newPage()
        console.log('Contrôle de '+host+'. Si nécessaire, validez Cloudflare Access dans Chrome uniquement.')
        await page.goto(url,{waitUntil:'domcontentloaded',timeout:45000})
        await page.waitForURL(u=>u.href===url,{timeout:180000,waitUntil:'domcontentloaded'})
        await page.close()
      }
      report.push(await receive(ctx,host,set,commit))
    }
    console.log(JSON.stringify({observed:new Date().toISOString(),mode:process.argv[2],index:shaList,report}))
  } finally {await browser.close()}
}
module.exports={resources,targets,receive}
if(require.main===module)main().catch(e=>{console.error('STOP '+(e instanceof Stop?e.message:'INCOMPLETE'));process.exitCode=1})
