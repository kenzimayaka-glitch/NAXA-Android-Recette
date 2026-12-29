"""Prepare private capsule input only after authenticated metadata read-back, without credentials."""
import io, json, base64, time, datetime as dt, re, hashlib, zipfile
import gate
def pack(mode,run,sender,receiver,job,index,archive=None,review=None):
    check=gate.need
    check(type(run) is str and re.fullmatch("[0-9]+",run) and job["id"]==int(run)
        and job["repository"]["full_name"]=="kenzimayaka-glitch/NAXA"
        and job["head_repository"]["full_name"]=="kenzimayaka-glitch/NAXA"
        and job["head_branch"]=="main" and job["event"]=="workflow_dispatch"
        and job["path"]==".github/workflows/my-naxa-gate.yml"
        and job["run_attempt"]==1 and job["status"]=="in_progress"
        and job["head_sha"]==review["head"] and re.fullmatch("[a-f0-9]{40}",review["head"]),"RUN")
    check(re.fullmatch("[0-9a-f]{64}",sender) and sender==review["sender"] and
        receiver["name"].startswith("mn-receive-") and re.fullmatch("mn-receive-[0-9a-f]{64}",receiver["name"])
        and receiver["name"][11:]!=sender and receiver["expired"] is False and
        receiver["workflow_run"]["id"]==job["id"] and receiver["workflow_run"]["head_sha"]==job["head_sha"]
        and receiver["size_in_bytes"]<1000,"RECEIVER")
    check(mode in ("publish-360","receive") and mode==review["operation"],"OPERATION")
    gate.files(index)
    files={"360.sha256":index}
    if mode=="publish-360":
        check(archive is not None and gate.sha(archive)==gate.ZIP,"ARCHIVE")
        edge=review["edge"]
        check(edge["slug"]=="naxa-control-360" and edge["status"]=="ACTIVE" and
            review["deployment"]==gate.BASE and review["preview_protected"] is True and
            review["rollback_confirmed"] is True and review["no_pending"] is True,"ADMISSION")
        audit=review["audit"]
        stamp=dt.datetime.fromisoformat(audit["observed"].replace("Z","+00:00"))
        check(stamp.tzinfo is not None and audit["requests"]==audit["revoked"] and
              audit["events_since_approval"]==audit["pending_material"]==audit["synthetic_identities"]==0,"AUDIT")
        check(0<=time.time()-review["edge_observed"]<=600 and
              0<=time.time()-review["reviewed_at"]<=600,"EXPIRED")
        record=dict(version=edge["version"],sha256=edge["ezbr_sha256"],jwt=edge["verify_jwt"],
                    open_orders=audit["enabled"],windows=audit["windows"],project=review["project"],
                    observed=int(min(stamp.timestamp(),review["edge_observed"],review["reviewed_at"])),run=run,
                    preview=review["preview_manifest"],rollback=review["deployment"],reviewed=True)
        # Bind to the exact dispatch without editing the local environment.
        check(record["sha256"]==gate.STAFF_SHA and record["version"]==5 and record["jwt"] is True and
            record["project"]==gate.PORT and record["preview"]==gate.STATIC and
            record["windows"]==record["open_orders"]==0 and 0<=time.time()-record["observed"]<=600,"STAFF_RECEIPT")
        files.update({"360.zip":archive,"staff.json":json.dumps(record).encode()})
    return json.dumps({name:base64.b64encode(data).decode() for name,data in files.items()}).encode()
