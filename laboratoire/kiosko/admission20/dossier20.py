#!/usr/bin/env python3
"""Kiosko 20 · private, operator-invoked Jobly build. No route to signing or publishing."""
import argparse
from collections import Counter
import hashlib
import json
import os
from pathlib import Path
import re
import subprocess
import sys
import xml.etree.ElementTree as ET
import zipfile

HERE = Path(__file__).resolve().parent
SOURCE = "36a9b81f73b4bea1424839fb8de804ae20823bf9"
WORKFLOW_REPO = "kenzimayaka-glitch/NAXA-Android-Recette"
WORKFLOW_BRANCH = "qa/android/kiosko/" + SOURCE
BOOKS = {"assets/dsf/DSF_Normal_VEROUILLE-09-03-2021.xlsx":"ec16a02adb456137ebee4ea94c8e581afb2a9207","assets/dsf/DSF_SMT_VEROUILLE-09-03-2021.xlsx":"f2dd14e20d773228675eee07a9ea51f87c60e7ca"}
FLAGS = {"kioskoDemo": False, "kioskoGoogleDrive": True, "kioskoFirebasePush": True}


def need(test, kind):
    if not test:
        raise SystemExit("K20_HOLD " + kind)


def blob(data):
    return hashlib.sha1(b"blob " + str(len(data)).encode() + b"\0" + data).hexdigest()


def sha(path):
    need(path.is_file() and not path.is_symlink(), "file")
    with path.open("rb") as f:
        return hashlib.file_digest(f, "sha256").hexdigest()


def read(path):
    need(path.is_file() and not path.is_symlink(), "document")
    def unique(pairs):
        need(len(pairs) == len(dict(pairs)), "duplicate_field")
        return dict(pairs)
    return json.loads(path.read_bytes(), object_pairs_hook=unique)


def write(path, value):
    with path.open("x", encoding="utf8") as out:
        json.dump(value, out, indent=2, sort_keys=True)
        out.write("\n")


def kit():
    inventory = read(HERE / "integrite.json")
    need(set(inventory) == {"lock.json","prepare.py","dossier20.py","controler_lecture.py",
                           "selection20.json","index20.json","profil20.json","rows.pending.json",
                           "history.kiosko18.json","preuves18.json"}, "inventory")
    for name, expected in inventory.items():
        need(Path(name).name == name and sha(HERE / name) == expected, "kit_input")
    lock = read(HERE / "lock.json")
    profile = read(HERE / "profil20.json")
    evidence = read(HERE / "index20.json")
    old, = read(HERE / "history.kiosko18.json")
    pending, = read(HERE / "rows.pending.json")
    selection = read(HERE / "selection20.json")
    need(all(o["source"] == SOURCE for o in (profile, lock, pending, selection, evidence)), "revision")
    need(profile["tree"] == lock["tree"] and lock["active"] is False and
         evidence["private_only"] is True, "inactive")
    need(profile["expectedCertificateSha256"] == pending["cert"] == old["cert"] == lock["certificate_sha256"],
         "signer")
    need(all(o["package"] == "cm.naxa.kiosko" for o in (profile, pending, old, lock)), "identity")
    need(old["state"] == "signed_install_verified" and old["code"] == pending["previous_code"] == 18
         and old["signed"] == pending["previous"] == profile["previousApkSha256"], "prior")
    need(profile["properties"] == FLAGS and profile["code"] == pending["code"] == lock["versionCode"] == 20
         and profile["version"] == pending["version"] == lock["versionName"] == "0.1.19"
         and sha(HERE / "profil20.json") == pending["profile"]
         and profile["release_manifest_sha256"] == pending["manifest"] ==
         evidence["files"]["MANIFESTE_20B.json"]["sha256"], "profile")
    need(pending["unsigned"] is None and pending["build"]["run"] is None
         and pending["build"]["branch"] == WORKFLOW_BRANCH
         and set(pending["gates"]) == set("MUIP")
         and all(g == {"result":"pending","proof":None,"source":SOURCE} for g in pending["gates"].values()),
         "pending_only")
    need(len(methods(selection,"jvm")) == len(set(methods(selection,"jvm"))) == 31
         and len(methods(selection,"android")) == len(set(methods(selection,"android"))) == 10
         and selection["deviceApis"] == [26,35], "test_list")
    return selection, profile, old, pending


def methods(selection, kind):
    return sorted(group + "." + case for group, item in selection[kind].items() for case in item["methods"])


