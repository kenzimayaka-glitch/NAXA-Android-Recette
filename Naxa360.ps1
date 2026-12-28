# NAXA 360 0.9.5 (14) - PowerShell 5.1 - only under the central physical slot.
[CmdletBinding()]
param([ValidateSet('Install','Observe')][string]$Phase='Install')
Set-StrictMode -Version Latest
$ErrorActionPreference = 'Stop'
$ProgressPreference = 'SilentlyContinue'
$pkg = 'cm.naxa.naxa360.nativeqa'
$activity = 'cm.naxa.naxa360.MainActivity'
$certificate = 'a7a92a2de57224c395b611e82b073d040cec58d9ff96747e576935ac9697601e'
$old = '757d081e0dfc55bd5e69fa952d03417e63a69440364b3c37bc068ca29309ede9'
$previous = 'ac182611724091ba43f3158d69959d443ea26824443f993586687c2929bdc6d8'
$expected = '67e60f38eca1aa3ed82099e97ed1a1473c3a9ce6af782ed37eb6e25bf9f7d689'
$stage = 'central_slot'
$work = $null
$result = 1

function Require([bool]$ok) { if (!$ok) { throw 'refused' } }
function Check-Slot {
    Require ($env:GITHUB_ACTIONS -ceq 'true' -and $env:RUNNER_OS -ceq 'Windows' -and $env:RUNNER_ARCH -ceq 'X64')
    Require ($env:GITHUB_REPOSITORY -ceq 'kenzimayaka-glitch/NAXA-Android-Recette')
    Require ($env:GITHUB_REF -ceq 'refs/heads/main' -and $env:GITHUB_SHA -cmatch '^[0-9a-f]{40}$')
    Require ($env:GITHUB_RUN_ID -match '^[0-9]+$' -and $env:GITHUB_RUN_ATTEMPT -ceq '1')
    Require ($env:N360_CENTRAL_SLOT -ceq ("NAXA360/{0}/{1}/{2}" -f $env:GITHUB_RUN_ID,$env:GITHUB_SHA,$Phase))
    Require ($env:N360_EXPIRES_UTC -cmatch '^[0-9]{10}$')
    $left = [long]$env:N360_EXPIRES_UTC - [DateTimeOffset]::UtcNow.ToUnixTimeSeconds()
    Require ($left -gt 45 -and $left -le 900)
}
function Hash-File([string]$file) {
    return (Get-FileHash -LiteralPath $file -Algorithm SHA256).Hash.ToLowerInvariant()
}
# The complete, apksigner-verified APK hash is mandatory in addition to this DER check.
function Check-Apk([string]$file,[int]$code) {
    if ($code -eq 14) { $size = 9374681; $hash = $expected }
    elseif ($code -eq 13) { $size = 9374681; $hash = 'bb79d4996f4b76b8e12d983f529b64e53f2452447ea7e43dc11654366d6dfe36' }
    elseif ($code -eq 12) { $size = 9063273; $hash = '5bf3f8f98e2406b30488a415e125ebeb2cb06a0c7142615a168b278526ea13a0' }
    elseif ($code -eq 11) { $size = 9046833; $hash = 'a98eb52cbd47d316f0cf76ef779453f9cc7227fc64c0e2fabf8559067d349647' }
    elseif ($code -eq 10) { $size = 9030449; $hash = $previous }
    elseif ($code -eq 9) { $size = 9014065; $hash = $old }
    else { throw 'version' }
    Require ((Get-Item -LiteralPath $file).Length -eq $size -and (Hash-File $file) -ceq $hash)
    $bytes = [IO.File]::ReadAllBytes($file)
    $eocd = $size - 22
    while ($eocd -ge $size-65557 -and ([BitConverter]::ToUInt32($bytes,$eocd) -ne 0x06054b50 -or
            $eocd+22+[BitConverter]::ToUInt16($bytes,($eocd+20)) -ne $size)) { $eocd-- }
    Require ($eocd -ge $size-65557)
    $cd = [BitConverter]::ToUInt32($bytes,($eocd+16))
    Require ([Text.Encoding]::ASCII.GetString($bytes,($cd-16),16) -ceq 'APK Sig Block 42')
    $blockSize = [BitConverter]::ToInt64($bytes,($cd-24))
    $offset = $cd - $blockSize
    Require ([BitConverter]::ToInt64($bytes,($offset-8)) -eq $blockSize)
    $found = 0
    while ($offset -lt $cd-24) {
        $len = [BitConverter]::ToInt64($bytes,$offset)
        $start = $offset + 8
        $offset = $start + $len
        Require ($len -ge 4 -and $offset -le $cd-24)
        if ([BitConverter]::ToUInt32($bytes,$start) -ne 0x7109871a) { continue }
        $signers = $start + 4
        $signer = $signers + 4
        Require ([BitConverter]::ToUInt32($bytes,$signers) -eq [BitConverter]::ToUInt32($bytes,$signer)+4)
        $digests = $signer + 8
        $certs = $digests + 4 + [BitConverter]::ToUInt32($bytes,$digests)
        $count = [BitConverter]::ToUInt32($bytes,($certs+4))
        Require ($count -gt 0 -and $certs+8+$count -le $offset)
        $sha = [Security.Cryptography.SHA256]::Create()
        try { $der = [BitConverter]::ToString($sha.ComputeHash($bytes,($certs+8),$count)).Replace('-','').ToLowerInvariant() }
        finally { $sha.Dispose() }
        Require ($der -ceq $certificate)
        $found++
    }
    Require ($found -eq 1 -and $offset -eq $cd-24)
}

