-- Executable specification only. Run in a disposable, local database.
-- Sessions here represent verified, authenticated contexts, never client inputs.
BEGIN;
SET LOCAL search_path=pg_catalog,pg_temp;
CREATE TEMP TABLE sessions(
 sid uuid PRIMARY KEY, principal uuid NOT NULL, org uuid NOT NULL,
 audience text NOT NULL, staff boolean NOT NULL, strong boolean NOT NULL,
 started timestamptz NOT NULL, deadline timestamptz NOT NULL, live boolean NOT NULL DEFAULT true);
CREATE TEMP TABLE decisions(
 decision uuid PRIMARY KEY, issuer uuid NOT NULL, approver uuid NOT NULL,
 actor uuid NOT NULL, org uuid NOT NULL, purpose text NOT NULL CHECK(purpose='commercial'),
 starts timestamptz NOT NULL, ends timestamptz NOT NULL, active boolean NOT NULL,
 epoch bigint NOT NULL CHECK(epoch>0), CHECK(issuer<>approver AND actor NOT IN (issuer,approver) AND starts<ends));
CREATE TEMP TABLE allowed(
 decision uuid REFERENCES decisions, site uuid NOT NULL, label text NOT NULL,
 role_code text NOT NULL CHECK(role_code IN ('SELLER','SUPERVISOR')),
 PRIMARY KEY(decision,site), CHECK(length(btrim(label)) BETWEEN 1 AND 96));
CREATE UNIQUE INDEX unique_caption ON allowed(decision,lower(btrim(label)));
CREATE TEMP TABLE assigned(
 decision uuid PRIMARY KEY REFERENCES decisions, request_id uuid UNIQUE NOT NULL,
 issuer uuid NOT NULL, epoch bigint NOT NULL, cancelled boolean NOT NULL DEFAULT false);
CREATE TEMP TABLE choices(
 decision uuid REFERENCES assigned, site uuid NOT NULL, label text NOT NULL,
 role_code text NOT NULL, PRIMARY KEY(decision,site));
CREATE TEMP TABLE receipts(
 sid uuid PRIMARY KEY REFERENCES sessions, decision uuid NOT NULL REFERENCES assigned, site uuid NOT NULL,
 epoch bigint NOT NULL, role_code text NOT NULL, deadline timestamptz NOT NULL,
 token uuid UNIQUE NOT NULL DEFAULT gen_random_uuid());
CREATE TEMP TABLE challenges(id uuid PRIMARY KEY DEFAULT gen_random_uuid(), sid uuid NOT NULL REFERENCES sessions,
 decision uuid NOT NULL REFERENCES decisions, site uuid NOT NULL, epoch bigint NOT NULL, until_at timestamptz NOT NULL,
 consumed boolean NOT NULL DEFAULT false);

-- The decision and approved site set are immutable policy input. Only a
-- trusted operator can materialize the pre-approved set, never a handset.
CREATE FUNCTION pg_temp.issue(s uuid,d uuid,r uuid) RETURNS boolean
LANGUAGE plpgsql AS $$
DECLARE a decisions; b sessions; old assigned;
BEGIN
 SELECT * INTO b FROM sessions WHERE sid=s AND live AND staff AND strong AND audience='naxa-control'
   AND started<=clock_timestamp() AND started>clock_timestamp()-interval '9 minutes'
   AND deadline>clock_timestamp() FOR SHARE;
 IF NOT FOUND THEN RETURN false; END IF;
 SELECT * INTO a FROM decisions WHERE decision=d AND issuer=b.principal AND org=b.org AND active
   AND starts<=clock_timestamp() AND ends>clock_timestamp() AND purpose='commercial' FOR UPDATE;
 IF NOT FOUND OR r IS NULL OR (SELECT count(*) FROM allowed WHERE decision=d)>100 THEN RETURN false; END IF;
 SELECT * INTO old FROM assigned WHERE decision=d;
 IF FOUND THEN RETURN old.request_id=r AND old.issuer=b.principal AND old.epoch=a.epoch AND NOT old.cancelled; END IF;
 INSERT INTO assigned VALUES(d,r,b.principal,a.epoch,false) ON CONFLICT DO NOTHING;
 IF NOT FOUND THEN RETURN false; END IF;
 INSERT INTO choices SELECT * FROM allowed WHERE decision=d;
 RETURN true;
