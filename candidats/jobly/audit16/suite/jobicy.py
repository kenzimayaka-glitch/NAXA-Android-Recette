"""Lecture Jobicy isolée. Aucune dépendance Jobly, base, clé, persistance ou redirection."""
import datetime as dt, hashlib, http.client, json, re, ssl, sys, os, unicodedata
from collections import Counter
from urllib.parse import urlsplit

PATH="/api/jobs?count=20&tag=cameroon,cameroun,douala,yaounde,africa"
def parse_time(raw):
    if not isinstance(raw,str):return None
    try:
        value=dt.datetime.fromisoformat(raw)
        return value.astimezone(dt.timezone.utc) if value.tzinfo else None
    except (TypeError,ValueError,OverflowError):return None

def norm(v):
    if not isinstance(v,str):return ""
    return " ".join(unicodedata.normalize("NFKC",v).casefold().split())

def geo(raw):
    value=norm(raw)
    if not value:return "unspecified"
    tokens=[p.strip() for p in re.split(r"[,;|]",value)]
    if any(not p or not re.fullmatch(r"[^\W\d_]+(?:[ '-][^\W\d_]+)*",p) for p in tokens):return "ambiguous"
    if re.search(r"\b(except|excluding|outside|unless|not|no|sauf|excluding|only|restricted|excl|exclude|without|hors|sans)\b",value):return "ambiguous"
    if {"cameroon","cameroun","cm"} & set(tokens):return "explicitRemoteCM"
    if any(s in value for s in ("camer","douala","yaound","africa","afrique","emea","anywhere","world","global","remote","international")):return "unspecified"
    return "noExplicitCM"

def safe_url(u):
    return isinstance(u,str) and bool(re.fullmatch(r"https://jobicy\.com/jobs/[a-zA-Z0-9][a-zA-Z0-9_-]{0,239}/?",u))

def inspect(rows,now):
    reasons=Counter();areas=Counter();ids=set();urls=set();keys=set();eligible=[];duplicates=0
    for raw in rows:
        if not isinstance(raw,dict):reasons["badSchema"]+=1;continue
        d={k:raw.get(k) for k in ("id","jobGeo","jobTitle","companyName","pubDate","expiryDate","jobTypeSlugs","url")}
        region=geo(d["jobGeo"]);areas[region]+=1
        n=d["id"];u=d["url"];start=parse_time(d["pubDate"]);end=parse_time(d["expiryDate"])
        kind=d["jobTypeSlugs"]
        if type(n)!=int or not 0<n<2**53 or not safe_url(u):reason="invalidIdOrLink"
        elif n in ids or u.rstrip("/") in urls:reason="duplicate";duplicates+=1
        else:
            ids.add(n);urls.add(u.rstrip("/"))
            if region!="explicitRemoteCM":reason="noCountryEvidence"
            elif not isinstance(kind,list) or not kind or not all(isinstance(t,str) and t in ("full-time","part-time","contract") for t in kind):reason="nonEmploymentOrUnknown"
            elif not start or start>now or start<now-dt.timedelta(days=7):reason="publication"
            elif not end or end<=now:reason="expiredOrNoDeadline"
            elif not norm(d["jobTitle"]) or not norm(d["companyName"]):reason="missingCore"
            else:
                key=(norm(d["companyName"]),norm(d["jobTitle"]))
                if key in keys:reason="possibleRepostReview"
                else:
                    keys.add(key)
                    eligible.append({"id":n,"source":"Jobicy","url":u,"country":"CM","mode":"REMOTE","nativeApply":False,"expiry":end.isoformat()})
                    reason="requiresReview"
        reasons[reason]+=1
    assert sum(reasons.values())==len(rows)
    return dict(sample=len(rows),geoRaw=dict(areas),localCM=0,explicitRemoteCM=areas["explicitRemoteCM"],
                uniqueValidKeys=len(ids),duplicates=duplicates,exclusive=dict(reasons),
                forReview=len(eligible),reviewIds=[card["id"] for card in eligible][:3]),eligible

def fixtures():
    now=parse_time("2026-12-29T08:00:00+00:00")
    good=dict(id=123456,url="https://jobicy.com/jobs/test-role",jobGeo="Nigeria, Cameroon",
              companyName="Entreprise témoin",jobTitle="Test",jobTypeSlugs=["full-time"],
              pubDate="2026-12-28T12:00:00Z",expiryDate="2027-01-01T00:00:00Z")
    proof,items=inspect([good,good],now)
    assert proof["duplicates"]==1 and proof["forReview"]==1 and proof["localCM"]==0
    assert items[0]["source"]=="Jobicy" and items[0]["url"]==good["url"] and not items[0]["nativeApply"]
    rejects=[dict(jobGeo=g) for g in ("Anywhere","Africa","EMEA","Anywhere except Cameroon","USA","Douala",None,"Cameroon (excluded)")]
    rejects += [dict(url=u) for u in ("https://jobicy.com/", "https://jobicy.com.evil.test/jobs/a","https://jobicy.com/jobs/../a","https://jobicy.com/jobs/a?url=foo","http://jobicy.com/jobs/1")]
    rejects += [dict(jobTypeSlugs=["internship"]),dict(expiryDate=None),dict(expiryDate=now.isoformat()),dict(pubDate="2026-12-30T00:00:00Z"),dict(pubDate=""),dict(id=True)]
    for altered in rejects:assert not inspect([good|altered],now)[1]
    assert inspect([good,good|dict(id=123457,url="https://jobicy.com/jobs/test-copy")],now)[0]["exclusive"]["possibleRepostReview"]==1
    assert inspect([good|dict(jobGeo="Cameroun")],now)[0]["forReview"]==1
    return dict(negative=len(rejects),checks="attribution link no_native_submit id_dedup repost CM FR EN")

def once():
    evidence={"tests":fixtures(),"startedUTC":dt.datetime.now(dt.timezone.utc).isoformat(),"requested":1,"followed":0}
    if os.environ.get("GITHUB_RUN_ATTEMPT")!="1" or os.environ.get("GITHUB_REPOSITORY_ID")!="1362240027" or sys.argv[1:]!=["--read-once"]:
        raise RuntimeError("not the authorized job")
    c=http.client.HTTPSConnection("jobicy.com",timeout=15,context=ssl.create_default_context())
    try:
        c.request("GET",PATH,headers={"Accept":"application/json","Accept-Encoding":"identity","User-Agent":"Jobly/16 catalog-rights-review","Connection":"close"})
        r=c.getresponse();evidence["http"]=r.status
        if r.status==200 and r.getheader("Content-Type","").split(";")[0].strip().lower()=="application/json":
            wire=r.read(2097153)
            if len(wire)>2097152:raise ValueError()
            payload=json.loads(wire)
            rows=payload.get("jobs")
            if not isinstance(rows,list) or len(rows)>20 or len(rows)!=payload.get("jobCount"):raise ValueError()
            evidence.update(sha256=hashlib.sha256(wire).hexdigest(),hasMore=bool(payload.get("hasMore")))
            evidence.update(inspect(rows,dt.datetime.now(dt.timezone.utc))[0])
        else:evidence["unusable"]=True
    except Exception as e:evidence["error"]=type(e).__name__
    finally:c.close()
    return evidence
if __name__=="__main__":
    print(json.dumps(once() if sys.argv[1:] else fixtures(),sort_keys=True))
