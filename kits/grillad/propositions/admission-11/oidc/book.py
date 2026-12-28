"""One purpose only. The checkpoint must be held separately from the ledger."""
import sqlite3,secrets,time
from trust import need,equal,canonical,sha,detached,Reject
from jwt_lab import audience
DOMAIN=b'GrillaD:no-release:lab-receipt:v1\0'
ZERO='0'*64
def ledger(path):
    db=sqlite3.connect(path,isolation_level=None,timeout=3)
    db.execute('pragma synchronous=FULL')
    db.execute('create table if not exists challenge (n text primary key, body text unique, start integer, consumed integer)')
    db.execute('create table if not exists history (num integer primary key, nonce text unique, token_hash text unique, subject text unique, t integer)')
    return db

def challenge(db,body):
    nonce=secrets.token_hex(32)
    start=int(time.time())
    try: db.execute('insert into challenge values(?,?,?,0)',(nonce,sha(canonical(body)),start))
    except sqlite3.IntegrityError: raise Reject('duplicate-request') from None
    return nonce,start,audience(nonce,body)

def chain(db):
    h=ZERO
    rows=db.execute('select * from history order by num').fetchall()
    for idx,row in enumerate(rows,1):
        need(idx==row[0],'gap')
        h=sha(canonical([h,*row]))
    return [len(rows),h]

def consume(db,nonce,body,jti,now,expires,anchor):
    db.execute('begin immediate')
    try:
        equal(chain(db),anchor,'checkpoint')
        row=db.execute('select body,start,consumed from challenge where n=?',(nonce,)).fetchone()
        need(row is not None and row[2]==0,'used')
        need(row[0]==sha(canonical(body)) and row[1]<=now<min(expires,row[1]+90),'challenge')
        db.execute('update challenge set consumed=1 where n=?',(nonce,))
        try: db.execute('insert into history values(NULL,?,?,?,?)',(nonce,jti,row[0],now))
        except sqlite3.IntegrityError: raise Reject('replay') from None
        out=chain(db)
        db.commit()
        return out
    except BaseException:
        db.rollback()
        raise

def check(pin,pub,msg,sig,checkpoint):
    equal(sha(pub),pin,'pin')
    detached(pub,DOMAIN+bytes.fromhex(sha(canonical(msg))),sig)
    equal(msg['checkpoint'],checkpoint,'checkpoint')
    need(msg['commercial'] is False and msg['kind']=='lab-only','authority')
