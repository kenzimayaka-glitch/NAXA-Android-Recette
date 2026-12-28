# Offline only. The script reconstructs and verifies an APK and never installs it.
$ErrorActionPreference = "Stop"
$dir = Join-Path $PSScriptRoot 'payload'
$m = Get-Content -LiteralPath (Join-Path $dir 'manifest.json') -Raw -Encoding UTF8 | ConvertFrom-Json
if ($m.package -ne 'cm.naxa.kiosko' -or $m.versionCode -ne 16 -or $m.sha256 -ne 'eda0138b0517834f90f873877832e0e7e81cd5e280de2cec9ea6224791a8c6ac') { throw 'Invalid manifest' }
$file = Join-Path $PSScriptRoot 'Kiosko-0.1.15-16.apk'
$buffer = New-Object System.IO.MemoryStream
try {
    $n = 0
    foreach ($p in $m.parts) {
        if ($p.file -ne ('part{0:d2}.bin' -f $n)) { throw 'Part sequence mismatch' }
        $path = Join-Path $dir $p.file
        if ((Get-FileHash -LiteralPath $path -Algorithm SHA256).Hash -ne $p.sha256) { throw 'Damaged part' }
        $bytes = [System.IO.File]::ReadAllBytes($path)
        if ($bytes.Length -ne $p.size) { throw 'Incorrect part size' }
        $buffer.Write($bytes, 0, $bytes.Length)
        $n++
    }
    $hasher = [System.Security.Cryptography.SHA256]::Create()
    $actual = ([BitConverter]::ToString($hasher.ComputeHash($buffer.ToArray()))).Replace('-','')
    if ($buffer.Length -ne $m.size -or $actual -ne $m.sha256) { throw 'APK verification failed' }
    if (Test-Path -LiteralPath $file) {
        if ((Get-FileHash -LiteralPath $file -Algorithm SHA256).Hash -ne $actual) { throw 'A different file already exists' }
    } else {
        $stream = [System.IO.File]::Open($file, [System.IO.FileMode]::CreateNew)
        try { $buffer.WriteTo($stream) } finally { $stream.Dispose() }
    }
    Get-FileHash -LiteralPath $file -Algorithm SHA256
} finally { $buffer.Dispose() }
