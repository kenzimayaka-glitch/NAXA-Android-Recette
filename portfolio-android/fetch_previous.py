import subprocess,os,io,zipfile,pathlib
def request(path):
    return subprocess.run(['gh','api','repos/'+REPO+'/actions/'+path],capture_output=True,check=True).stdout
app=os.environ['GITHUB_REF_NAME'].split('/')[2]
item=parse(request('artifacts/'+str(prior['artifact'])))
id,sha=artifact([item],'protected-'+app+'-'+str(prior['run']),prior['run'],prior['zip'])
data=request('artifacts/'+str(id)+'/zip')
need(digest(data)==sha,'corruption')
with zipfile.ZipFile(io.BytesIO(data)) as z:
    need(z.namelist()==['release.cms'] and z.infolist()[0].file_size<=400000000,'prior format')
    (pathlib.Path(os.environ['RUNNER_TEMP'])/'input/previous.cms').write_bytes(z.read('release.cms'))
