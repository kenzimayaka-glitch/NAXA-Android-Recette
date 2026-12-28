-- D1 only. The durable request window is global across PoPs.
CREATE TABLE requests (id TEXT PRIMARY KEY, at INTEGER NOT NULL);
CREATE INDEX request_time ON requests(at);
CREATE TRIGGER quota BEFORE INSERT ON requests WHEN (SELECT count(*) FROM requests WHERE at>unixepoch()-60)>=24 BEGIN SELECT RAISE(ABORT,'quota'); END;
CREATE TABLE challenges (nonce TEXT PRIMARY KEY, dossier TEXT NOT NULL, born INTEGER NOT NULL);
CREATE INDEX challenge_time ON challenges(born);
CREATE TABLE proofs (nonce TEXT PRIMARY KEY REFERENCES challenges(nonce), dossier TEXT NOT NULL UNIQUE, token_hash TEXT NOT NULL UNIQUE, broker TEXT NOT NULL UNIQUE, job TEXT NOT NULL UNIQUE, artifact TEXT NOT NULL UNIQUE, born INTEGER NOT NULL);
CREATE TRIGGER fresh BEFORE INSERT ON proofs WHEN NOT EXISTS (SELECT 1 FROM challenges WHERE nonce=NEW.nonce AND dossier=NEW.dossier AND born<=unixepoch() AND born>unixepoch()-90) BEGIN SELECT RAISE(ABORT,'challenge'); END;
CREATE TABLE receipts (seq INTEGER PRIMARY KEY, dossier TEXT UNIQUE NOT NULL REFERENCES proofs(dossier), previous TEXT UNIQUE NOT NULL, head TEXT UNIQUE NOT NULL, payload TEXT NOT NULL, signature TEXT NOT NULL);
CREATE TRIGGER append_chain BEFORE INSERT ON receipts WHEN NEW.seq!=COALESCE((SELECT max(seq) FROM receipts),0)+1 OR NEW.previous!=COALESCE((SELECT head FROM receipts ORDER BY seq DESC LIMIT 1),printf('%064d',0)) OR NOT EXISTS (SELECT 1 FROM proofs WHERE dossier=NEW.dossier AND born<=unixepoch() AND born>unixepoch()-900) BEGIN SELECT RAISE(ABORT,'chain'); END;
CREATE TRIGGER no_edit BEFORE UPDATE ON receipts BEGIN SELECT RAISE(ABORT,'immutable'); END;
CREATE TRIGGER no_delete BEFORE DELETE ON receipts BEGIN SELECT RAISE(ABORT,'immutable'); END;
CREATE TRIGGER no_rewrite BEFORE UPDATE ON proofs BEGIN SELECT RAISE(ABORT,'immutable'); END;
CREATE TRIGGER no_reuse BEFORE DELETE ON proofs BEGIN SELECT RAISE(ABORT,'immutable'); END;
CREATE TABLE checks (dossier TEXT NOT NULL REFERENCES proofs(dossier), phase TEXT NOT NULL CHECK(phase IN ('source','ancestry','execution','suite','broker','archive')), verified INTEGER NOT NULL, PRIMARY KEY(dossier,phase));
CREATE TRIGGER all_checked BEFORE INSERT ON receipts WHEN (SELECT count(*) FROM checks WHERE dossier=NEW.dossier AND verified>unixepoch()-90 AND verified<=unixepoch())!=6 BEGIN SELECT RAISE(ABORT,'incomplete'); END;
