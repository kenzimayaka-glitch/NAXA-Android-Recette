import assert from "node:assert/strict"
import {readFileSync} from "node:fs"
import {stripTypeScriptTypes} from "node:module"
const raw=readFileSync("app/api/recruiter/applications/[id]/route.ts","utf8")
const code=stripTypeScriptTypes(raw.replace(/^import .*;$/gm,"").replace("export async function PATCH","async function PATCH"))
const build=new Function("getAuthUser","adminClient","ensureUser","NextResponse",code+"\nreturn PATCH")
let runs=0
const stamp="2026-12-29T04:10:40.001457+00:00"
async function verify(status, body, expected, {auth=true, owner=true, drift=false, readFailure=false}={}) {
  const state={id:"id",status,updatedAt:stamp,recruiterJobId:"r",viewedAt:null,"recruiterJob.recruiterUserId":owner?"self":"other"}
  let writes=0,attempt=0
  const client={from(t){
    assert.equal(t,"Application")
    const filters=[]
    let patch
    return {
      update(obj){patch=obj;attempt++;return this},
      select(){return this},
      eq(field,value){filters.push([field,[value]]);return this},
      in(field,values){filters.push([field,values]);return this},
      maybeSingle(){
        if(readFailure)return {error:{message:"PRIVATE_FAILURE_MARKER"}}
        if(patch){
          assert.deepEqual(filters.map(x=>x[0]).sort(),["id","recruiterJobId","status","updatedAt"])
          if(drift)state.updatedAt="2026-12-29T05:00:01Z"
        }else assert.ok(filters.some(([k])=>k==="recruiterJob.recruiterUserId"))
        if(!filters.every(([field,values])=>values.includes(state[field])))return {data:null}
        if(patch){writes++;Object.assign(state,patch)}
        return {data:{...state}}
      }
    }
  }}
  const handler=build(async()=>auth?{}:null,()=>client,async()=>({id:"self"}),Response)
  const res=await handler({json:async()=>body},{params:Promise.resolve({id:"id"})})
  const reply=await res.json()
  assert.equal(res.status,expected)
  assert.ok(!JSON.stringify(reply).includes("PRIVATE_FAILURE_MARKER"))
  assert.equal(writes,expected===200?1:0)
  assert.equal(attempt,drift||expected===200?1:0)
  if(expected===200){
    assert.equal(reply.application.statusSource,"RECRUITER")
    assert.notEqual(reply.application.updatedAt,stamp)
    assert.equal(reply.application.status,body.status)
  }
  if(expected===409)assert.equal(reply.code,"APPLICATION_CHANGED")
  runs++
}
const request={status:"INTERVIEW",expectedUpdatedAt:stamp}
await verify("SUBMITTED",request,200)
await verify("ACKNOWLEDGED",request,200)
await verify("WITHDRAWN",request,409)
await verify("WITHDRAWN",{status:"OFFER"},409)
await verify("WITHDRAWN",{interviewAt:"2027-01-01T08:30:00Z"},409)
await verify("SUBMITTED",{...request,expectedUpdatedAt:"2026-12-29T04:10:40.001Z"},409)
await verify("SUBMITTED",request,409,{drift:true})
await verify("SUBMITTED",request,401,{auth:false})
await verify("SUBMITTED",request,404,{owner:false})
await verify("PREPARED",request,404)
await verify("SUBMITTED",{status:"UNSUPPORTED"},400)
await verify("SUBMITTED",request,500,{readFailure:true})
console.log("ARCHIVE_ROUTE cases="+runs+" synthetic in-memory transport")