# No raw device data is emitted. Only narrow commands with fixed arguments below.
function Invoke-Bridge([string[]]$Argv,[bool]$AllowMissing=$false) {
    $saved = $ErrorActionPreference
    try {
        $ErrorActionPreference = 'Continue'
        $lines = @(& $script:adb @Argv 2>$null)
        $rc = $LASTEXITCODE
    } finally { $ErrorActionPreference = $saved }
    $message = ($lines -join [Environment]::NewLine).Trim()
    if ($AllowMissing -and $rc -eq 1 -and !$message) { return '' }
    Require ($rc -eq 0)
    return $message
}
function Phone([string[]]$Words,[bool]$AllowMissing=$false) {
    return Invoke-Bridge (@('-s',$script:serial) + $Words) $AllowMissing
}
function Check-Phone {
    Check-Slot
    $d = Invoke-Bridge @('devices')
    Require ($d -cmatch '\AList of devices attached\s*\r?\n([a-zA-Z0-9_-]+)\s+device\z')
    $id = $Matches[1]
    Require ($id -notmatch '^emulator-' -and $id -ceq (Invoke-Bridge @('-d','get-serialno')))
    if ($script:serial) { Require ($script:serial -ceq $id) }
    $script:serial = $id
    Require ((Phone @('shell','getprop','ro.product.model')) -ceq 'BND-L21')
    Require ((Phone @('shell','getprop','ro.build.version.sdk')) -ceq '26')
    Require ((Phone @('shell','getprop','ro.build.version.release')) -match '^8\.0(\.0)?$')
    Require ((Phone @('shell','am','get-current-user')) -ceq '0')
}
function Inspect-Installed([string]$label) {
    $details = Phone @('shell','dumpsys','package',$pkg)
    $paths = Phone @('shell','pm','path','--user','0',$pkg) $true
    if (!$paths) {
        Require ($details -match '(?m)^\s*Unable to find package:\s*cm\.naxa\.naxa360\.nativeqa\s*$')
        return $null
    }
    Require ($details -cmatch '(?m)^\s*Package \[cm\.naxa\.naxa360\.nativeqa\] ')
    Require ($details -match '(?m)^\s*User 0:.*\binstalled=true\b')
    Require ($details -cmatch '(?m)^\s*versionCode=(9|10|11|12|13|14)\s+')
    $code = [int]$Matches[1]
    $name = if ($code -eq 14) { '0.9.5' } elseif ($code -eq 13) { '0.9.4' } elseif ($code -eq 12) { '0.9.3' } elseif ($code -eq 11) { '0.9.2' } elseif ($code -eq 10) { '0.9.1' } else { '0.9.0' }
    Require ($details -cmatch '(?m)^\s*versionName=([^\s]+)\s*$')
    Require ($Matches[1] -ceq $name)
    Require ($details -match '(?m)^\s*userId=([0-9]+)\b')
    $appUid = $Matches[1]
    Require ($paths -cmatch '\Apackage:(/data/app/cm\.naxa\.naxa360\.nativeqa-[a-zA-Z0-9_=-]+/base\.apk)\z')
    $baseApk = $Matches[1]
    $copy = Join-Path $script:work ($label + '.apk')
    $null = Phone @('pull',$baseApk,$copy)
    Check-Apk $copy $code
    return @{Code=$code; AppUid=$appUid}
}
function App-Process {
    $value = Phone @('shell','pidof',$pkg) $true
    Require (!$value -or $value -match '^[1-9][0-9]*$')
    return $value
}
function Read-Frames {
    $stats = Phone @('shell','dumpsys','gfxinfo',$pkg)
    if ($stats -notmatch '(?m)^\s*Total frames rendered:\s*(\d+)') { return $null }
    $total = [int]$Matches[1]
    if ($stats -notmatch '(?m)^\s*Janky frames:\s*(\d+)') { return $null }
    return @{Total=$total; Jank=[int]$Matches[1]}
}