END $$;
CREATE FUNCTION pg_temp.sites(s uuid,d uuid)
 RETURNS TABLE(site_key uuid,caption text,permitted_role text,gen bigint,expires timestamptz)
 LANGUAGE sql AS $$
 SELECT c.site,c.label,c.role_code,a.epoch,least(a.ends,b.deadline)
 FROM sessions b JOIN decisions a ON a.actor=b.principal AND a.org=b.org
 JOIN assigned x ON x.decision=a.decision AND x.epoch=a.epoch AND x.issuer=a.issuer AND NOT x.cancelled
 JOIN choices c ON c.decision=x.decision JOIN allowed u ON u.decision=c.decision AND u.site=c.site
  AND u.label=c.label AND u.role_code=c.role_code
 WHERE b.sid=s AND b.live AND b.strong AND NOT b.staff AND b.audience='naxa360'
 AND a.decision=d AND a.active AND a.purpose='commercial' AND a.starts<=clock_timestamp()
 AND b.started<=clock_timestamp() AND least(a.ends,b.deadline)>clock_timestamp()
 ORDER BY c.site FOR SHARE OF b,a,x,c,u
$$;
CREATE FUNCTION pg_temp.challenge(s uuid,d uuid,pick uuid) RETURNS uuid
LANGUAGE plpgsql AS $$
DECLARE v record; n uuid;
BEGIN
 IF EXISTS(SELECT FROM receipts WHERE sid=s) THEN RETURN NULL; END IF;
 BEGIN
  SELECT * INTO STRICT v FROM pg_temp.sites(s,d) WHERE pick IS NULL OR site_key=pick;
 EXCEPTION WHEN no_data_found OR too_many_rows THEN RETURN NULL;
 END;
 INSERT INTO challenges(sid,decision,site,epoch,until_at)
 VALUES(s,d,v.site_key,v.gen,least(v.expires,clock_timestamp()+interval '90 seconds')) RETURNING id INTO n;
 RETURN n;
END $$;
CREATE FUNCTION pg_temp.admit(s uuid,d uuid,pick uuid,nonce uuid) RETURNS uuid
LANGUAGE plpgsql AS $$
DECLARE v record; t uuid;
BEGIN
 IF nonce IS NULL THEN RETURN NULL; END IF;
 PERFORM 1 FROM sessions WHERE sid=s FOR UPDATE;
 IF NOT FOUND OR EXISTS(SELECT FROM receipts WHERE sid=s) THEN RETURN NULL; END IF;
 BEGIN
  SELECT * INTO STRICT v FROM pg_temp.sites(s,d) WHERE pick IS NULL OR site_key=pick;
 EXCEPTION WHEN no_data_found OR too_many_rows THEN RETURN NULL;
 END;
 UPDATE challenges SET consumed=true WHERE id=nonce AND sid=s AND decision=d AND site=v.site_key
 AND epoch=v.gen AND NOT consumed AND until_at>clock_timestamp();
 IF NOT FOUND THEN RETURN NULL; END IF;
 INSERT INTO receipts(sid,decision,site,epoch,role_code,deadline)
  VALUES(s,d,v.site_key,v.gen,v.permitted_role,least(v.expires,clock_timestamp()+interval '15 minutes'))
  RETURNING token INTO t;
 RETURN t;
END $$;
-- Internal authorization check for every protected operation. The role
-- argument denotes what the operation requires, never a role assigned by UI.
CREATE FUNCTION pg_temp.authorized(s uuid,t uuid,location uuid,needed text) RETURNS boolean
LANGUAGE sql AS $$
 SELECT exists(SELECT FROM receipts r CROSS JOIN LATERAL pg_temp.sites(r.sid,r.decision) a
  WHERE r.sid=s AND r.token=t AND r.site=location AND r.role_code=needed
  AND r.epoch=a.gen AND a.site_key=r.site AND a.permitted_role=r.role_code AND r.deadline>clock_timestamp())
