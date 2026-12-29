"""Private, unsigned comparison on an approved, pre-provisioned Jobly runner."""
import hashlib, os, subprocess, sys, tempfile
from pathlib import Path
from export import HERE, export, require

def compare():
    checker = HERE.parent / '52508376205/check.py'
    require(hashlib.sha256(checker.read_bytes()).hexdigest()=='aa085677629ab1abbe43e951e37cfe064341069f6b95ed14da6ef9aa55596b59')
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
        expected = ["WM_ENDPOINT_IN_DEX","WM_UNSIGNED_ONLY 0.1.11 code=12 min=26 target=35 ABI=2 bytes=58359933 sha256=ba391bba7f9d8af13cbef320b65ec6e15194177fc0e169d9b702524590e712e7","WM_ALIAS_PRIVATE","WM_R12_STATIC 27076 100 48 630","WM_CLASSES 2291 00eb11440f4e54e2dcea5857405e398d2bdda47742e0abccefc96077b211fffb","WM_BINARY_MANIFEST 9f0419041acc685270c807e879752d43cdbb0aa71f10416ba120d5f851d21e0a","WM_ENTRIES 630 0153f5913a609704198e69ee3f65e466f4ef350264600a0bd710d661ca15d2bb","WM_DEX_COUNT 4","WM_ASSET_COUNT 12","WM_CHECKS_PASS"]
        for line in expected:
            if line not in actual:
                raise ValueError("rebuild differs: "+line.split()[0])
        print("WM_UNSIGNED_MATCH 12")
if __name__=="__main__":
    try:
        compare()
    except Exception as error:
        sys.exit("HOLD "+type(error).__name__)
