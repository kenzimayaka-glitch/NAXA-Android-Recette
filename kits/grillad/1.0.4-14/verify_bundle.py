"""Offline identity checks only. Use protected release values from the pilot.
Never trust the bundle itself to supply its expected signer or expected APK hash.
No device, networking, extraction, signing, publication or deployment.
"""
from __future__ import annotations

import argparse
import hashlib
import json
import os
from pathlib import Path
import re
import subprocess
import sys


def require(condition, label):
    if not condition:
        raise ValueError(label)


def sha256(path):
    h = hashlib.sha256()
    with path.open('rb') as handle:
        for chunk in iter(lambda: handle.read(1024 * 1024), b''):
            h.update(chunk)
    return h.hexdigest()


def digest(text):
    require(re.fullmatch(r'(?:[0-9a-fA-F]{64}|(?:[0-9a-fA-F]{2}:){31}[0-9a-fA-F]{2})', text)
            is not None, 'digest')
    return text.replace(':', '').lower()


def metadata(proof, sums, source, version, code, fingerprint, binary):
    require(re.fullmatch('[0-9a-f]{40}', source), 'source')
    require(re.fullmatch(r'[0-9]+\.[0-9]+\.[0-9]+', version) and code > 1, 'version')
    # The official workflow emits uppercase hexadecimal. Accept legacy lowercase
    # as well, without relaxing the labels, length or independent fingerprint.
    lines = proof.splitlines()
    require(len(lines) == 3 and lines[:2] == [
        'Source: ' + source, f'Version: {version} ({code})'
    ], 'release proof')
    cert = re.fullmatch(r'Certificate SHA256: ([0-9A-Fa-f]{64})', lines[2])
    require(cert is not None and cert.group(1).lower() == digest(fingerprint), 'release proof')
    require(sums.splitlines() == [digest(binary) + '  GRILLAD-commercial.apk'], 'checksum manifest')


def identity(certs, badging, tree, version, code, fingerprint):
    signers = re.findall(r'^Signer #\d+ certificate SHA-256 digest: (\S+)\s*$', certs, re.M)
    require(len(signers) == 1 and digest(signers[0]) == digest(fingerprint), 'signer')
    package = f"package: name='cm.naxa.grillad' versionCode='{code}' versionName='{version}'"
    require(re.search('^' + re.escape(package) + r'(\s|$)', badging, re.M), 'identity')
    require(re.search(r"^launchable-activity: name='cm\.naxa\.grillad\.MainActivity'", badging, re.M), 'activity')
    require("sdkVersion:'26'" in badging.splitlines() and "targetSdkVersion:'35'" in badging.splitlines(), 'sdk')
    require('application-debuggable' not in badging and 'application-testOnly' not in badging, 'variant')
    require('E: application ' in tree and 'E: manifest ' in tree, 'manifest')
    require(not re.search(r'\bA: split(?:\(|=)', tree), 'split')
    for field in ('debuggable', 'testOnly'):
        for line in tree.splitlines():
            if f'android:{field}' in line:
                require(re.search(r'=\(type 0x12\)0x0+\s*$', line), 'application flags')
    abis = sorted(set(re.findall(r"'([A-Za-z0-9_-]+)'", '\n'.join(
        s for s in badging.splitlines() if s.startswith('native-code:')))))
    require(set(abis).intersection({'arm64-v8a', 'armeabi-v7a'}), 'ARM')
    return abis


def verify(folder, tools, source, version, code, certificate, expected):
    apk = folder / 'GRILLAD-commercial.apk'
    proof = folder / 'RELEASE-PROOF.txt'
    sums = folder / 'SHA256SUMS.txt'
    for path in (apk, proof, sums):
        require(path.is_file() and not path.is_symlink() and path.stat().st_size > 0, 'incomplete delivery')
    require(max(proof.stat().st_size, sums.stat().st_size) <= 4096, 'metadata length')
    metadata(proof.read_text('utf-8'), sums.read_text('utf-8'), source, version, code, certificate, expected)
    require(sha256(apk) == digest(expected), 'APK bytes')

    def android(name, *arguments):
        if os.name == 'nt':
            name += '.bat' if name == 'apksigner' else '.exe'
            require(not re.search(r'[&|<>^%!"\r\n]', str(apk.resolve()) + str(tools.resolve())), 'path')
        executable = tools.resolve(strict=True) / name
        require(executable.is_file(), 'Android build tools')
        return subprocess.run([str(executable), *arguments], check=True, text=True,
                              stdout=subprocess.PIPE, stderr=subprocess.PIPE, timeout=120).stdout

    certs = android('apksigner', 'verify', '--print-certs', str(apk.resolve()))
    badging = android('aapt', 'dump', 'badging', str(apk.resolve()))
    tree = android('aapt', 'dump', 'xmltree', str(apk.resolve()), 'AndroidManifest.xml')
    abis = identity(certs, badging, tree, version, code, certificate)
    require(sha256(apk) == digest(expected), 'APK changed')
    return dict(state='offline_identity_checked', device_access=False, installation_authorized=False,
                source=source, version=version, code=code, package='cm.naxa.grillad',
                sha256=digest(expected), bytes=apk.stat().st_size, certificate=digest(certificate),
                sdk_min=26, sdk_target=35, abis=abis, verifier_sha256=sha256(Path(__file__)))


if __name__ == '__main__':
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('folder', type=Path)
    parser.add_argument('--tools', type=Path, required=True)
    for field in ('source', 'version', 'certificate', 'expected'):
        parser.add_argument('--' + field, required=True)
    parser.add_argument('--code', type=int, required=True)
    try:
        print(json.dumps(verify(**vars(parser.parse_args())), sort_keys=True))
    except (ValueError, OSError, subprocess.SubprocessError):
        sys.exit('REJECTED: incomplete or inconsistent commercial delivery')
