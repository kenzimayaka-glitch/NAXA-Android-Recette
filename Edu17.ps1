# Windows PowerShell 5.1. Private central workflow only. No workflow in this payload.
[CmdletBinding()]
param([ValidateSet('Check','InstallAndObserve')][string]$Mode='Check')
Set-StrictMode -Version Latest
$ErrorActionPreference = 'Stop'
$ProgressPreference = 'SilentlyContinue'
$pkg = 'cm.naxa.campus237'
$component = 'cm.naxa.campus237/.MainActivity'
$hash17 = '98d20698bdb9e9c9911e05d95c54ef13336ae1ac51df527c02e031fe6e5e9a68'
$hash16 = '0a0605ae66e0bb9a3dfaffa002ebd6990a200d31818692f546eab335d359df99'
# Both allowlisted byte strings were verified with apksigner on Jobly, job 161590307712.
$cert = 'd3b48bd40262a915c23bd0a2e98df481a1b048000bdb16fae4a733602221dded'
function Require-Edu([bool]$valid,[string]$reason) {
    if (!$valid) { throw ('EDU17_STOP_' + $reason) }
}
function Get-EduHash([string]$file) {
    return (Get-FileHash -LiteralPath $file -Algorithm SHA256).Hash.ToLowerInvariant()
}
if ($Mode -eq 'InstallAndObserve') {
    Require-Edu ($env:GITHUB_REPOSITORY -ceq 'kenzimayaka-glitch/NAXA-Android-Recette') 'REPOSITORY'
    Require-Edu ($env:GITHUB_EVENT_NAME -ceq 'workflow_dispatch' -and $env:GITHUB_REF -ceq 'refs/heads/main') 'CENTRAL_DISPATCH'
    Require-Edu ($env:RUNNER_OS -ceq 'Windows' -and $env:RUNNER_ARCH -ceq 'X64' -and $env:RUNNER_ENVIRONMENT -ceq 'self-hosted') 'RUNNER'
    Require-Edu ($env:GITHUB_RUN_ID -match '^[1-9][0-9]+$' -and $env:GITHUB_RUN_ATTEMPT -ceq '1') 'FRESH_RUN'
    # An interlock, not authorization. Only the pilot grants the slot and takes the global lock.
    Require-Edu ($env:EDU_PILOT_SLOT -ceq ('edu17:' + $env:GITHUB_RUN_ID)) 'PILOT_SLOT'
    Require-Edu (![string]::IsNullOrEmpty($env:RUNNER_TEMP)) 'TEMP'
    foreach ($key in @('ADB_SERVER_SOCKET','ANDROID_ADB_SERVER_ADDRESS','ANDROID_ADB_SERVER_PORT','ANDROID_SERIAL','ADB_VENDOR_KEYS')) {
        Require-Edu ([string]::IsNullOrEmpty([Environment]::GetEnvironmentVariable($key))) 'ADB_OVERRIDE'
    }
}
$tmpRoot = if ($Mode -eq 'Check') { [IO.Path]::GetTempPath() } else { $env:RUNNER_TEMP }
$work = Join-Path $tmpRoot ('edu17-' + [Guid]::NewGuid().ToString('N'))
$null = New-Item -Path $work -ItemType Directory -ErrorAction Stop
$apk = Join-Path $work 'edu17.apk'
$readback = Join-Path $work 'readback.apk'
try {
    $payload = Join-Path $PSScriptRoot 'payload'
    $stream = [IO.File]::Open($apk,[IO.FileMode]::CreateNew,[IO.FileAccess]::Write,[IO.FileShare]::None)
    try {
        for ($i=0; $i -lt 72; $i++) {
            $piece = Join-Path $payload ('part{0:D2}.bin' -f $i)
            $info = Get-Item -LiteralPath $piece
            $expected = if ($i -lt 71) {720000} else {567910}
            Require-Edu ($info.Length -eq $expected -and !($info.Attributes -band [IO.FileAttributes]::ReparsePoint)) 'PART'
            $chunk = [IO.File]::ReadAllBytes($piece)
            $stream.Write($chunk,0,$chunk.Length)
        }
    } finally { $stream.Dispose() }
    Require-Edu (((Get-Item -LiteralPath $apk).Length -eq 51687910) -and (Get-EduHash $apk) -ceq $hash17) 'INTEGRITY'
    Write-Output "EDU17_PAYLOAD package=$pkg code=17 name=0.6.7 min=26 bytes=51687910 sha256=$hash17 pinned_cert=$cert"
    if ($Mode -eq 'Check') { Write-Output 'EDU17_OFFLINE_ONLY'; return }

    $adbExe = Join-Path $env:USERPROFILE 'NAXA-ADB\platform-tools\adb.exe'
    Require-Edu (Test-Path -LiteralPath $adbExe -PathType Leaf) 'NO_EXISTING_ADB'
    function Get-EduDevice {
        $devices = @(& $adbExe devices 2>$null)
        Require-Edu ($LASTEXITCODE -eq 0) 'ADB_LIST'
        $rows = @($devices | Where-Object { $_.Trim() -ne '' -and $_ -notmatch '^List of devices attached' })
        Require-Edu ($rows.Count -eq 1) 'NOT_SINGLE'
        $usb = [regex]::Match([string]$rows[0],'^([A-Za-z0-9]{4,64})\s+device\s*$')
        Require-Edu ($usb.Success) 'USB_STATE'
        return $usb.Groups[1].Value
    }
    $deviceId = Get-EduDevice
    function Invoke-EduBridge([string[]]$argv) {
        $lines = @(& $adbExe -s $deviceId @argv 2>$null)
        Require-Edu ($LASTEXITCODE -eq 0) 'ADB_OPERATION'
        return (($lines -join [Environment]::NewLine).Trim())
    }
    function Assert-EduTarget {
        Require-Edu ((Get-EduDevice) -ceq $deviceId) 'DEVICE_CHANGED'
        Require-Edu ((Invoke-EduBridge @('shell','getprop','ro.product.model')) -ceq 'BND-L21') 'MODEL'
        Require-Edu ((Invoke-EduBridge @('shell','getprop','ro.build.version.sdk')) -ceq '26') 'API'
        Require-Edu ((Invoke-EduBridge @('shell','getprop','ro.product.cpu.abi')) -cin @('arm64-v8a','armeabi-v7a')) 'ABI'
        Require-Edu ((Invoke-EduBridge @('shell','am','get-current-user')) -ceq '0') 'USER'
    }
    function Get-EduInstalled {
        $raw = @(& $adbExe -s $deviceId shell pm path --user 0 $pkg 2>$null)
        $rc = $LASTEXITCODE
        $path = ($raw -join ' ').Trim()
        if ($path -eq '' -and $rc -in @(0,1)) {
            # Confirm absence independently. Never treat an unrecognized response as absence.
            $empty = Invoke-EduBridge @('shell','dumpsys','package',$pkg)
            Require-Edu ($empty -match "(?im)^\s*Unable to find package:\s*cm\.naxa\.campus237\s*$") 'UNKNOWN_INSTALL'
            return 0
        }
        $basePath = [regex]::Match($path,'^package:(/data/app/cm\.naxa\.campus237-[a-zA-Z0-9=_-]+/base\.apk)$')
        Require-Edu ($rc -eq 0 -and $basePath.Success) 'PATH_OR_SPLITS'
        $remote = $basePath.Groups[1].Value
        $null = Invoke-EduBridge @('pull',$remote,$readback)
        $digest = Get-EduHash $readback
        Remove-Item -LiteralPath $readback -Force
        $code = if ($digest -ceq $hash16) { 16 } elseif ($digest -ceq $hash17) { 17 } else { throw 'EDU17_STOP_UNKNOWN_SIGNED_BYTES' }
        $own = Invoke-EduBridge @('shell','dumpsys','package',$pkg)
        Require-Edu ($own -match 'Package \[cm\.naxa\.campus237\]' -and $own -match ('\bversionCode=' + $code + '\b')) 'INSTALLED_ID'
        if ($code -eq 17) {
            Require-Edu ($own -match '\bversionName=0\.6\.7\b' -and $own -match '\bminSdk=26\b') 'INSTALLED_VERSION'
            Require-Edu ($own -match 'android\.permission\.INTERNET:\s*granted=true') 'INTERNET_PERMISSION'
            Require-Edu ($own -notmatch 'android\.permission\.(CAMERA|RECORD_AUDIO|READ_CONTACTS|READ_SMS|SEND_SMS|READ_EXTERNAL_STORAGE|WRITE_EXTERNAL_STORAGE):\s*granted=true') 'UNEXPECTED_GRANT'
        }
        return $code
    }
    Assert-EduTarget
    $before = Get-EduInstalled
    Assert-EduTarget
    Require-Edu ((Get-EduHash $apk) -ceq $hash17) 'PRE_INSTALL_HASH'
    if ($before -eq 0) {
        $answer = Invoke-EduBridge @('install',$apk)
        Require-Edu ($answer -match '(?m)^Success\s*$') 'INITIAL'
    } elseif ($before -eq 16) {
        $answer = Invoke-EduBridge @('install','-r',$apk)
        Require-Edu ($answer -match '(?m)^Success\s*$') 'UPGRADE'
    } else {
        Require-Edu ($before -eq 17) 'UNRECOGNIZED'
    }
    Assert-EduTarget
    Require-Edu ((Get-EduInstalled) -eq 17) 'READBACK'
    Write-Output "EDU17_INSTALLED prior=$before final=17 verified_bytes=true internet_granted=true"
    function Start-EduActivity([string]$stage) {
        Assert-EduTarget
        $launch = Invoke-EduBridge @('shell','am','start','-W','--user','0','-a','android.intent.action.MAIN','-c','android.intent.category.LAUNCHER','-f','0x20000000','-n',$component)
        Require-Edu ($launch -match '(?im)^\s*Status:\s*ok\s*$' -and $launch -notmatch '(?im)^\s*(Error|Exception|SecurityException)') 'LAUNCH'
        $elapsed = 'NA'
        if ($launch -match '(?im)^\s*TotalTime:\s*(\d+)\s*$') { $elapsed = $Matches[1] }
        Write-Output "EDU17_LAUNCH stage=$stage total_ms=$elapsed"
        Start-Sleep -Seconds 4
        $proc = Invoke-EduBridge @('shell','pidof',$pkg)
        Require-Edu ($proc -match '^\d+$') 'PROCESS'
        $script:eduObservedProcess = $proc
    }
    Start-EduActivity 'first'
    $initialProcess = $script:eduObservedProcess
    Start-EduActivity 'warm'
    Require-Edu ($initialProcess -ceq $script:eduObservedProcess) 'PROCESS_RESTART'
    $frames = Invoke-EduBridge @('shell','dumpsys','gfxinfo',$pkg)
    if ($frames -match '(?im)^\s*Total frames rendered:\s*(\d+)' ) {
        $total = [int]$Matches[1]
        Require-Edu ($total -gt 0) 'NO_FRAME'
        $jank = 'NA'
        if ($frames -match '(?im)^\s*Janky frames:\s*(\d+)') { $jank = $Matches[1] }
        Write-Output "EDU17_GFX cumulative_frames=$total cumulative_janky=$jank"
    } else { Write-Output 'EDU17_GFX unavailable' }
    Write-Output 'EDU17_AUTOMATED_END warm_same_process=true physical_journeys=unassessed'
} catch {
    if ($_.Exception.Message -cmatch '^EDU17_STOP_[A-Z0-9_]+$') { throw $_.Exception.Message }
    throw 'EDU17_STOP_LOCAL_OR_ADB_FAILURE_VERIFY_STATE_BEFORE_RETRY'
} finally {
    foreach ($item in @($apk,$readback)) {
        if (Test-Path -LiteralPath $item -PathType Leaf) { Remove-Item -LiteralPath $item -Force }
    }
    Remove-Item -LiteralPath $work -ErrorAction Stop
}
