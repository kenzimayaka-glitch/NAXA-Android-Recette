# Review only. Loading this file defines a function and runs nothing.
function Test-WideMeetRelease {
    [CmdletBinding()]
    param(
        [Parameter(Mandatory)][string]$Apk,
        [Parameter(Mandatory)][string]$ApprovedBuildTools,
        [Parameter(Mandatory)][ValidatePattern('^[a-f0-9]{40}$')][string]$Source,
        [Parameter(Mandatory)][ValidatePattern('^[a-f0-9]{64}$')][string]$ExpectedHash,
        [Parameter(Mandatory)][long]$ExpectedLength,
        [Parameter(Mandatory)][int]$ExpectedCode,
        [Parameter(Mandatory)][ValidatePattern('^[0-9]+\.[0-9]+\.[0-9]+$')][string]$ExpectedName
    )
    Set-StrictMode -Version Latest
    $ErrorActionPreference = 'Stop'
    if ($Source -cne '31914faba44863117e65a1ef355cda0599f542b8' -or $ExpectedCode -ne 8 -or $ExpectedName -cne '0.1.7') {
        throw 'Unapproved source or version'
    }
    $file = Get-Item -LiteralPath $Apk
    if ($file.PSIsContainer -or $file.Extension -ne '.apk' -or $file.Length -ne $ExpectedLength -or $ExpectedLength -lt 1) {
        throw 'Unexpected package size or extension'
    }
    $signer = Join-Path $ApprovedBuildTools 'apksigner.bat'
    $reader = Join-Path $ApprovedBuildTools 'aapt.exe'
    if (!(Test-Path -LiteralPath $signer -PathType Leaf) -or !(Test-Path -LiteralPath $reader -PathType Leaf)) {
        throw 'Approved SDK required'
    }
    if ($file.FullName -match '[&|!%<>^"]') { throw 'Invalid path' }
    $lock = [IO.File]::Open($file.FullName, 'Open', 'Read', 'Read')
    try {
        if ($lock.Length -ne $ExpectedLength -or (Get-FileHash -Algorithm SHA256 -LiteralPath $file.FullName).Hash -ne $ExpectedHash) { throw 'Unexpected digest' }
        $signature = @(& $signer verify --verbose --print-certs --min-sdk-version 26 $file.FullName 2>$null)
        if ($LASTEXITCODE -ne 0) { throw 'Signature rejected' }
        $digests = @($signature | Where-Object { $_ -match '^Signer #\d+ certificate SHA-256 digest:' })
        if ($digests.Count -ne 1 -or $digests[0] -ne 'Signer #1 certificate SHA-256 digest: cbdb4125a4d212c9395358eb0254c3692a7fac415b1e261bd5198d62072bd90c') {
            throw 'Historical certificate required'
        }
        if (!($signature -match '^Verified using v2 scheme .*: true$')) { throw 'Missing v2 signature' }
        if (!($signature -match '^Verified using v3 scheme .*: true$')) { throw 'Missing v3 signature' }
        $aligner = Join-Path $ApprovedBuildTools 'zipalign.exe'
        if (!(Test-Path -LiteralPath $aligner -PathType Leaf)) { throw 'Approved SDK required' }
        & $aligner -c 4 $file.FullName 2>$null | Out-Null
        if ($LASTEXITCODE -ne 0) { throw 'Invalid zip alignment' }
        $meta = @(& $reader dump badging $file.FullName 2>$null)
        if ($LASTEXITCODE -ne 0 -or ($meta -match '^application-(debuggable|testOnly)')) { throw 'Invalid or debuggable release' }
        $package = "package: name='cm.naxa.widemeet' versionCode='$ExpectedCode' versionName='$ExpectedName'"
        if (!($meta -match ('^' + [regex]::Escape($package) + '( |$)'))) { throw 'Package mismatch' }
        if (!($meta -match "^sdkVersion:'26'$") -or !($meta -match "^targetSdkVersion:'35'$")) { throw 'SDK mismatch' }
        if (!($meta -match "^launchable-activity: name='cm\.naxa\.widemeet\.MainActivity'")) { throw 'Activity mismatch' }
        foreach ($abi in @('arm64-v8a','armeabi-v7a')) {
            if (!($meta -match "^native-code:.*'$abi'")) { throw 'ABI missing' }
        }
        'WIDEMEET_OFFLINE_FILE_CHECK_ONLY'
    } finally {
        $lock.Dispose()
    }
}