$$;
CREATE FUNCTION pg_temp.withdraw(s uuid,d uuid) RETURNS boolean LANGUAGE plpgsql AS $$
BEGIN
 PERFORM 1 FROM sessions b JOIN decisions a ON a.org=b.org AND a.issuer=b.principal
 WHERE b.sid=s AND a.decision=d AND b.staff AND b.live AND b.strong AND b.audience='naxa-control'
 AND b.started<=clock_timestamp() AND b.started>clock_timestamp()-interval '9 minutes'
 AND b.deadline>clock_timestamp() FOR SHARE OF b FOR UPDATE OF a;
 IF NOT FOUND THEN RETURN false; END IF;
 UPDATE decisions SET active=false,epoch=epoch+1 WHERE decision=d AND active;
 UPDATE assigned SET cancelled=true WHERE decision=d;
 DELETE FROM receipts WHERE decision=d;
 RETURN true;
END $$;
CREATE TEMP TABLE passed(k text PRIMARY KEY);
CREATE FUNCTION pg_temp.verify(k text,result boolean) RETURNS void LANGUAGE plpgsql AS $$
BEGIN
 IF result IS DISTINCT FROM true THEN RAISE EXCEPTION 'CHECK %',k; END IF;
 INSERT INTO passed VALUES(k);
END $$;
DO $$
DECLARE
 org uuid:=gen_random_uuid(); actor uuid:=gen_random_uuid(); staff uuid:=gen_random_uuid();
 approver uuid:=gen_random_uuid(); supervisor uuid:=gen_random_uuid(); seller uuid:=gen_random_uuid();
 op uuid:=gen_random_uuid(); app uuid:=gen_random_uuid(); wrong uuid:=gen_random_uuid();
 other uuid:=gen_random_uuid(); stale uuid:=gen_random_uuid(); n uuid:=gen_random_uuid();
 first uuid:=gen_random_uuid(); multi uuid:=gen_random_uuid(); no_site uuid:=gen_random_uuid();
 req uuid:=gen_random_uuid(); parent uuid; t uuid; baseline timestamptz:=clock_timestamp();
