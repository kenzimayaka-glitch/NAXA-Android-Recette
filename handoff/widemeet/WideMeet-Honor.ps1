# Windows PowerShell 5.1. Review copy. Loading it has no side effect.
# Private pilot only. The central launcher must own the android-physique lock.
function Invoke-WideMeetHonor {
    [CmdletBinding()]
    param([ValidateSet('Inspect','Install','Launch','Observe')][string]$Phase)
    if (-not $Phase) { return }
    Set-StrictMode -Version Latest
    $ErrorActionPreference = 'Stop'
    $pkg = 'cm.naxa.widemeet'
    $hash = '9c1cff64e49cdf4ec03751530839eb858076f847f5886178a514b24cf64cde7e'
    $cert = 'cbdb4125a4d212c9395358eb0254c3692a7fac415b1e261bd5198d62072bd90c'
    $file = 'WideMeet-0.1.2-3-9c1cff64e49c.apk'
    $stage = 'lock'
    $dir = $null
    $stream = $null
    function Require-WM([bool]$Condition) { if (-not $Condition) { throw 'refused' } }
    function Read-WMAdb([string[]]$Command, [switch]$AllowMissing) {
        # Windows PowerShell wraps native stderr (including progress) as errors.
        $prevPref = $ErrorActionPreference
        try {
            $ErrorActionPreference = 'Continue'
            $out = @(& $adb @Command 2>&1)
            $rc = $LASTEXITCODE
        } finally { $ErrorActionPreference = $prevPref }
        $body = ($out -join [Environment]::NewLine).Trim()
        if ($AllowMissing -and $rc -eq 1 -and $body.Length -eq 0) { return '' }
        Require-WM ($rc -eq 0)
        return $body
    }
    function Read-WMPhone([string[]]$Command) {
        return (Read-WMAdb -Command (@('-s',$serial,'shell') + $Command))
    }
    function Get-WMSerial {
        $rows = @((Read-WMAdb -Command @('devices')) -split '\r?\n' | Where-Object { $_.Trim() })
        Require-WM ($rows.Count -eq 2 -and $rows[0].Trim() -ceq 'List of devices attached')
        Require-WM ($rows[1] -cmatch '^([A-Za-z0-9_-]+)\s+device$')
        $id = $Matches[1]
        Require-WM ($id -notmatch '^emulator-')
        $sha = [Security.Cryptography.SHA256]::Create()
        try { $token = [BitConverter]::ToString($sha.ComputeHash([Text.Encoding]::ASCII.GetBytes($id))).Replace('-','') }
        finally { $sha.Dispose() }
        Require-WM ($token -eq $env:WM_PILOT_DEVICE_SHA256)
        return $id
    }
    function Assert-WMDevice {
        Require-WM ((Get-WMSerial) -ceq $serial)
        Require-WM ((Read-WMPhone @('getprop','ro.product.model')) -ceq 'BND-L21')
        Require-WM ((Read-WMPhone @('getprop','ro.build.version.sdk')) -ceq '26')
        Require-WM ((Read-WMPhone @('getprop','ro.build.version.release')) -match '^8\.0(\.0)?$')
        Require-WM ((Read-WMPhone @('getprop','ro.product.cpu.abilist')) -match '(^|,)(arm64-v8a|armeabi-v7a)(,|$)')
        Require-WM ((Read-WMPhone @('am','get-current-user')) -ceq '0')
    }
    function Read-WMState([string]$Name) {
        $path = Read-WMAdb -Command @('-s',$serial,'shell','pm','path',$pkg) -AllowMissing
        if (-not $path) {
            $found = Read-WMPhone @('pm','list','packages','-u','--user','0',$pkg)
            Require-WM (-not $found)
            return $null
        }
        Require-WM ($path -cmatch '^package:(/data/app/cm\.naxa\.widemeet-[a-zA-Z0-9_+=-]+/base\.apk)$')
        $remote = $Matches[1]
        $dump = Read-WMPhone @('dumpsys','package',$pkg)
        Require-WM ($dump -cmatch '(?m)^\s*Package \[cm\.naxa\.widemeet\] \(')
        Require-WM ($dump -cmatch '(?m)^\s*User 0:[^\r\n]*\binstalled=true\b')
        Require-WM ($dump -cmatch '(?m)^\s*userId=(\d+)\b')
        $uid = $Matches[1]
        Require-WM ($dump -cmatch '(?m)^\s*versionCode=(\d+)\b')
        $code = [long]$Matches[1]
        Require-WM ($dump -cmatch '(?m)^\s*versionName=(\S+)')
        $version = $Matches[1]
        $copy = Join-Path $dir $Name
        $null = Read-WMAdb -Command @('-s',$serial,'pull',$remote,$copy)
        $digest = (Get-FileHash -LiteralPath $copy -Algorithm SHA256).Hash
        return @{Uid=$uid; Code=$code; Version=$version; Digest=$digest; File=$copy}
    }
    function Assert-WMCurrent($State) {
        Require-WM ($null -ne $State -and $State.Code -eq 3 -and $State.Version -ceq '0.1.2' -and $State.Digest -eq $hash)
    }
    function Test-WMPrevious($State) {
        Require-WM ($State.Code -gt 0 -and $State.Code -lt 3)
        # Only an existing, trusted Android SDK may verify an older APK.
        Require-WM ($env:ANDROID_HOME -match '^[a-zA-Z]:\\')
        $root = Join-Path $env:ANDROID_HOME 'build-tools'
        $build = Get-ChildItem -LiteralPath $root -Directory | Where-Object { $_.Name -match '^\d+\.\d+\.\d+$' } |
            Sort-Object { [version]$_.Name } -Descending | Select-Object -First 1
        $tool = Join-Path $build.FullName 'apksigner.bat'
        Require-WM (Test-Path -LiteralPath $tool -PathType Leaf)
        $result = @(& $tool verify --min-sdk-version 26 --max-sdk-version 26 --print-certs $State.File 2>&1)
        Require-WM ($LASTEXITCODE -eq 0)
        $lines = @($result | Where-Object { $_ -match '^Signer.*certificate SHA-256 digest:' })
        Require-WM ($lines.Count -eq 1)
        Require-WM ($lines[0] -match ('^Signer(?: #1)? certificate SHA-256 digest:\s*' + $cert + '\s*$'))
    }
    try {
        Require-WM ($env:GITHUB_ACTIONS -ceq 'true' -and $env:GITHUB_REPOSITORY -ceq 'kenzimayaka-glitch/NAXA-Android-Recette')
        Require-WM ($env:RUNNER_OS -ceq 'Windows' -and $env:RUNNER_ARCH -ceq 'X64')
        Require-WM ($env:GITHUB_EVENT_NAME -ceq 'workflow_dispatch' -and $env:GITHUB_RUN_ATTEMPT -ceq '1')
        Require-WM ($env:GITHUB_RUN_ID -match '^[1-9]\d+$' -and $env:WM_PILOT_RUN_ID -ceq $env:GITHUB_RUN_ID)
        Require-WM ($env:WM_PILOT_APP -ceq $pkg -and $env:WM_PILOT_PHASE -ceq $Phase)
        Require-WM ($env:WM_PILOT_DEVICE_SHA256 -match '^[a-fA-F0-9]{64}$')
        Require-WM ($env:RUNNER_TEMP -match '^[A-Za-z]:\\')
        $stage = 'package'
        $adb = Join-Path $env:USERPROFILE 'NAXA-ADB\platform-tools\adb.exe'
        Require-WM (Test-Path -LiteralPath $adb -PathType Leaf)
        $apk = Join-Path $env:RUNNER_TEMP $file
        # Exact verified APK binds package, version, minSdk and signing certificate.
        $stream = [IO.File]::Open($apk,'Open','Read','Read')
        Require-WM ($stream.Length -eq 57779041)
        Require-WM ((Get-FileHash -InputStream $stream -Algorithm SHA256).Hash -eq $hash)
        $dir = Join-Path $env:RUNNER_TEMP ('wm-' + [Guid]::NewGuid().ToString('N'))
        $null = New-Item -Path $dir -ItemType Directory
        $stage = 'device'
        $serial = Get-WMSerial
        Assert-WMDevice
        Write-Output 'WM identity=verified model=BND-L21 sdk=26 target=cm.naxa.widemeet/0.1.2/3'
        $stage = 'installed-package'
        $old = Read-WMState 'before.apk'
        $action = 'initial'
        if ($null -ne $old) {
            if ($old.Digest -eq $hash) {
                Assert-WMCurrent $old
                $action = 'unchanged'
            } else {
                $stage = 'older-version-and-certificate'
                Test-WMPrevious $old
                $action = 'update'
            }
        }
        Write-Output "WM plan=$action"
        if ($Phase -eq 'Inspect') { return }
        if ($Phase -eq 'Install') {
            if ($action -ne 'unchanged') {
                $stage = 'before-install'
                Assert-WMDevice
                $check = Read-WMState 'confirm.apk'
                if ($action -eq 'initial') { Require-WM ($null -eq $check) }
                else {
                    Require-WM ($null -ne $check -and $check.Digest -eq $old.Digest -and $check.Uid -ceq $old.Uid -and $check.Code -eq $old.Code)
                }
                $argsInstall = @('-s',$serial,'install')
                if ($action -eq 'update') { $argsInstall += '-r' }
                $stage = 'install-uncertain-check-state-before-retry'
                $answer = Read-WMAdb -Command ($argsInstall + @($apk))
                Require-WM ($answer -cmatch '(?m)^Success\s*$')
                $stage = 'post-install'
                Assert-WMDevice
                $new = Read-WMState 'after.apk'
                Assert-WMCurrent $new
                if ($null -ne $old) { Require-WM ($old.Uid -ceq $new.Uid) }
            }
            Write-Output "WM installed=$action digest=verified code=3 version=0.1.2"
            return
        }
        $stage = 'current-version'
        Assert-WMCurrent $old
        Assert-WMDevice
        if ($Phase -eq 'Launch') {
            $stage = 'launch'
            $answer = Read-WMPhone @('am','start','-W','-n','cm.naxa.widemeet/.MainActivity')
            Require-WM ($answer -cmatch '(?m)^Status:\s*ok\s*$')
            $ms = 'unavailable'
            if ($answer -match '(?m)^TotalTime:\s*(\d+)\s*$') { $ms = $Matches[1] }
            Write-Output "WM am_status=ok total_ms=$ms"
            return
        }
        $stage = 'observe'
        $dump = Read-WMPhone @('dumpsys','package',$pkg)
        $user0 = [regex]::Match($dump,'(?ms)^[ \t]*User 0:.*?(?=^[ \t]*User [1-9]\d*:|\z)').Value
        foreach ($p in @('CAMERA','RECORD_AUDIO')) {
            $value = 'unknown'
            if ($user0 -match ('android\.permission\.' + $p + ': granted=(true|false)\b')) { $value = $Matches[1] }
            Write-Output "WM permission=$p granted=$value"
        }
        $gfx = Read-WMPhone @('dumpsys','gfxinfo',$pkg)
        $sections = @([regex]::Matches($gfx,'(?m)^\*\* Graphics info for pid \d+ \[cm\.naxa\.widemeet\] \*\*'))
        if ($sections.Count -eq 1 -and ([regex]::Matches($gfx,'(?m)^\*\* Graphics info for pid ')).Count -eq 1 -and $gfx -match '(?m)^Stats since:\s*(\d+)') {
            $since = $Matches[1]
            if ($gfx -match '(?m)^Total frames rendered:\s*(\d+)' ) {
                $frames = $Matches[1]
                if ($gfx -match '(?m)^Janky frames:\s*(\d+)' ) {
                    $jank = $Matches[1]
                    Write-Output "WM gfx_epoch=$since frames=$frames janky=$jank"
                    return
                }
            }
        }
        Write-Output 'WM gfx=unavailable'
    } catch {
        throw "WM STOP phase=$Phase stage=$stage"
    } finally {
        if ($null -ne $stream) { $stream.Dispose() }
        if ($dir) {
            try {
                foreach ($name in @('before.apk','confirm.apk','after.apk')) {
                    $tmp = Join-Path $dir $name
                    if (Test-Path -LiteralPath $tmp -PathType Leaf) { Remove-Item -LiteralPath $tmp -Force }
                }
                if (Test-Path -LiteralPath $dir -PathType Container) { [IO.Directory]::Delete($dir,$false) }
            } catch { throw 'WM STOP host temporary cleanup incomplete' }
        }
    }
}

# Offline comparison of two sanitised Observe lines from the same session.
function Compare-WideMeetFrames {
    param([string]$Before,[string]$After)
    $pattern = '^WM gfx_epoch=(\d+) frames=(\d+) janky=(\d+)$'
    $a = [regex]::Match($Before,$pattern)
    $b = [regex]::Match($After,$pattern)
    if (-not $a.Success -or -not $b.Success -or $a.Groups[1].Value -ne $b.Groups[1].Value) {
        return 'WM delta=unavailable'
    }
    $frames = [long]$b.Groups[2].Value - [long]$a.Groups[2].Value
    $jank = [long]$b.Groups[3].Value - [long]$a.Groups[3].Value
    if ($frames -le 0 -or $jank -lt 0 -or $jank -gt $frames) { return 'WM delta=unavailable' }
    return "WM delta_frames=$frames delta_janky=$jank"
}
