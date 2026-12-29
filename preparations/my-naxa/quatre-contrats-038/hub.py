"""Ephemeral protocol fixture. Only on Jobly host loopback, through emulator reverse."""
import bench as b
import socket, hashlib, json, os
def enc(v):return b.base64.b64encode(v).decode("ascii")
def key(s):return enc(s.key.public_key().public_bytes(b.ser.Encoding.DER,b.ser.PublicFormat.SubjectPublicKeyInfo))
assert os.environ['GITHUB_REPOSITORY']=='kenzimayaka-glitch/NAXA'
b.db=b.Repo(':memory:')
b.signer=b.Sign()
notice=b.Sign()
b.directory=d=b.Directory()
b.hub=b.Authority(b.db,d,b.signer)
with socket.socket() as server:
    server.settimeout(100)
    server.bind(('127.0.0.1',18642))
    server.listen(1)
    conn,_=server.accept()
    with conn,conn.makefile('rwb') as conn_io:
        conn.settimeout(50)
        def send(v):
            conn_io.write((json.dumps(v)+'\n').encode())
            conn_io.flush()
        send(dict(join=key(b.signer),notice=key(notice)))
        approved=False
        while True:
            line=conn_io.readline(12000)
            if not line:break
            q=json.loads(line)
            op=q['op']
            if op=='JOIN':
                raw=q['body'].encode()
                _,ref,_=b.parse(raw)
                body,headers=b.hub.exchange(d.transport,'POST',b.PATH,b.MIME,raw)
                assert headers['Cache-Control']=='no-store'
                b.reject(lambda:b.hub.exchange(d.transport,'POST',b.PATH,b.MIME,raw))
                if not approved:
                    assignment=d.bind(ref)
                    bad=d.permit(ref,'APPROVE',assignment.stamp(),product='naxa_logistics')
                    b.reject(lambda:b.hub.decide(d.staff,ref,'APPROVE',b.uid(),bad))
                    b.reject(lambda:b.send(b.request(ref,'STATUS'),ctx=d.foreign))
                    assert b.decide(ref,'APPROVE',assignment.stamp())=='APPROVED'
                    approved=True
                send(dict(body=body.decode(),sig=headers['X-Collect-Signature']))
            elif op=='NOTICE':
                # Test only. No package or download endpoint, no authority in production.
                nonce=q['nonce']
                assert b.identifier(nonce,True)
                fields=['collect-release-v1',b.PRODUCT,'commercial','published',nonce,'36','0.36','26','1',hashlib.sha256(b'X').hexdigest(),'a'*64,'b'*40,'SYNTHETIC-LAB','1','1','1','Essai','Lab']
                body='\n'.join(fields)
                send(dict(body=body,sig=enc(notice.sign(body.encode()))))
            elif op=='WITHDRAW':
                assert approved and q['ref']==ref
                assert b.decide(ref,'WITHDRAW',assignment.stamp())=='REVOKED'
                assert not d.live and not b.db.read(ref).outstanding
                send(dict(closed=True))
            elif op=='FINISH':
                assert approved and not d.live and not b.db.run('select 1 from requests where phase!="REVOKED" or outstanding').fetchall()
                send(dict(clean=True))
                b.db.conn.close()
                break
            else:raise AssertionError()
