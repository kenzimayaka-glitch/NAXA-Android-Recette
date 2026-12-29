import hashlib, pathlib, concurrent.futures, os, urllib.request, time, json, shutil
from pathlib import Path
from xml.etree import ElementTree as ET
os.chdir(os.environ['RUNNER_TEMP'])
pins=json.loads(Path('product.json').read_text())
work=Path('mnstaff')
work.mkdir()
source=work/'android'
prefix="https://raw.githubusercontent.com/audreymendomo23-netizen/FAMILLE-NAXA/7b3854a41d8ee21b26c1ed5f6954c83e59cfe9d4/apps/android/my-naxa/"
def download(item):
    path,pin=item
    assert not path.startswith('/') and '..' not in path
    dest=source/path
    for n in range(3):
        try:
            with urllib.request.urlopen(prefix+path,timeout=30) as response:
                assert response.geturl()==prefix+path
                data=response.read(4000000)
            assert hashlib.sha1(b'blob '+str(len(data)).encode()+bytes([0])+data).hexdigest()==pin
            dest.parent.mkdir(exist_ok=True,parents=True)
            dest.write_bytes(data)
            return True
        except urllib.error.HTTPError as e:
            if e.code in (401,403,404):print("MN_HTTP",e.code);return False
        except Exception:pass
        time.sleep(1+n)
    return False
with concurrent.futures.ThreadPoolExecutor(5) as pool:
    matches=list(pool.map(download,pins.items()))
print('MN_SOURCE',sum(matches),len(matches))
assert all(matches)
m=ET.parse(source/'src/main/AndroidManifest.xml').find('application')
a='{http://schemas.android.com/apk/res/android}'
assert m.attrib[a+'allowBackup']==m.attrib[a+'fullBackupContent']=='false'
assert m.attrib[a+'dataExtractionRules']=='@xml/staff_no_extraction'
r=ET.parse(source/'src/main/res/xml/staff_no_extraction.xml')
for t in ('cloud-backup','device-transfer'):
    x=r.find(t)
    assert {v.attrib['domain'] for v in x if v.tag=='exclude' and v.attrib['path']=='.'}==set('root file database sharedpref external device_root device_file device_database device_sharedpref'.split())
for p in (source/'src/main').rglob('*.kt'):
    text=p.read_text()
    assert not any(s in text for s in ('ACTION_CREATE_DOCUMENT','ACTION_OPEN_DOCUMENT','SafArchiveDocuments','ArchiveTransfer'))
print('MN_MANIFEST_OK')
for name,package in [('ArchiveTransfer.java','cm/naxa/shared/backup'),('InstitutionalDisplay.java','cm/naxa/mynaxa'),('ArchiveProbe.java','cm/naxa/mynaxa')]:
    dest=source/'src/androidTest/java'/package/name
    dest.parent.mkdir(exist_ok=True,parents=True)
    shutil.copyfile(name,dest)
shutil.copyfile('bench.sh',work/'bench.sh')
