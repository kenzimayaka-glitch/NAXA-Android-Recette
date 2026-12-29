"""Private, unsigned comparison on an approved, pre-provisioned Jobly runner."""
import hashlib, os, subprocess, sys, tempfile
from pathlib import Path
from export import HERE, export, require

def compare():
    checker = HERE.parent / '52521660517/check.py'
    require(hashlib.sha256(checker.read_bytes()).hexdigest()=='a2b32a985e77463726a4045de187d222ead756a1195a3ad5f722a0e08d94000a')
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
        expected = ["WM_ENDPOINT_IN_DEX","WM_UNSIGNED_ONLY 0.1.12 code=13 min=26 target=35 ABI=2 bytes=58376317 sha256=9064f1117752d568874fbb24ed4b416d956ca15f89e5a1e0abf6b1d0f2926257","WM_ALIAS_PRIVATE","WM_R13_STATIC 27078 100 50 630","WM_CLASSES 2293 c1dd43424bb49d22d9af94a8acc9a4690db848ce6db762f4c76ffdea59fb6e5c","WM_BINARY_MANIFEST 41a96fd0c74aa1ec7d119a91b3d578407524b783f9ef812afcb3c8b76aefb902","WM_ENTRIES 630 09addee48c7dc58c920ac0fff70ee5297a83f271f3e832f137aecb1b829ac8fc","WM_DEX_COUNT 4","WM_ASSET_COUNT 12","WM_CHECKS_PASS"]
        for line in expected:
            if line not in actual:
                raise ValueError("rebuild differs: "+line.split()[0])
        print("WM_UNSIGNED_MATCH 13")
if __name__=="__main__":
    try:
        compare()
    except Exception as error:
        sys.exit("HOLD "+type(error).__name__)
