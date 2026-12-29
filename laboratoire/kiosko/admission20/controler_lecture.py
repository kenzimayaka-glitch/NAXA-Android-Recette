#!/usr/bin/env python3
"""Offline read check. Run only in the approved private Jobly build environment.
No checkout, lazy fetching, credential access, signing, export or file writes.
"""
import argparse
import hashlib
import json
import os
from pathlib import Path, PurePosixPath
import stat
import subprocess
import sys

SOURCE = "36a9b81f73b4bea1424839fb8de804ae20823bf9"
TREE = "10b85a1667fd0babba3221e693c002937eb34b5c"
MANIFEST = "23e75c0381a098f4fe2cbc5c74d4fd7f9cadd417"
EVIDENCE = "0b2e2122862aaf7af465295a71d32c42d2eb99f0"
REPO = "kenzimayaka-glitch/NAXA-Android-Recette"


def require(condition, reason):
    if not condition:
        raise SystemExit("KIOSKO_READ_FAIL " + reason)


def digest(data):
    return hashlib.sha1(b"blob " + str(len(data)).encode("ascii") + b"\0" + data).hexdigest()


DOCS = "1e25d079ebb4c24f18b209344ba3cd2fbbbee9b5"
INDEX_PATH = "docs/apps/kiosko/admission20/"


def local_env():
    env = {k: os.environ[k] for k in ("PATH","SystemRoot","SYSTEMROOT") if k in os.environ}
    env.update(GIT_TERMINAL_PROMPT="0", GIT_NO_LAZY_FETCH="1", GIT_NO_REPLACE_OBJECTS="1",
               GIT_CONFIG_NOSYSTEM="1", GIT_CONFIG_GLOBAL=os.devnull, GIT_ALLOW_PROTOCOL="")
    return env


def document(repo, folder, name, oid):
    if folder is None:
        # Two existing index objects only. No checkout, no write, no fallback to a remote.
        obj = DOCS + ":" + INDEX_PATH + name
        content = subprocess.run(["git","-C",str(repo),"cat-file","blob",obj],
                                 env=local_env(), stdin=subprocess.DEVNULL,
                                 stdout=subprocess.PIPE, stderr=subprocess.DEVNULL,
                                 timeout=20, check=True).stdout
    else:
        path = folder / name
        require(not path.is_symlink() and path.is_file(), "index_missing")
        content = path.read_bytes()
    require(digest(content) == oid, "index_changed")
    doc = json.loads(content)
    require(doc["source"] == SOURCE and doc["tree"] == TREE and doc["versionCode"] == 20,
            "index_revision")
    return doc


def main():
    args = argparse.ArgumentParser()
    args.add_argument("--repo", required=True, type=Path)
    args.add_argument("--indexes", type=Path)
    opts = args.parse_args()
    require(os.getenv("GITHUB_ACTIONS") == "true" and os.getenv("GITHUB_REPOSITORY") == REPO,
            "wrong_context")
    event = json.loads(Path(os.environ["GITHUB_EVENT_PATH"]).read_bytes())
    info = event["repository"]
    require(info["private"] is True and info["full_name"] == REPO and
            info["id"] == 1514636164, "wrong_repository")
    require(os.getenv("GITHUB_EVENT_NAME") in ("push", "workflow_dispatch") and
            os.getenv("GITHUB_REF", "").startswith("refs/heads/") and
            os.getenv("GITHUB_REF") != "refs/heads/main", "wrong_ref")
    repo = opts.repo.resolve(strict=True)
    folder = opts.indexes.resolve(strict=True) if opts.indexes is not None else None
    manifest = document(repo, folder, "MANIFESTE_20B.json", MANIFEST)
    evidence = document(repo, folder, "PREUVES_20B.json", EVIDENCE)
    require(manifest["product"] == "cm.naxa.kiosko" and manifest["versionName"] == "0.1.19"
            and manifest["properties"] == {"kioskoDemo": False, "kioskoGoogleDrive": True,
                                            "kioskoFirebasePush": True}, "profile")
    # Ask only for IDs of existing local objects.
    env = local_env()
    result = subprocess.run(["git","-C",str(repo),"rev-parse","HEAD","HEAD^{tree}"],
                            env=env, stdin=subprocess.DEVNULL, stdout=subprocess.PIPE,
                            stderr=subprocess.DEVNULL, timeout=20, check=False)
    require(result.returncode == 0 and result.stdout.decode("ascii").splitlines() == [SOURCE,TREE],
            "wrong_local_revision")
    require(evidence["versionName"] == manifest["versionName"] and
            manifest["module"] == ":kiosko:assembleRelease" and
            manifest["kind"] == "inventory-only" and manifest["assembled"] is False and
            manifest["signed"] is False, "wrong_indexes")
    inputs = manifest["blobs"]
    tests = evidence["tests"]
    require(len(inputs) == 201 and len(tests) == 8 and not set(inputs).intersection(tests), "scope")
    failures = 0
    for key, oid in list(inputs.items()) + list(tests.items()):
        p = PurePosixPath(key)
        require(not p.is_absolute() and ".." not in p.parts and "\\" not in key
                and key.startswith(("apps/android/kiosko/", "packages/core-android/")), "path")
        entry = repo.joinpath(*p.parts)
        try:
            # Disallow traversing a link even if the target is inside this checkout.
            node = repo
            for part in p.parts:
                node = node / part
                require(not node.is_symlink(), "symlink")
            require(entry.resolve(strict=True) == entry and stat.S_ISREG(entry.stat().st_mode),
                    "not_regular")
            if digest(entry.read_bytes()) != oid:
                failures += 1
        except OSError:
            failures += 1
    require(failures == 0, "missing_or_changed=" + str(failures))
    print("KIOSKO_READ_OK", SOURCE, "distribution=201 test_delta=8 build=false signed=false")


if __name__ == "__main__":
    try:
        main()
    except (OSError, ValueError, KeyError, TypeError, subprocess.SubprocessError):
        sys.exit("KIOSKO_READ_FAIL local_dependency")