def private_job():
    need(os.getenv("GITHUB_ACTIONS") == "true" and os.getenv("GITHUB_REPOSITORY") == WORKFLOW_REPO
         and os.getenv("GITHUB_REF") == "refs/heads/" + WORKFLOW_BRANCH
         and os.getenv("GITHUB_EVENT_NAME") == "push" and os.getenv("GITHUB_RUN_ATTEMPT") == "1",
         "jobly_private_recipe")
    event = read(Path(os.environ["GITHUB_EVENT_PATH"]))
    repo = event["repository"]
    commit = os.environ["GITHUB_SHA"]
    run = os.environ["GITHUB_RUN_ID"]
    need(repo["id"] == 1514636164 and repo["private"] is True and repo["full_name"] == WORKFLOW_REPO
         and event["after"] == commit and re.fullmatch("[0-9a-f]{40}", commit)
         and re.fullmatch("[1-9][0-9]*", run)
         and os.environ["GITHUB_WORKFLOW_REF"] == WORKFLOW_REPO + "/.github/workflows/qa-kiosko.yml@refs/heads/" + WORKFLOW_BRANCH, "job_identity")
    return {"repository": WORKFLOW_REPO, "source": SOURCE, "run": int(run), "sha": commit,
            "event": "push", "branch": WORKFLOW_BRANCH, "path": ".github/workflows/qa-kiosko.yml"}


def tools_env():
    keys = ("PATH", "HOME", "LANG", "JAVA_HOME", "ANDROID_SDK_ROOT", "ANDROID_HOME",
            "GRADLE_USER_HOME", "TMPDIR", "TZ")
    return {k:os.environ[k] for k in keys if k in os.environ}


def call(argv, env, label, cwd, seconds=120, want=False):
    r = subprocess.run(argv, cwd=cwd, env=env, timeout=seconds, stdin=subprocess.DEVNULL,
                       stdout=subprocess.PIPE if want else subprocess.DEVNULL, stderr=subprocess.DEVNULL)
    need(r.returncode == 0, label)
    if want:
        return r.stdout.decode("utf8")


def apk_profile(apk, version, code):
    info = call(["aapt","dump","badging",apk], tools_env(), "aapt", HERE, want=True)
    need(("package: name='cm.naxa.kiosko' versionCode='%d' versionName='%s'" % (code, version)) in info
         and "application-debuggable" not in info and "application-testOnly" not in info
         and "sdkVersion:'26'" in info and "targetSdkVersion:'35'" in info, "apk_profile")


def prior_file(apk, old):
    apk = apk.absolute()
    need(sha(apk) == old["signed"] and apk.stat().st_size == 15212264, "wrong_prior")
    apk_profile(apk, old["version"], old["code"])
    signatures = call(["apksigner","verify","--verbose","--print-certs","--min-sdk-version","26",apk],
                      tools_env(), "signature18", HERE, want=True)
    certs = re.findall(r"(?m)^Signer #\d+ certificate SHA-256 digest:\s*([0-9a-fA-F]{64})\s*$",signatures)
    need([s.lower() for s in certs] == [old["cert"]] and
         re.search(r"(?m)^Verified using v2 scheme .*: true\s*$", signatures)
         and sha(apk) == old["signed"], "signer18")


def report_tests(folder, selected):
    records = []
    for file in sorted(folder.glob("TEST-*.xml")):
        root = ET.parse(file).getroot()
        for case in root.iter("testcase"):
            name = case.attrib["classname"] + "." + case.attrib["name"]
            need(not any(case.find(status) is not None for status in ("failure","error","skipped")), "test_result")
            records.append(name)
    need(Counter(records) == Counter(selected), "test_selection")
    return sorted(records)


def inspect_unsigned(apk):
    before = sha(apk)
    apk_profile(apk, "0.1.19", 20)
    with zipfile.ZipFile(apk) as z:
        entries = z.namelist()
        need(len(entries) == len(set(entries)) and z.testzip() is None, "zip_integrity")
        need(not any(re.match(r"(?i)META-INF/[^/]+\.(RSA|DSA|EC|SF)$", n) for n in entries),
             "unexpected_v1")
        need(not any(n.lower().endswith((".jks",".keystore",".p12",".pem",".ks",".key")) or
                     n.endswith("/google-services.json") for n in entries), "unwanted_file")
        for name, oid in BOOKS.items():
            need(blob(z.read(name)) == oid, "workbook")
        for item in ("drive-license-inventory.txt","fcm-license-inventory.txt","attributions.txt","components.txt"):
            need(z.getinfo("assets/"+item).file_size > 0, "attributions")
        components = z.read("assets/components.txt")
        need(b"firebase-messaging" in components and b"play-services-auth" in components, "providers")
        with apk.open("rb") as f:
            f.seek(max(0,z.start_dir-16))
            need(f.read(16) != b"APK Sig Block 42", "unexpected_signing_block")
    need(sha(apk) == before, "apk_changed")
    return before


