import {createRequire} from "node:module"
import fs from "node:fs"
const req=createRequire(process.env.MODULE_ROOT+"/package.json")
const {Miniflare}=req("miniflare")
const mf=new Miniflare({modules:true,scriptPath:"real.mjs",compatibilityDate:"2025-04-01",host:"127.0.0.1",port:0,
  modulesRules:[{type:"ESModule",include:["**/*.mjs"]}],bindings:{FIXTURE:fs.readFileSync("case.json","utf8")},
  cf:false, outboundService:()=>new Response(null,{status:403})})
try{
 const r=await mf.dispatchFetch("http://localhost/check")
 if(r.status!==200||await r.text()!=="OK")throw Error("runtime")
 console.log("RUNTIME_OK")
}finally{await mf.dispose()}
