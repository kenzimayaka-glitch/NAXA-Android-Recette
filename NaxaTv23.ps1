[CmdletBinding()]
param(
  [Parameter(Mandatory=$true)][ValidateSet("ValidateOnly","Inspect","InstallAndLaunch")][string]$Mode,
  [Parameter(Mandatory=$true)][string]$Parts
)
Set-StrictMode -Version Latest
$ErrorActionPreference = 'Stop'
$pkg = 'cm.naxa.tv'
$digest = 'd14942ea9645a13360331e80b3efb231e5b1cacf6666a88aabe45d1b094a442d'
$previous = '7d123a67dc51e9b1acafbb47b097618502b702498084ba469c0701970811b8a3'
$existing22 = '1ddd824abe0121d2e6600b17e90e89ce1f2d25727c12a23197eeddf297a2755d'
$cert = '352173de3db099ef50c2d554b099a799ee20e0cf35dc332d60bbaa32bf69ff59'
function Require-Check([bool]$condition,[string]$name) {
  if (-not $condition) { throw "STOP: $name" }
}
function Check-File([string]$path,[string]$expected) {
  Require-Check ((Get-FileHash -LiteralPath $path -Algorithm SHA256).Hash -eq $expected) 'APK digest'
}
function Parse-Package([string]$value) {
  $v = [regex]::Match($value,'(?m)^\s*versionCode=(\d+)\s+minSdk=(\d+)\s+targetSdk=(\d+)\s*')
  $name = [regex]::Match($value,'(?m)^\s*versionName=([\d.]+)\s*$')
  $u = [regex]::Match($value,'(?m)^\s*userId=(\d+)\b')
  Require-Check ($v.Success -and $name.Success -and $u.Success) 'package metadata missing'
  Require-Check ($v.Groups[2].Value -eq '26' -and $v.Groups[3].Value -eq '36') 'SDK'
  $code = [int]$v.Groups[1].Value
  $version = $name.Groups[1].Value
  Require-Check (($code -eq 21 -and $version -eq '0.3.18') -or ($code -eq 22 -and $version -eq '0.3.19') -or ($code -eq 23 -and $version -eq '0.3.20')) 'unknown or newer version'
  return [pscustomobject]@{ Code = $code; Uid = $u.Groups[1].Value }
}
function Read-Target([string]$list) {
  $entries = @($list -split '\r?\n' | Where-Object { $_.Trim() -and $_ -notmatch '^List of devices attached' })
  Require-Check ($entries.Count -eq 1) 'exactly one USB device required'
  $line = [regex]::Match($entries[0],'^([A-Za-z0-9_-]+)\s+device\s*$')
  Require-Check ($line.Success -and $line.Groups[1].Value -notmatch '^emulator-') 'physical authorized USB required'
  return $line.Groups[1].Value
}
function Invoke-Device([string[]]$Arguments) {
  $output = & $adb -s $serial @Arguments 2>$null
  Require-Check ($LASTEXITCODE -eq 0) 'device command failed'
  return ($output -join [Environment]::NewLine).Trim()
}
function Assert-Phone {
  Require-Check (((Invoke-Device @('shell','getprop','ro.product.cpu.abilist')) -split ',') -contains 'arm64-v8a') 'arm64 ABI'
  Require-Check ((Invoke-Device @('shell','getprop','ro.product.model')) -ceq 'BND-L21') 'phone model'
  Require-Check ((Invoke-Device @('shell','getprop','ro.build.version.sdk')) -ceq '26') 'phone API'
  Require-Check ((Invoke-Device @('shell','getprop','ro.build.version.release')) -match '^8\.0(?:\.0)?$') 'phone OS'
  Require-Check ((Invoke-Device @('shell','getprop','ro.kernel.qemu')) -ne '1') 'emulator'
  Require-Check ((Invoke-Device @('shell','am','get-current-user')) -ceq '0') 'secondary user'
}
function Read-Installed([string]$dest) {
  $path = Invoke-Device @('shell','pm','path',$pkg)
  Require-Check ($path -cmatch '^package:(/data/app/cm\.naxa\.tv-[A-Za-z0-9_=+-]+/base\.apk)$') 'unexpected or split APK'
  $remote = $Matches[1]
  $dump = Invoke-Device @('shell','dumpsys','package',$pkg)
  $meta = Parse-Package $dump
  if ($meta.Code -eq 23) {
    Require-Check ($dump -match 'cm\.naxa\.tv/\.MainActivity' -and $dump -match 'naxatv' -and $dump -match 'programme') 'TV intent filters'
    Require-Check ($dump -match 'android.permission.RECORD_AUDIO' -and $dump -match 'android.permission.CAMERA') 'TV permission declarations'
  }
  $null = Invoke-Device @('pull',$remote,$dest)
  if ($meta.Code -eq 23) { Check-File $dest $digest } elseif ($meta.Code -eq 22) { Check-File $dest $existing22 } else { Check-File $dest $previous }
  return $meta
}
$work = Join-Path $env:RUNNER_TEMP ('tv-' + [Guid]::NewGuid().ToString('N'))
$null = New-Item -ItemType Directory -Path $work
try {
  $apk = Join-Path $work 'NAXA-TV-0.3.20-23.apk'
  $stream = [IO.File]::Open($apk,[IO.FileMode]::CreateNew,[IO.FileAccess]::Write)
  try {
    for ($i=0; $i -lt 113; $i++) {
      $file = Join-Path $Parts ('part{0:D3}.bin' -f $i)
      $bytes = [IO.File]::ReadAllBytes($file)
      $size = if ($i -eq 112) { 376755 } else { 524288 }
      Require-Check ($bytes.Length -eq $size) 'part length'
      $stream.Write($bytes,0,$bytes.Length)
    }
  } finally { $stream.Dispose() }
  Require-Check ((Get-Item -LiteralPath $apk).Length -eq 59097011) 'APK length'
  Check-File $apk $digest
  Write-Host "FILE_OK package=$pkg version=0.3.20 code=23 size=59097011 minSdk=26 targetSdk=36 sha256=$digest"
  Write-Host "PINNED_CERTIFICATE_FROM_JOB_161627036981=$cert"
  if ($Mode -eq 'ValidateOnly') {
    $sample = "userId=10073`nversionCode=23 minSdk=26 targetSdk=36`nversionName=0.3.20"
    Require-Check ((Parse-Package $sample).Code -eq 23) 'parser'
    Require-Check ((Parse-Package ($sample.Replace('=23 ','=21 ').Replace('0.3.20','0.3.18'))).Code -eq 21) 'previous parser'
    Require-Check ((Parse-Package ($sample.Replace('=23 ','=22 ').Replace('0.3.20','0.3.19'))).Code -eq 22) 'existing 22 parser'
    Require-Check ((Read-Target "List of devices attached`nEXAMPLE`tdevice") -eq 'EXAMPLE') 'USB parser'
    foreach ($case in @('',"a`tdevice`nb`tdevice","a`toffline","a`tunauthorized","emulator-5554`tdevice","host:5555`tdevice")) {
      $rejected = $false
      try { $null = Read-Target $case } catch { $rejected = $true }
      Require-Check $rejected 'USB negative control'
    }
    foreach ($case in @($sample.Replace('=23 ','=24 '),$sample.Replace('0.3.20','0.3.18'),$sample.Replace('=26 ','=27 '),'')) {
      $rejected = $false
      try { $null = Parse-Package $case } catch { $rejected = $true }
      Require-Check $rejected 'package negative control'
    }
    $rejected = $false
    try { Check-File $apk $previous } catch { $rejected = $true }
    Require-Check $rejected 'digest negative control'
    Write-Host 'HOSTED_REASSEMBLY_AND_FIXTURES_OK NO_ADB'
    return
  }
  Require-Check ($env:GITHUB_REPOSITORY -ceq 'kenzimayaka-glitch/NAXA-Android-Recette' -and $env:GITHUB_EVENT_NAME -ceq 'workflow_dispatch' -and $env:GITHUB_REF -ceq 'refs/heads/main' -and $env:GITHUB_RUN_ATTEMPT -ceq '1' -and $env:RUNNER_ENVIRONMENT -ceq 'self-hosted' -and $env:HONOR_WINDOW -ceq 'NAXA-TV-23-BND-L21') 'central slot'
  Require-Check ($Mode -ceq $env:HONOR_MODE) 'mode mismatch'
  $adb = Join-Path $env:USERPROFILE 'NAXA-ADB\platform-tools\adb.exe'
  Require-Check (Test-Path -LiteralPath $adb -PathType Leaf) 'ADB path'
  $list = & $adb devices 2>$null
  Require-Check ($LASTEXITCODE -eq 0) 'device listing'
  $serial = Read-Target ($list -join [Environment]::NewLine)
  Assert-Phone
  Write-Host 'TARGET_OK BND-L21 Android 8.0 API26'
  $packages = Invoke-Device @('shell','pm','list','packages','-u',$pkg)
  $before = $null
  if ($packages -ne '') {
    Require-Check ($packages -ceq "package:$pkg") 'ambiguous installation'
    $before = Read-Installed (Join-Path $work 'before.apk')
    Write-Host "BEFORE_VERIFIED code=$($before.Code)"
  } else { Write-Host 'BEFORE_ABSENT' }
  if ($Mode -eq 'Inspect') { Write-Host 'INSPECTION_ONLY'; return }
  Assert-Phone
  Check-File $apk $digest
  if ($null -eq $before) {
    $result = Invoke-Device @('install',$apk)
    Require-Check ($result -match '(?m)^Success\s*$') 'install'
  } elseif ($before.Code -eq 21 -or $before.Code -eq 22) {
    $result = Invoke-Device @('install','-r',$apk)
    Require-Check ($result -match '(?m)^Success\s*$') 'upgrade'
  } else { Write-Host 'SKIP_IDENTICAL' }
  $after = Read-Installed (Join-Path $work 'after.apk')
  Require-Check ($after.Code -eq 23) 'final version'
  if ($null -ne $before) { Require-Check ($after.Uid -eq $before.Uid) 'UID changed' }
  Write-Host 'INSTALLED_BYTES_OK code=23'
  $launch = Invoke-Device @('shell','am','start','-W','-n','cm.naxa.tv/.MainActivity')
  Require-Check ($launch -match '(?m)^Status: ok\s*$') 'launch status'
  Start-Sleep -Seconds 6
  $focus = Invoke-Device @('shell','dumpsys','window','windows')
  Require-Check ($focus -match 'mCurrentFocus=.*cm\.naxa\.tv/(?:cm\.naxa\.tv)?\.MainActivity') 'foreground'
  Write-Host 'MAIN_ACTIVITY_FOREGROUND'
  $state = Invoke-Device @('shell','dumpsys','activity','activities')
  Require-Check ($state -match 'mResumedActivity:.*cm\.naxa\.tv/(?:cm\.naxa\.tv)?\.MainActivity') 'TV not resumed'
  Write-Host 'TV_RESUMED AND TV_INTENT_FILTERS_OK NO_GRANTS_REQUESTED'
} finally {
  foreach ($name in @('NAXA-TV-0.3.20-23.apk','before.apk','after.apk')) {
    $file = Join-Path $work $name
    if (Test-Path -LiteralPath $file -PathType Leaf) { [IO.File]::Delete($file) }
  }
  [IO.Directory]::Delete($work)
}
