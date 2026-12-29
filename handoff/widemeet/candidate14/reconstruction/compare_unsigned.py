"""Private, unsigned comparison on an approved, pre-provisioned Jobly runner."""
import hashlib, os, subprocess, sys, tempfile
from pathlib import Path
from export import HERE, export, require

def compare():
    checker = HERE.parent / '52543621704/check.py'
    require(hashlib.sha256(checker.read_bytes()).hexdigest()=='5bd81eb314c08f48594591df2ea8ae47a9137be2f6b84265739820975a21692f')
    url = os.environ["ORG_GRADLE_PROJECT_WM_AUTH_FUNCTION_URL"]
    require(hashlib.sha256(url.encode()).hexdigest()=='3664603c0bd78e42c18c29fe05102c780f36ed0108f02bf229356481804dbb22')
    require(os.environ.get('GITHUB_ACTIONS')=='true' and os.environ.get("GITHUB_REPOSITORY")=='kenzimayaka-glitch/NAXA')
    require(os.environ.get("GITHUB_REF","").startswith("refs/heads/qa/widemeet-"))
    require(not os.environ.get('PYTHONOPTIMIZE') and not os.environ.get('GRADLE_OPTS'))
    with tempfile.TemporaryDirectory(dir=os.environ['RUNNER_TEMP']) as td:
        out = Path(td)/'source'
        export(Path(sys.argv[1]), out, git=True)
        cwd = out/'apps/android/widemeet/standalone'
        def run(args):
            return subprocess.check_output(args, cwd=cwd, stderr=subprocess.DEVNULL).decode()
        version=run(['gradle','--offline','--version'])
        require('Gradle 8.14.3' in version and 'JVM: 17.' in ' '.join(version.split()))
        command = 'timeout 15m gradle --no-daemon --max-workers=1 -Dorg.gradle.internal.repository.initial.backoff=3000 -Dorg.gradle.jvmargs=-Xmx5g -Pkotlin.compiler.execution.strategy=in-process -PWM_MEDIA_ENABLED=true -PWM_CONNECT_ENABLED=true -PWM_PUSH_ENABLED=true -PWM_MAIL_ENABLED=true -PWM_CHAT_MEDIA_ENABLED=true -PWM_SUPPORT_RECOVERY_ENABLED=true -PWM_RECOVERY_ENABLED=true -PWM_REPORTS_ENABLED=true -PWM_EXTERNAL_ENABLED=true -PWM_NOTICES_ENABLED=true -PWM_PRESENCE_ENABLED=true -PWM_RECORDING_STORAGE_ENABLED=true -PWM_SERIES_ENABLED=true -PWM_MINUTES_ENABLED=true :widemeet:assembleRelease'.split()
        command.insert(command.index('gradle')+1, '--offline')
        subprocess.run(command, check=True, cwd=cwd, stdout=subprocess.DEVNULL, stderr=subprocess.DEVNULL)
        actual = run(['python3','-I',str(checker)]).splitlines()
        expected = ["WM_ENDPOINT_IN_DEX","WM_UNSIGNED_ONLY 0.1.13 code=14 min=26 target=35 ABI=2 bytes=58376321 sha256=23e972c8688e5fbb47646ceb40425be4bd449cf0a2c13c9e49010e58dba30082","WM_ALIAS_PRIVATE","WM_R14_STATIC 27078 100 50 630","WM_CLASSES 2293 3bc392082e95985614f59ef30484cd1fb154c7d3fbe7481f9293578c09748888","WM_BINARY_MANIFEST 75c9daed545eded646579d574486f7b54bcb2974d5f77fab0d76c5b46cc00e98","WM_ENTRIES 630 b7270436ec3892f616b34cad1b3f44ae44d5d8ae8c996db1e71fd7ac22550363","WM_DEX_COUNT 4","WM_ASSET_COUNT 12","WM_CHECKS_PASS"]
        for line in expected:
            if line not in actual:
                raise ValueError("rebuild differs: "+line.split()[0])
        print("WM_UNSIGNED_MATCH 14")
if __name__=="__main__":
    try:
        compare()
    except Exception as error:
        sys.exit("HOLD "+type(error).__name__)
