# NAXA BTP 0.26. Private Windows bench only. No self-dispatch.
# The central pilot verifies this file BEFORE loading it and owns the exclusive lock.
[CmdletBinding()]
param([ValidateSet('InstallAndLaunch','Observe')][string]$Mode='InstallAndLaunch')
Set-StrictMode -Version Latest
$ErrorActionPreference='Stop'
$ProgressPreference='SilentlyContinue'
$VerbosePreference='SilentlyContinue'
$DebugPreference='SilentlyContinue'
$pkg='cm.naxa.btp'
$url='https://github.com/kenzimayaka-glitch/NAXA/releases/download/naxa-btp-0.26-26/NAXA-BTP-0.26.apk'
$wanted='05aa774770e5dbdfc5c288991bc0a3848a231b3e125b83b2817c8ade60ccf129'
$previous24='1bd90ff3b0972e43517a09f1f939edcbcdd01bd8d7632fc67ccb2a8c336304f1'
$previous25='9f2b1d2c39660a828cc77dfbe5691c1f96c30626ae05b3ee218f2aa73629c3ee'
$cert='a56c862edd5ef41f7bfc5c47fc07e254072a932959fbef29c1f6d19c7605cf7d'
$stage='LOCK'
$dir=$null
$owned=$false
$ok=$false
$serial=$null
function Require-Btp([bool]$Condition) {
    if (!$Condition) { throw 'refused' }
}
function Test-BtpApk([string]$File,[string]$Expected,[long]$Size) {
    Require-Btp ((Get-Item -LiteralPath $File).Length -eq $Size)
    Require-Btp ((Get-FileHash -LiteralPath $File -Algorithm SHA256).Hash -eq $Expected)
    # Only allow complete files already verified with Android apksigner by Jobly.
    # Also verify the embedded CMS signature and the exact signer DER independently.
    $zip=[IO.Compression.ZipFile]::OpenRead($File)
    try {
        $blocks=@($zip.Entries | Where-Object { $_.FullName -match '^META-INF/[^/]+\.(RSA|DSA|EC)$' })
        Require-Btp ($blocks.Count -eq 1)
        $sf=$zip.GetEntry([IO.Path]::ChangeExtension($blocks[0].FullName,'SF'))
        Require-Btp ($null -ne $sf)
        $signature=New-Object IO.MemoryStream
        $content=New-Object IO.MemoryStream
        try {
            $s=$blocks[0].Open()
            try { $s.CopyTo($signature) } finally { $s.Dispose() }
            $s=$sf.Open()
            try { $s.CopyTo($content) } finally { $s.Dispose() }
            $info=[Security.Cryptography.Pkcs.ContentInfo]::new($content.ToArray())
            $cms=[Security.Cryptography.Pkcs.SignedCms]::new($info,$true)
            $cms.Decode($signature.ToArray())
            Require-Btp ($cms.SignerInfos.Count -eq 1)
            $cms.CheckSignature($true)
            $sha=[Security.Cryptography.SHA256]::Create()
            try {
                $fingerprint=[BitConverter]::ToString($sha.ComputeHash($cms.SignerInfos[0].Certificate.RawData)).Replace('-','')
                Require-Btp ($fingerprint -eq $cert)
            } finally { $sha.Dispose() }
        } finally { $signature.Dispose(); $content.Dispose() }
    } finally { $zip.Dispose() }
}
function Read-BtpDevice {
    $ErrorActionPreference='Continue'
    $lines=@(& $adb devices 2>$null)
    $ErrorActionPreference='Stop'
    Require-Btp ($LASTEXITCODE -eq 0)
    $rows=@($lines | Where-Object { $_.Trim() -ne '' -and $_ -notmatch '^List of devices attached\s*$' })
    Require-Btp ($rows.Count -eq 1)
    Require-Btp ($rows[0] -cmatch '^([a-zA-Z0-9_-]{4,80})\s+device\s*$')
    return [string]$Matches[1]
}
function Invoke-BtpAdb([string[]]$Argv) {
    $ErrorActionPreference='Continue'
    $out=@(& $adb -s $serial @Argv 2>$null)
    $ErrorActionPreference='Stop'
    Require-Btp ($LASTEXITCODE -eq 0)
    return ($out -join [Environment]::NewLine).Trim()
}
function Confirm-BtpDevice {
    Require-Btp ((Read-BtpDevice) -ceq $serial)
    Require-Btp ((Invoke-BtpAdb @('shell','getprop','ro.product.model')) -ceq 'BND-L21')
    Require-Btp ((Invoke-BtpAdb @('shell','getprop','ro.build.version.sdk')) -ceq '26')
    Require-Btp ((Invoke-BtpAdb @('shell','getprop','ro.build.version.release')) -match '^8\.0(\.0)?$')
}
function Read-BtpInstall {
    $ErrorActionPreference='Continue'
    $lines=@(& $adb -s $serial shell pm path $pkg 2>$null)
    $ErrorActionPreference='Stop'
    $status=$LASTEXITCODE
    $s=($lines -join [Environment]::NewLine).Trim()
    if ($s -eq '' -and ($status -eq 0 -or $status -eq 1)) {
        $state=Invoke-BtpAdb @('shell','dumpsys','package',$pkg)
        Require-Btp ($state -notmatch 'Package \[cm\.naxa\.btp\]|versionCode=|Permission Denial|Exception|Error:|timed out')
        return $null
    }
    Require-Btp ($status -eq 0 -and $s -cmatch '^package:(/data/app/cm\.naxa\.btp-[a-zA-Z0-9_+=-]+/base\.apk)$')
    $base=$Matches[1]
    $state=Invoke-BtpAdb @('shell','dumpsys','package',$pkg)
    Require-Btp ($state -cmatch 'Package \[cm\.naxa\.btp\]')
    Require-Btp ($state -match '(?m)^\s*userId=(\d+)\b')
    $uid=$Matches[1]
    Require-Btp ($state -match '(?m)^\s*versionCode=(24|25|26)\b')
    $code=[int]$Matches[1]
    if ($state -match '\bminSdk=(\d+)\b') { Require-Btp ([int]$Matches[1] -eq 26) }
    Require-Btp ($state -match ('(?m)^\s*versionName=0\.'+$code+'\s*$'))
    return @{Path=$base;Code=$code;Uid=$uid}
}
function Read-BtpFrames {
    $report=Invoke-BtpAdb @('shell','dumpsys','gfxinfo',$pkg)
    Require-Btp ($report -match 'Graphics info for pid \d+ \[cm\.naxa\.btp\]')
    Require-Btp ($report -match 'Total frames rendered:\s*(\d+)')
    $frames=[long]$Matches[1]
    Require-Btp ($report -match 'Janky frames:\s*(\d+)')
    return @{Frames=$frames;Jank=[long]$Matches[1]}
}
try {
    Require-Btp ($env:GITHUB_REPOSITORY -ceq 'kenzimayaka-glitch/NAXA-Android-Recette')
    Require-Btp ($env:GITHUB_REF -ceq 'refs/heads/main' -and $env:GITHUB_EVENT_NAME -ceq 'workflow_dispatch')
    Require-Btp ($env:RUNNER_OS -ceq 'Windows' -and $env:RUNNER_ARCH -ceq 'X64')
    Require-Btp ($env:GITHUB_RUN_ID -match '^\d+$' -and $env:GITHUB_RUN_ATTEMPT -ceq '1')
    Require-Btp ($env:BTP_PHYSICAL_SLOT -ceq ('cm.naxa.btp/26/'+$env:GITHUB_RUN_ID+'/'+$Mode))
    Require-Btp ($env:BTP_APPROVED_SHA256 -match '^[0-9a-fA-F]{64}$')
    Require-Btp ((Get-FileHash -LiteralPath $PSCommandPath -Algorithm SHA256).Hash -eq $env:BTP_APPROVED_SHA256)
    Require-Btp ([string]::IsNullOrEmpty($env:ADB_SERVER_SOCKET) -and [string]::IsNullOrEmpty($env:ANDROID_ADB_SERVER_PORT))
    Require-Btp ([string]::IsNullOrEmpty($env:ANDROID_ADB_SERVER_ADDRESS) -and [string]::IsNullOrEmpty($env:ADB_TRACE))
    $stage='WINDOWS'
    $adb=Join-Path $env:USERPROFILE 'NAXA-ADB\platform-tools\adb.exe'
    Require-Btp (Test-Path -LiteralPath $adb -PathType Leaf)
    Add-Type -AssemblyName System.Security
    Add-Type -AssemblyName System.IO.Compression.FileSystem
    $dir=Join-Path $env:RUNNER_TEMP ('btp26-'+[guid]::NewGuid().ToString('N'))
    $null=New-Item -ItemType Directory -Path $dir
    $owned=$true
    $apk=Join-Path $dir 'candidate.apk'
    $old=Join-Path $dir 'previous.apk'
    $installed=Join-Path $dir 'installed.apk'
    if ($Mode -eq 'InstallAndLaunch') {
        $stage='PACKAGE'
        $null=Invoke-WebRequest -UseBasicParsing -Uri $url -OutFile $apk -MaximumRedirection 5 -TimeoutSec 120
        Test-BtpApk $apk $wanted 9887136
        Write-Output 'BTP26 PACKAGE_AND_CERT_OK'
    }
    $stage='TARGET'
    $serial=Read-BtpDevice
    Confirm-BtpDevice
    Write-Output 'BTP26 SINGLE_HONOR_API26_OK'
    $stage='PRECHECK'
    $before=Read-BtpInstall
    if ($Mode -eq 'InstallAndLaunch') {
        if ($null -eq $before) {
            $stage='FRESH_INSTALL'
            Confirm-BtpDevice
            Test-BtpApk $apk $wanted 9887136
            Require-Btp ($null -eq (Read-BtpInstall))
            Require-Btp ((Invoke-BtpAdb @('install',$apk)) -match '(?m)^Success\s*$')
            Write-Output 'BTP26 INITIAL_INSTALL'
        } elseif (($before.Code -eq 24) -or ($before.Code -eq 25)) {
            $stage='PRIOR_IDENTITY'
            $null=Invoke-BtpAdb @('pull',$before.Path,$old)
            if ($before.Code -eq 24) { Test-BtpApk $old $previous24 9706856 } else { Test-BtpApk $old $previous25 9805160 }
            Confirm-BtpDevice
            $current=Read-BtpInstall
            Require-Btp ($null -ne $current -and $current.Code -eq $before.Code -and $current.Path -ceq $before.Path -and $current.Uid -eq $before.Uid)
            Test-BtpApk $apk $wanted 9887136
            $stage='UPDATE'
            Require-Btp ((Invoke-BtpAdb @('install','-r',$apk)) -match '(?m)^Success\s*$')
            Write-Output ('BTP26 UPDATE_FROM_PINNED_' + $before.Code)
        } else {
            Write-Output 'BTP26 NO_INSTALL_PENDING_READBACK'
        }
    }
    $stage='READBACK'
    Confirm-BtpDevice
    $after=Read-BtpInstall
    Require-Btp ($null -ne $after -and $after.Code -eq 26)
    if ($null -ne $before) { Require-Btp ($before.Uid -eq $after.Uid) }
    $null=Invoke-BtpAdb @('pull',$after.Path,$installed)
    Test-BtpApk $installed $wanted 9887136
    Write-Output 'BTP26 EXACT_INSTALLED_APK_OK'
    if ($Mode -eq 'InstallAndLaunch') {
        $stage='START'
        Confirm-BtpDevice
        $launch=Invoke-BtpAdb @('shell','am','start','-W','-a','android.intent.action.MAIN','-c','android.intent.category.LAUNCHER','-n','cm.naxa.btp/.MainActivity')
        Require-Btp ($launch -match '(?m)^Status:\s*ok\s*$')
        if ($launch -match '(?m)^WaitTime:\s*(\d+)\s*$') { Write-Output ('BTP26 WAIT_MS='+$Matches[1]) }
        $first=Invoke-BtpAdb @('shell','pidof',$pkg)
        Require-Btp ($first -match '^\d+$')
        Start-Sleep -Seconds 10
        Require-Btp ((Invoke-BtpAdb @('shell','pidof',$pkg)) -ceq $first)
        Write-Output 'BTP26 MAIN_PROCESS_STABLE_10S'
    } else {
        $stage='OBSERVATION'
        $first=Invoke-BtpAdb @('shell','pidof',$pkg)
        Require-Btp ($first -match '^\d+$')
        $begin=Read-BtpFrames
        Write-Output 'BTP26 OBSERVATION_90S_BEGIN'
        foreach ($i in 1..9) {
            Start-Sleep -Seconds 10
            Require-Btp ((Invoke-BtpAdb @('shell','pidof',$pkg)) -ceq $first)
        }
        Confirm-BtpDevice
        $end=Read-BtpFrames
        $total=$end.Frames-$begin.Frames
        $slow=$end.Jank-$begin.Jank
        Require-Btp ($total -gt 0 -and $slow -ge 0 -and $slow -le $total)
        Write-Output ('BTP26 FRAMES='+$total+' JANK='+$slow+' WINDOW_S=90')
    }
    $ok=$true
} catch {
    Write-Output ('BTP26 STOP_'+$stage)
} finally {
    if ($owned) {
        foreach ($item in @('candidate.apk','previous.apk','installed.apk')) {
            $local=Join-Path $dir $item
            if (Test-Path -LiteralPath $local) { Remove-Item -LiteralPath $local -Force }
        }
        [IO.Directory]::Delete($dir,$false)
    }
}
if (!$ok) { exit 1 }
exit 0
