// Source functions copied without any real credentials or runtime transport.
// Pin both the target project and all connections to the laboratory.
const FIREBASE_PROJECT_ID='fixture-lab-widemeet-project';
const fetch=()=>{throw Error('network disabled')};
export function validPushToken(t){return typeof t==="string"&&t.length>=30&&t.length<=4096&&!/\s/.test(t)}
export async function sendPush({project,access,token,id,fetcher=fetch,sessionBound=false}){
 // Generic lock-screen message, no meeting title, account, room, transcript, token or URL in payload.
 if(project!==FIREBASE_PROJECT_ID||!validPushToken(token)||!/^[0-9a-f-]{36}$/.test(id))throw Error("FCM_SCOPE");
 try{
 // With a notification block Android displays in the background without consulting
 // WideMeetMessagingService. Keep the browser alert in its own WebpushConfig.
 const notification={title:"WideMeet",body:"Nouvelle notification / New notification"};
 const message={token,data:{app_id:"WIDEMEET",notification_id:id},
  android:{ttl:"120s"},webpush:{headers:{TTL:"120"},notification:{...notification,tag:id}}};
 if(!sessionBound){
  // The separate, campaign-scoped CI sender still exercises mixed messages.
  message.notification=notification;
  message.android.notification={tag:id};
 }
 const r=await fetcher("https://fcm.googleapis.com/v1/projects/"+project+"/messages:send",{method:"POST",headers:{Authorization:"Bearer "+access,"Content-Type":"application/json"},body:JSON.stringify({message}),redirect:"error",signal:AbortSignal.timeout(10000)});
 const j=await r.json().catch(()=>null);const prefix="projects/"+project+"/messages/";
 if(r.ok&&typeof j?.name==="string"&&j.name.startsWith(prefix)&&/^[A-Za-z0-9_:%.-]{1,256}$/.test(j.name.slice(prefix.length)))return {status:"accepted",reference:j.name,error:null,revoke:false};
 const code=j?.error?.details?.find(x=>typeof x?.errorCode==="string")?.errorCode??j?.error?.status;
 if(["UNREGISTERED","SENDER_ID_MISMATCH"].includes(code))return {status:"rejected",reference:null,error:code,revoke:true};
 // No automatic retry on ambiguous provider outcome (prevents duplicate display).
 return {status:"uncertain",reference:null,error:"PROVIDER_UNCONFIRMED",revoke:false};
 }catch{return {status:"uncertain",reference:null,error:"PROVIDER_UNCONFIRMED",revoke:false}}
}

const enc=new TextEncoder(),dec=new TextDecoder(),scope='https://www.googleapis.com/auth/drive.file';
const b64=a=>{let s='';for(let i=0;i<a.length;i+=8192)s+=String.fromCharCode(...a.subarray(i,i+8192));return btoa(s)};
const bytes=s=>Uint8Array.from(atob(s),c=>c.charCodeAt(0));
export async function encryptArchive(data,password){const salt=crypto.getRandomValues(new Uint8Array(16)),iv=crypto.getRandomValues(new Uint8Array(12)),iterations=600000;const m=await crypto.subtle.importKey('raw',enc.encode(password),'PBKDF2',false,['deriveKey']);const k=await crypto.subtle.deriveKey({name:'PBKDF2',salt,iterations,hash:'SHA-256'},m,{name:'AES-GCM',length:256},false,['encrypt']);const ciphertext=await crypto.subtle.encrypt({name:'AES-GCM',iv,additionalData:enc.encode('grillad-backup-v1')},k,enc.encode(JSON.stringify(data)));return {format:'grillad-backup-v1',kdf:'PBKDF2-SHA256',iterations,salt:b64(salt),iv:b64(iv),ciphertext:b64(new Uint8Array(ciphertext))}}
const archiveBase=['items','cash','cash_recounts','preparations','stock_adjustments','sales','cash_receipts','expenses','purchases','targets','dimension_targets','service_policy','service_revisions','daily_summary'];
const archiveV2=[...archiveBase,'attendance_policy','attendance','attendance_corrections','missing_departures','missing_arrivals','notice_preference','notice_read'];
const archiveV3=[...archiveV2,'backup_preferences'];
export function validateArchiveScope(d,job){
 if(!d||!['grillad-business-export-v1','grillad-business-export-v2','grillad-business-export-v3'].includes(d.format)||d.org!==job.org||d.site!==job.site||!d.tables||Array.isArray(d.tables))throw Error('DRIVE_SCOPE');
 const names=d.format==='grillad-business-export-v3'?archiveV3:d.format==='grillad-business-export-v2'?archiveV2:archiveBase;
 if(Object.keys(d.tables).length!==names.length||names.some(n=>!Array.isArray(d.tables[n])||d.tables[n].length>10000||d.tables[n].some(r=>!r||r.org!==job.org||r.site!==job.site)))throw Error('DRIVE_SCOPE');
 // The export query returns at most one schedule for the owner of this lease.
 if(d.format==='grillad-business-export-v3'&&(
   d.tables.backup_preferences.length>1||
   (job.actor!==undefined&&d.tables.backup_preferences.some(r=>r.actor!==job.actor))
 ))throw Error('DRIVE_SCOPE');
 if(d.format!=='grillad-business-export-v1'&&d.tables.attendance.some(r=>r.photo!==null))throw Error('DRIVE_PHOTO');
 return true;
}
async function verifyPrevious(raw,password,job){
 const a=JSON.parse(raw);if(a.format!=='grillad-backup-v1'||a.kdf!=='PBKDF2-SHA256'||a.iterations!==600000)throw Error('DRIVE_VERIFY');
 const salt=bytes(a.salt),iv=bytes(a.iv);if(salt.length!==16||iv.length!==12)throw Error('DRIVE_VERIFY');
 const m=await crypto.subtle.importKey('raw',enc.encode(password),'PBKDF2',false,['deriveKey']);const k=await crypto.subtle.deriveKey({name:'PBKDF2',salt,iterations:600000,hash:'SHA-256'},m,{name:'AES-GCM',length:256},false,['decrypt']);
 const d=JSON.parse(dec.decode(await crypto.subtle.decrypt({name:'AES-GCM',iv,additionalData:enc.encode(a.format)},k,bytes(a.ciphertext))));
 validateArchiveScope(d,job);
}


export {archiveBase,archiveV2,archiveV3,verifyPrevious};