BEGIN
 INSERT INTO sessions VALUES
 (op,staff,org,'naxa-control',true,true,baseline,baseline+interval '1 hour',true),
 (stale,staff,org,'naxa-control',true,true,baseline-interval '10 minutes',baseline+interval '1 hour',true),
 (app,actor,org,'naxa360',false,true,baseline,baseline+interval '1 hour',true),
 (other,gen_random_uuid(),org,'naxa360',false,true,baseline,baseline+interval '1 hour',true),
 (wrong,actor,gen_random_uuid(),'naxa360',false,true,baseline,baseline+interval '1 hour',true);
 FOREACH parent IN ARRAY ARRAY[first,multi,no_site] LOOP
  INSERT INTO decisions VALUES(parent,staff,approver,actor,org,'commercial',baseline,baseline+interval '30 days',true,1);
 END LOOP;
 INSERT INTO allowed VALUES (first,seller,'Nord','SELLER'),(multi,seller,'Nord','SELLER'),(multi,supervisor,'Sud','SUPERVISOR');
 PERFORM pg_temp.verify('A01',NOT pg_temp.issue(app,first,req));
 PERFORM pg_temp.verify('A02',NOT pg_temp.issue(stale,first,req));
 PERFORM pg_temp.verify('A03',pg_temp.issue(op,first,req));
 PERFORM pg_temp.verify('A04',pg_temp.issue(op,first,req));
 PERFORM pg_temp.verify('A05',(SELECT count(*)=1 FROM assigned) AND (SELECT count(*)=1 FROM choices));
 PERFORM pg_temp.verify('A06',NOT pg_temp.issue(op,first,gen_random_uuid()));
 PERFORM pg_temp.verify('A07',NOT pg_temp.issue(op,multi,req));
 PERFORM pg_temp.verify('A08',pg_temp.issue(op,no_site,gen_random_uuid()));
 PERFORM pg_temp.verify('A09',pg_temp.admit(app,no_site,NULL,gen_random_uuid()) IS NULL);
 PERFORM pg_temp.verify('A10',pg_temp.issue(op,multi,gen_random_uuid()));
 PERFORM pg_temp.verify('A11',(SELECT count(*)=2 FROM pg_temp.sites(app,multi)));
 PERFORM pg_temp.verify('A12',(SELECT count(*)=0 FROM pg_temp.sites(other,multi)));
 PERFORM pg_temp.verify('A13',(SELECT count(*)=0 FROM pg_temp.sites(wrong,multi)));
 PERFORM pg_temp.verify('A14',pg_temp.admit(app,multi,NULL,gen_random_uuid()) IS NULL);
 PERFORM pg_temp.verify('A15',pg_temp.admit(app,multi,gen_random_uuid(),gen_random_uuid()) IS NULL);
 PERFORM pg_temp.verify('A32',pg_temp.admit(app,first,NULL,gen_random_uuid()) IS NULL);
 n:=pg_temp.challenge(app,first,NULL);
 PERFORM pg_temp.verify('A33',pg_temp.admit(app,multi,seller,n) IS NULL);
 PERFORM pg_temp.verify('A34',pg_temp.admit(other,first,NULL,n) IS NULL);
 t:=pg_temp.admit(app,first,NULL,n);
 PERFORM pg_temp.verify('A16',pg_temp.authorized(app,t,seller,'SELLER'));
 PERFORM pg_temp.verify('A17',NOT pg_temp.authorized(app,t,seller,'SUPERVISOR'));
 PERFORM pg_temp.verify('A18',NOT pg_temp.authorized(app,t,supervisor,'SELLER'));
 PERFORM pg_temp.verify('A19',NOT pg_temp.authorized(other,t,seller,'SELLER'));
 PERFORM pg_temp.verify('A20',pg_temp.admit(app,multi,supervisor,gen_random_uuid()) IS NULL);
 UPDATE receipts SET deadline=baseline WHERE sid=app;
 PERFORM pg_temp.verify('A21',NOT pg_temp.authorized(app,t,seller,'SELLER'));
 DELETE FROM receipts WHERE sid=app;
 PERFORM pg_temp.verify('A22',pg_temp.admit(app,first,NULL,n) IS NULL);
 n:=pg_temp.challenge(app,multi,supervisor);
 PERFORM pg_temp.verify('A35',pg_temp.admit(app,multi,seller,n) IS NULL);
 UPDATE challenges SET until_at=baseline WHERE id=n;
 PERFORM pg_temp.verify('A36',pg_temp.admit(app,multi,supervisor,n) IS NULL);
 t:=pg_temp.admit(app,multi,supervisor,pg_temp.challenge(app,multi,supervisor));
 PERFORM pg_temp.verify('A23',pg_temp.authorized(app,t,supervisor,'SUPERVISOR'));
 PERFORM pg_temp.verify('A24',NOT pg_temp.withdraw(other,multi));
 PERFORM pg_temp.verify('A25',pg_temp.withdraw(op,multi));
 PERFORM pg_temp.verify('A26',NOT pg_temp.authorized(app,t,supervisor,'SUPERVISOR'));
 PERFORM pg_temp.verify('A27',(SELECT count(*)=0 FROM pg_temp.sites(app,multi)));
 PERFORM pg_temp.verify('A28',NOT pg_temp.issue(op,multi,gen_random_uuid()));
 UPDATE sessions SET strong=false WHERE sid=app;
 PERFORM pg_temp.verify('A37',pg_temp.challenge(app,first,NULL) IS NULL);
 UPDATE sessions SET strong=true WHERE sid=app;
 t:=pg_temp.admit(app,first,seller,pg_temp.challenge(app,first,seller));
 PERFORM pg_temp.verify('A29',pg_temp.authorized(app,t,seller,'SELLER'));
 UPDATE sessions SET live=false WHERE sid=app;
 PERFORM pg_temp.verify('A30',NOT pg_temp.authorized(app,t,seller,'SELLER'));
 UPDATE sessions SET live=true WHERE sid=app;
 UPDATE decisions SET ends=baseline+interval '1 microsecond' WHERE decision=first;
 PERFORM pg_temp.verify('A31',NOT pg_temp.authorized(app,t,seller,'SELLER'));
END $$;
SELECT 'PERMANENT17_'||count(*) FROM passed;
ROLLBACK;
