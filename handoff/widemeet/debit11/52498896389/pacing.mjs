// Laboratory only. Never enable back-to-back polling on a failed or empty pass.
export function idle(published,workMs){
 if(!Number.isSafeInteger(published)||published<1||!Number.isFinite(workMs)||workMs<0)return 2000
 return Math.min(2000,Math.max(0,8000-workMs))
}
