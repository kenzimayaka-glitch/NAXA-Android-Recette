// Pure decision logic for an isolated test. No server binding, SDK, credential or network.
const closed = () => new Response(null, {status:410})
function refuse(status) { return new Response(null, {status,headers:{"Cache-Control":"no-store"}}) }
async function digest(b) {
  const d = await crypto.subtle.digest("SHA-256",b)
  return Array.from(new Uint8Array(d),x=>x.toString(16).padStart(2,"0")).join("")
}
async function bounded(req,n) {
  if(!req.body) return null
  const reader=req.body.getReader(), result=new Uint8Array(n)
  let used=0
  try {
    for(;;) {
      const {done,value}=await reader.read()
      if(done) return used===n ? result : null
      if(value.length>n-used) { await reader.cancel();return null }
      result.set(value,used);used+=value.length
    }
  } finally { reader.releaseLock() }
}
// Source of authority: injected trusted identity and server-side reservation.
// No caller-supplied product, run, URL, file path or identity is accepted.
export async function handle(request, verify, store) {
  if(!store.isOpen()) return closed()
  const policy=store.policy()
  if(!policy || policy.labOnly!==true || policy.mode!=="LAB_ONLY" ||
     policy.close<=policy.open || policy.close-policy.open>900000 ||
     !Number.isSafeInteger(policy.size) || policy.size<1 || policy.size>16777216) return closed()
  const url=new URL(request.url)
  if(url.origin!=="https://fixture.invalid" || url.pathname!=="/functions/v1/vigil-private-return" ||
    url.search || url.hash || url.username || url.password) return refuse(404)
  if(request.method!=="POST") return refuse(405)
  const h=request.headers
  for(const header of ["x-destination","x-product","x-run","x-subject","x-vigil-destination","x-vigil-identity"])
    if(h.has(header)) return refuse(400)
  if(h.get("content-type")!=="application/vnd.android.package-archive" || h.has("content-encoding")) return refuse(415)
  let auth
  try { auth=await verify(request) } catch {return refuse(401)}
  if(!auth || auth.verified!==true || auth.bound!==true || auth.expiry<=store.now() ||
     !Number.isSafeInteger(auth.expiry) || auth.expiry>policy.close) return refuse(401)
  for(const key of ["issuer","subject","audience","product","version","source","run","attempt","destination","reservation","sha"]) {
    if(!policy[key] || auth[key]!==policy[key]) return refuse(403)
  }
  if(!/^[a-f0-9]{64}$/.test(policy.sha)||h.get("x-vigil-checksum")!==policy.sha) return refuse(422)
  if(h.get("content-length")!==String(policy.size)) return refuse(400)
  let body
  try { body=await bounded(request,policy.size) } catch {return refuse(400)}
  if(!body || await digest(body)!==policy.sha) return refuse(422)
  if(!store.isOpen() || auth.expiry<=store.now()) return closed()
  const until=Math.min(policy.close,auth.expiry)
  const lock=store.claim(policy,until)
  if(!lock) return store.isOpen()?refuse(409):closed()
  try {
    await store.createOnly(body)
    const copy=await store.readBack()
    if(copy.length!==policy.size || await digest(copy)!==policy.sha) throw Error("readback")
    if(!store.finish(policy,until)) {store.quarantine();return closed()}
    // Not a commercial receipt. Deliberately incompatible with the official workflow.
    return Response.json({labOnly:true,readBack:true,bytes:copy.length},{headers:{"Cache-Control":"no-store"}})
  } catch {
    store.quarantine()
    return refuse(503)
  }
}