def assemble(opts, selection, profile, pending):
    ref = private_job()
    repo = opts.repo.resolve(strict=True)
    checks = [sys.executable, "-I", "-B", HERE / "controler_lecture.py", "--repo", repo]
    if opts.indexes is not None:
        checks.extend(["--indexes", opts.indexes.absolute()])
    facts = tools_env()
    facts.update({key:os.environ[key] for key in ("GITHUB_EVENT_PATH","GITHUB_ACTIONS",
                 "GITHUB_REPOSITORY","GITHUB_EVENT_NAME","GITHUB_REF")})
    call(checks, facts, "source_index", HERE, 240)
    # A writable or mixed checkout is not an approved source mount.
    for subtree in ("apps/android/kiosko","packages/core-android"):
        need(not os.access(repo/subtree, os.W_OK), "read_only_source")
    env = tools_env()
    client = os.getenv("KIOSKO_PUBLISHABLE_KEY") or os.getenv("VITE_KIOSKO_PUBLISHABLE_KEY")
    messaging = os.getenv("KIOSKO_FIREBASE_API_KEY")
    need(client and messaging, "approved_client_configuration")
    base = Path(os.environ["RUNNER_TEMP"]).resolve(strict=True)
    out = base / ("kiosko20-" + str(ref["run"]))
    need(not out.exists() and not out.is_symlink() and not out.is_relative_to(repo), "fresh_private_output")
    out.mkdir(mode=0o700)
    version = call(["gradle","--offline","--version"], env,"gradle_missing",out,want=True)
    need("Gradle "+profile["gradle"]+"\n" in version, "gradle_version")
    # The approved toolchain must use JDK 17. Print no settings or user properties.
    jdk = Path(env["JAVA_HOME"]) / "release"
    need(any(line.startswith('JAVA_VERSION="17.') or line == 'JAVA_VERSION="17"'
             for line in jdk.read_text().splitlines()), "jdk_version")
    # No signing environment or service credentials passed to Gradle.
    env.update(KIOSKO_PUBLISHABLE_KEY=client, KIOSKO_FIREBASE_API_KEY=messaging,
               K20_OUTPUT=str(out))
    init = out / "relocate.gradle"
    init.write_text("gradle.beforeProject { p -> p.layout.buildDirectory.set(new File(System.getenv('K20_OUTPUT'), 'build/' + p.name)) }\n",
                    encoding="utf8")
    tasks = ["gradle","--offline","--no-daemon","--no-scan","--no-build-cache","--no-configuration-cache",
             "--init-script",init,"--project-cache-dir",out/"project-cache","--max-workers=2",
             "-Pkotlin.project.persistent.dir="+str(out/"kotlin"),"-PkioskoDemo=false",
             "-PkioskoGoogleDrive=true","-PkioskoFirebasePush=true","-PkioskoPlayIntegrity=false",
             "-p",repo / profile["root"],":kiosko:testReleaseUnitTest"]
    selected = methods(selection, "jvm")
    for test in selected:
        tasks.extend(["--tests",test])
    tasks.append(profile["releaseTask"])
    call(tasks, env, "gradle_or_unit_checks", out, 3600)
    module = out / "build" / "kiosko"
    passed = report_tests(module/"test-results"/"testReleaseUnitTest",selected)
    apk, = (module/"outputs"/"apk"/"release").glob("*.apk")
    unsigned = inspect_unsigned(apk)
    write(out / "receipt.build.json", dict(ref, code=20, unsigned=unsigned, size=apk.stat().st_size,
          manifest=pending["manifest"], profile=pending["profile"], tests=passed,
          instrumentation="pending", admission=False, signed=False))
    print("K20_BUILD",SOURCE,"jvm="+str(len(passed)),"sha256="+unsigned,"admission=false signed=false")


def main():
    os.umask(0o077)
    parser = argparse.ArgumentParser()
    sub = parser.add_subparsers(dest="action", required=True)
    sub.add_parser("etat")
    sub.add_parser("filtre-android")
    p = sub.add_parser("reference")
    p.add_argument("--apk", type=Path, required=True)
    p = sub.add_parser("compiler")
    p.add_argument("--repo", type=Path, required=True)
    p.add_argument("--indexes", type=Path)
    opts = parser.parse_args()
    selection, profile, old, pending = kit()
    if opts.action == "etat":
        print("K20_KIT", SOURCE, "jvm_selected="+str(len(methods(selection,"jvm"))),
              "android_selected="+str(len(methods(selection,"android"))), "admission=false signed=false")
    elif opts.action == "filtre-android":
        print(",".join(name.rsplit(".",1)[0] + "#" + name.rsplit(".",1)[1]
                       for name in methods(selection,"android")))
    elif opts.action == "reference":
        private_job()
        prior_file(opts.apk,old)
        print("K18_BASELINE_MATCH")
    else:
        assemble(opts,selection,profile,pending)


if __name__ == "__main__":
    try:
        main()
    except (OSError, KeyError, ValueError, TypeError, subprocess.SubprocessError, ET.ParseError, zipfile.BadZipFile):
        sys.exit("K20_HOLD local_dependency_or_format")