try {
    Check-Slot
    Require ($PSVersionTable.PSVersion.Major -ge 5)
    Require (!$env:ADB_SERVER_SOCKET -and !$env:ANDROID_ADB_SERVER_PORT -and !$env:ANDROID_ADB_SERVER_ADDRESS)
    $adb = Join-Path $env:USERPROFILE 'NAXA-ADB\platform-tools\adb.exe'
    Require (Test-Path -LiteralPath $adb -PathType Leaf)
    $serial = ''
    Require ($Phase -cin @('Install','Observe'))
    $stage = 'private_payload'
    $dir = Join-Path $env:RUNNER_TEMP ('naxa360-' + [Guid]::NewGuid().ToString('N'))
    $work = (New-Item -ItemType Directory -Path $dir -ErrorAction Stop).FullName
    $apk = Join-Path $work 'naxa360.apk'
    $item = Get-Item -LiteralPath (Join-Path $PSScriptRoot 'payload\NAXA-360-0.9.5-14.apk')
    Require (!($item.Attributes -band [IO.FileAttributes]::ReparsePoint))
    [IO.File]::Copy($item.FullName,$apk,$false)
    Check-Apk $apk 14
    Write-Output "PAYLOAD_OK code=14 version=0.9.5 minSdk=26 bytes=9374681 sha256=$expected cert256=$certificate"
    $stage = 'device_guard'
    Check-Phone
    Write-Output 'DEVICE_OK usb=1 model=BND-L21 sdk=26'
    $stage = 'package_preflight'
    $prior = Inspect-Installed 'prior'
    if ($Phase -ceq 'Install') {
        $mode = 'exact_already_present'
        if (!$prior -or $prior.Code -in @(9,10,11,12,13)) {
            $stage = 'install_guard'
            Check-Phone
            Require (!(App-Process))
            $again = Inspect-Installed 'guard'
            if (!$prior) {
                Require (!$again)
                $mode = 'initial'
                $installArgs = @('install','--user','0',$apk)
            } else {
                Require ($again -and $again.Code -eq $prior.Code -and $prior.AppUid -ceq $again.AppUid)
                $mode = ('upgrade_{0}_to_14' -f $prior.Code)
                $installArgs = @('install','-r','--user','0',$apk)
            }
            Check-Apk $apk 14
            Check-Phone
            Require (!(App-Process))
            $stage = 'one_install_attempt'
            $receipt = Phone $installArgs
            Require ($receipt -cmatch '(?m)^Success\s*$')
        }
        $stage = 'read_back'
        Check-Phone
        $installed = Inspect-Installed 'verified'
        Require ($installed -and $installed.Code -eq 14)
        if ($prior) { Require ($prior.AppUid -ceq $installed.AppUid) }
        Write-Output "PACKAGE_OK mode=$mode sha256=$expected cert256=$certificate"
        $stage = 'launch'
        Check-Phone
        Require (!(App-Process))
        $start = Phone @('shell','am','start','-W','-a','android.intent.action.MAIN','-c','android.intent.category.LAUNCHER','-n',($pkg + '/' + $activity))
        Require ($start -match '(?m)^Status:\s*ok\s*$')
        Require ($start -cmatch '(?m)^Activity:\s*cm\.naxa\.naxa360\.nativeqa/cm\.naxa\.naxa360\.MainActivity\s*$')
        if ($start -match '(?m)^TotalTime:\s*(\d+)') { Write-Output ('ANDROID_TOTAL_MS=' + $Matches[1]) }
        $first = App-Process
        Require (!!$first)
        Start-Sleep -Seconds 12
        Require ((App-Process) -ceq $first)
        Write-Output 'LAUNCH_OK stable_process_seconds=12'
    } else {
        $stage = 'operator_window'
        Require ($prior -and $prior.Code -eq 14)
        $first = App-Process
        Require (!!$first)
        $before = Read-Frames
        Write-Output 'OBSERVATION_BEGIN seconds=30 manual_interaction_only'
        Start-Sleep -Seconds 30
        Check-Phone
        Require ((App-Process) -ceq $first)
        $after = Read-Frames
        if ($before -and $after -and $after.Total -gt $before.Total -and $after.Jank -ge $before.Jank -and
            ($after.Jank-$before.Jank) -le ($after.Total-$before.Total)) {
            Write-Output ('GFX_SAMPLE frames={0} janky={1}' -f ($after.Total-$before.Total),($after.Jank-$before.Jank))
        } else { Write-Output 'GFX_UNMEASURED' }
        Write-Output 'OBSERVATION_END operator_verdict_required'
    }
    $result = 0
} catch {
    Write-Output ('STOP stage=' + $stage + ' inspect_before_retry')
} finally {
    if ($work) {
        try {
            foreach ($file in @('naxa360.apk','prior.apk','guard.apk','verified.apk')) {
                [IO.File]::Delete((Join-Path $work $file))
            }
            [IO.Directory]::Delete($work,$false)
        } catch { Write-Output 'TEMP_CLEANUP_REQUIRED'; $result = 1 }
    }
}
exit $result
