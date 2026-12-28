# My NAXA 0.3.2 (6). Inert until the private central dispatcher issues a slot.
# ASCII for Windows PowerShell 5.1. Exit code 0 only covers machine checks.
[CmdletBinding()]
param([ValidateRange(0,300)][int]$ObservationSeconds = 0)
Set-StrictMode -Version Latest
$ErrorActionPreference='Stop'
$ProgressPreference='SilentlyContinue'
$phase='gate'
$pkg='cm.naxa.mynaxa.nativeqa'
$component=$pkg+'/cm.naxa.mynaxa.MainActivity'
$cert='efab8f4986bb36824b4f45679ef995bdf01aa7c618e0c0ba4e960213de9206d6'
$digest='7e49832b7ce3dcc01776504f624d1e942bf0c79563937cd83ae88494879ac61c'
$size=8374019
# Each immutable digest is separately attested by Jobly under the same DER pin.
$known=@{
  '05a28e4566c1227c78109e420621c3c5500c6efe435a5ed89c307296dc1bc5c4'=@(2,8324811,'0.2.0')
  'a19948d1ab9745cea632b26352d021db43d6cce12bdf0832575ab719b2f09508'=@(3,8341195,'0.2.1')
  '094221e905d2343f6b1ecf77ee33c4d660215483409a034c057b92074a9d61a4'=@(4,8357579,'0.3.0')
  'ef2df0219739f694c772afd910502498d86a60e4af5945d97de796a0bb3e2d3e'=@(5,8357579,'0.3.1')
  '7e49832b7ce3dcc01776504f624d1e942bf0c79563937cd83ae88494879ac61c'=@(6,8374019,'0.3.2')
}
$dir=$null
$exitStatus=1
function Assert-Mn([bool]$ok) { if (!$ok) { throw 'guard' } }

function Get-MnPayload([string]$dest) {
  $local=Join-Path $env:RUNNER_TEMP 'My-NAXA-0.3.2-6-d20f6f42.apk'
  $url=$env:MN_PRIVATE_APK_URL
  [Environment]::SetEnvironmentVariable('MN_PRIVATE_APK_URL',$null,'Process')
  if ([IO.File]::Exists($local)) {
    Assert-Mn ((Get-Item -LiteralPath $local).Length -eq $size)
    [IO.File]::Copy($local,$dest,$false)
    return
  }
  # Only the central pilot can provide this existing short-lived private URL.
  $u=[Uri]$url
  Assert-Mn ($u.Scheme -ceq 'https' -and $u.Port -eq 443 -and !$u.UserInfo -and !$u.Fragment)
  Assert-Mn ($u.Host -ceq 'idupfjbkwjcavyisxteo.supabase.co')
  Assert-Mn ($u.AbsolutePath -ceq '/storage/v1/object/sign/my-naxa-distribution/My-NAXA-0.3.2-6-d20f6f42.apk')
  Assert-Mn ($u.Query -cmatch '^\?token=[A-Za-z0-9_.-]+(&download=My-NAXA-0\.3\.2-6-d20f6f42\.apk)?$')
  $req=[Net.HttpWebRequest]::Create($u)
  $req.AllowAutoRedirect=$false
  $req.UseDefaultCredentials=$false
  $req.Timeout=30000
  $req.ReadWriteTimeout=30000
  $res=$req.GetResponse()
  try {
    Assert-Mn ([int]$res.StatusCode -eq 200 -and ($res.ContentLength -eq $size -or $res.ContentLength -eq -1))
    $inputStream=$res.GetResponseStream()
    $out=[IO.File]::Open($dest,'CreateNew','Write','None')
    try {
      $buf=New-Object byte[] 65536
      while (($count=$inputStream.Read($buf,0,$buf.Length)) -gt 0) {
        Assert-Mn (($out.Length+$count) -le $size)
        $out.Write($buf,0,$count)
      }
    } finally { $out.Dispose() }
  } finally { $res.Dispose() }
}

# Read only the embedded DER of the single v2 signer, after the exact APK pin.
# Full cryptographic verification was done by apksigner in the signature jobs.
function Test-MnCertificate([byte[]]$b) {
  $end=$b.Length-22
  Assert-Mn ([BitConverter]::ToUInt32($b,$end) -eq 0x06054b50)
  $cd=[int][BitConverter]::ToUInt32($b,$end+16)
  Assert-Mn ([Text.Encoding]::ASCII.GetString($b,$cd-16,16) -ceq 'APK Sig Block 42')
  $length=[long][BitConverter]::ToUInt64($b,$cd-24)
  $i=[int]($cd-$length-8)
  Assert-Mn ([BitConverter]::ToUInt64($b,$i) -eq $length)
  $i+=8
  $found=0
  while ($i -lt ($cd-24)) {
    $len=[int][BitConverter]::ToUInt64($b,$i)
    $next=$i+8+$len
    Assert-Mn ($len -ge 4 -and $next -le ($cd-24))
    if ([BitConverter]::ToUInt32($b,$i+8) -eq 0x7109871a) {
      $found++
      $j=$i+12
      $all=[int][BitConverter]::ToUInt32($b,$j)
      $one=[int][BitConverter]::ToUInt32($b,$j+4)
      Assert-Mn ($j+4+$all -eq $next -and $one+4 -eq $all)
      $j+=12
      $j+=4+[int][BitConverter]::ToUInt32($b,$j)
      $certs=[int][BitConverter]::ToUInt32($b,$j)
      $der=[int][BitConverter]::ToUInt32($b,$j+4)
      Assert-Mn ($der -gt 0 -and $der+4 -le $certs -and $j+4+$certs -le $next)
      $h=[Security.Cryptography.SHA256]::Create()
      try { $pin=[BitConverter]::ToString($h.ComputeHash($b,$j+8,$der)).Replace('-','') }
      finally { $h.Dispose() }
      Assert-Mn ($pin -eq $cert)
    }
    $i=$next
  }
  Assert-Mn ($i -eq ($cd-24) -and $found -eq 1)
}

# Decode the binary AndroidManifest.xml string pool and typed scalar attributes.
function Get-MnFields([byte[]]$b) {
  $values=@{}
  $strings=New-Object 'System.Collections.Generic.List[string]'
  $o=8
  Assert-Mn ([BitConverter]::ToUInt16($b,0) -eq 3)
  while ($o -lt $b.Length) {
    $tag=[BitConverter]::ToUInt16($b,$o)
    $header=[BitConverter]::ToUInt16($b,$o+2)
    $total=[int][BitConverter]::ToUInt32($b,$o+4)
    Assert-Mn ($total -ge 8 -and $o+$total -le $b.Length)
    if ($tag -eq 1) {
      $n=[int][BitConverter]::ToUInt32($b,$o+8)
      $utf8=([BitConverter]::ToUInt32($b,$o+16) -band 256) -ne 0
      $start=$o+[int][BitConverter]::ToUInt32($b,$o+20)
      for ($i=0;$i -lt $n;$i++) {
        $p=$start+[int][BitConverter]::ToUInt32($b,$o+$header+4*$i)
        if ($utf8) {
          if ($b[$p] -ge 128) { $p++ }
          $p++
          $l=[int]$b[$p]
          $p++
          if ($l -ge 128) { $l=($l-128)*256+$b[$p]; $p++ }
          $strings.Add([Text.Encoding]::UTF8.GetString($b,$p,$l))
        } else {
          $l=[int][BitConverter]::ToUInt16($b,$p)
          Assert-Mn ($l -lt 32768)
          $strings.Add([Text.Encoding]::Unicode.GetString($b,$p+2,2*$l))
        }
      }
    } elseif ($tag -eq 0x102) {
      $x=$o+$header
      $name=$strings[[int][BitConverter]::ToUInt32($b,$x+4)]
      $p=$x+[BitConverter]::ToUInt16($b,$x+8)
      $stride=[BitConverter]::ToUInt16($b,$x+10)
      $count=[BitConverter]::ToUInt16($b,$x+12)
      for ($i=0;$i -lt $count;$i++) {
        $attr=$strings[[int][BitConverter]::ToUInt32($b,$p+4)]
        $v=[BitConverter]::ToUInt32($b,$p+16)
        if ($b[$p+15] -eq 3) { $v=$strings[[int]$v] }
        if ($name -in @('manifest','uses-sdk','application')) { $values[$name+'.'+$attr]=$v }
        if ($name -eq 'activity' -and $attr -eq 'name' -and $v -ceq 'cm.naxa.mynaxa.MainActivity') { $values.main=$true }
        $p+=$stride
      }
    }
    $o+=$total
  }
  return $values
}

function Test-MnApk([string]$file,[bool]$release) {
  $sum=(Get-FileHash -LiteralPath $file -Algorithm SHA256).Hash.ToLowerInvariant()
  Assert-Mn ($known.ContainsKey($sum))
  if ($release) { Assert-Mn ($sum -ceq $digest) }
  $record=$known[$sum]
  Assert-Mn ((Get-Item -LiteralPath $file).Length -eq $record[1])
  Test-MnCertificate ([IO.File]::ReadAllBytes($file))
  $z=[IO.Compression.ZipFile]::OpenRead($file)
  try {
    $stream=$z.GetEntry('AndroidManifest.xml').Open()
    $mem=New-Object IO.MemoryStream
    try { $stream.CopyTo($mem); $v=Get-MnFields ($mem.ToArray()) }
    finally { $mem.Dispose(); $stream.Dispose() }
  } finally { $z.Dispose() }
  Assert-Mn ($v['manifest.package'] -ceq $pkg -and $v['manifest.versionName'] -ceq $record[2])
  Assert-Mn ($v['manifest.versionCode'] -eq $record[0] -and $v['uses-sdk.minSdkVersion'] -eq 26)
  Assert-Mn (!$v['application.debuggable'] -and $v['main'])
  return $record[0]
}

# No command interpreter on Windows. All process output stays in memory.
function Invoke-MnAdb([string]$line,[int]$seconds=20,[bool]$allowMissing=$false) {
  $p=New-Object Diagnostics.Process
  $p.StartInfo.FileName=$adb
  $p.StartInfo.Arguments=$line
  $p.StartInfo.UseShellExecute=$false
  $p.StartInfo.CreateNoWindow=$true
  $p.StartInfo.RedirectStandardOutput=$true
  $p.StartInfo.RedirectStandardError=$true
  try {
    Assert-Mn ($p.Start())
    $stdout=$p.StandardOutput.ReadToEndAsync()
    $stderr=$p.StandardError.ReadToEndAsync()
    if (!$p.WaitForExit(1000*$seconds)) {
      try { $p.Kill() } catch {}
      throw 'outcome unknown'
    }
    $s=$stdout.GetAwaiter().GetResult().Trim()
    $err=$stderr.GetAwaiter().GetResult().Trim()
    if ($allowMissing -and $p.ExitCode -eq 1 -and !$s -and !$err) { return '' }
    Assert-Mn ($p.ExitCode -eq 0)
    return $s
  } finally { $p.Dispose() }
}
function Assert-MnDevice {
  $list=Invoke-MnAdb 'devices'
  $lines=@($list -split '\r?\n' | Where-Object { $_.Trim() })
  Assert-Mn ($lines.Count -eq 2 -and $lines[0].Trim() -eq 'List of devices attached')
  Assert-Mn ($lines[1] -cmatch '^([A-Za-z0-9]{4,64})\s+device$')
  $id=($lines[1] -split '\s+')[0]
  Assert-Mn ($id -cmatch '^[A-Za-z0-9]{4,64}$')
  if ($script:serial) { Assert-Mn ($script:serial -ceq $id) }
  $script:serial=$id
  Assert-Mn ((Invoke-MnAdb "-s $id shell getprop ro.product.model") -ceq 'BND-L21')
  Assert-Mn ((Invoke-MnAdb "-s $id shell getprop ro.build.version.sdk") -ceq '26')
  Assert-Mn ((Invoke-MnAdb "-s $id shell am get-current-user") -ceq '0')
}
function Get-MnInstalled([string]$name,[bool]$required) {
  $s=Invoke-MnAdb "-s $serial shell pm path $pkg" 20 (!$required)
  if (!$s) { Assert-Mn (!$required); return 0 }
  Assert-Mn ($s -cmatch '^package:/data/app/cm\.naxa\.mynaxa\.nativeqa-[a-zA-Z0-9_+=-]+/base\.apk$')
  $path=$s.Substring(8)
  $copy=Join-Path $dir $name
  $null=Invoke-MnAdb ('-s '+$serial+' pull "'+$path+'" "'+$copy+'"') 60
  return (Test-MnApk $copy $required)
}
function Read-MnFrames([string]$label) {
  $s=Invoke-MnAdb "-s $serial shell dumpsys gfxinfo $pkg"
  $n=[regex]::Match($s,'Total frames rendered:\s*(\d+)')
  $j=[regex]::Match($s,'Janky frames:\s*(\d+)')
  if ($n.Success -and $j.Success -and [long]$n.Groups[1].Value -gt 0) {
    Write-Host ('MN_GFX_'+$label+' total='+$n.Groups[1].Value+' janky='+$j.Groups[1].Value)
  } else { Write-Host ('MN_GFX_'+$label+'_UNAVAILABLE') }
}
function Read-MnPermissions {
  $s=Invoke-MnAdb ("-s $serial shell dumpsys package $pkg | grep -E 'versionCode=|versionName=|android.permission.(INTERNET|ACCESS_COARSE_LOCATION|ACCESS_FINE_LOCATION):'")
  Assert-Mn ($s -match '\bversionCode=6\b' -and $s -match '\bversionName=0\.3\.2\b')
  foreach ($perm in @('INTERNET','ACCESS_COARSE_LOCATION','ACCESS_FINE_LOCATION')) {
    $match=[regex]::Match($s,('android\.permission\.'+$perm+':\s*granted=(true|false)'))
    if ($match.Success) { Write-Host ('MN_PERMISSION_'+$perm+'='+$match.Groups[1].Value) }
    else { Write-Host ('MN_PERMISSION_'+$perm+'=unknown') }
  }
}
try {
  Assert-Mn ($PSVersionTable.PSVersion -ge [version]'5.1')
  Assert-Mn ($env:GITHUB_REPOSITORY -ceq 'kenzimayaka-glitch/NAXA-Android-Recette')
  Assert-Mn ($env:GITHUB_EVENT_NAME -ceq 'workflow_dispatch' -and $env:GITHUB_REF -ceq 'refs/heads/main')
  Assert-Mn ($env:RUNNER_OS -ceq 'Windows' -and $env:RUNNER_ARCH -ceq 'X64' -and $env:MN_RUNNER_CLASS -ceq 'self-hosted')
  Assert-Mn ($env:GITHUB_RUN_ID -match '^\d+$' -and $env:GITHUB_RUN_ATTEMPT -ceq '1')
  Assert-Mn ($env:MN_CENTRAL_SLOT -ceq ('my-naxa-6/'+$env:GITHUB_RUN_ID))
  Assert-Mn ($env:MN_ISOLATED -ceq 'confirmed' -and $env:RUNNER_DEBUG -ne '1')
  Assert-Mn (!$env:ADB_SERVER_SOCKET -and !$env:ANDROID_ADB_SERVER_ADDRESS -and !$env:ANDROID_ADB_SERVER_PORT)
  $phase='tools'
  Add-Type -AssemblyName System.IO.Compression.FileSystem
  $adb=Join-Path $env:USERPROFILE 'NAXA-ADB\platform-tools\adb.exe'
  Assert-Mn ([IO.File]::Exists($adb))
  $script:serial=''
  $temp=Join-Path $env:RUNNER_TEMP ('mn-6-'+[guid]::NewGuid().ToString('N'))
  Assert-Mn (![IO.Directory]::Exists($temp))
  $dir=[IO.Directory]::CreateDirectory($temp).FullName
  $apk=Join-Path $dir 'release.apk'
  $phase='payload'
  Get-MnPayload $apk
  $phase='release-verification'
  Assert-Mn ((Test-MnApk $apk $true) -eq 6)
  Write-Host ('MN_RELEASE_OK package='+$pkg+' version=0.3.2 code=6 minSdk=26 bytes='+$size+' sha256='+$digest+' cert='+$cert)
  $phase='device'
  Assert-MnDevice
  Write-Host 'MN_TARGET_OK BND-L21 API26'
  $phase='existing-apk'
  $before=Get-MnInstalled 'before.apk' $false
  Assert-Mn ($before -in @(0,2,3,4,5,6))
  Write-Host ('MN_BASE_CODE='+$before)
  if ($before -ne 6) {
    Assert-MnDevice
    Assert-Mn ((Get-FileHash -LiteralPath $apk -Algorithm SHA256).Hash -eq $digest)
    $phase='install-uncertain-do-not-retry'
    $action='install --user 0'
    if ($before -ne 0) { $action='install -r --user 0' }
    $status=Invoke-MnAdb ('-s '+$serial+' '+$action+' "'+$apk+'"') 150
    Assert-Mn ($status -match '(?m)^Success\s*$')
  } else { Write-Host 'MN_ALREADY_EXACT_NO_INSTALL' }
  $phase='installed-verification'
  Assert-MnDevice
  Assert-Mn ((Get-MnInstalled 'after.apk' $true) -eq 6)
  Write-Host 'MN_INSTALLED_EXACT'
  Read-MnPermissions
  $phase='launch'
  Assert-MnDevice
  $launch=Invoke-MnAdb "-s $serial shell am start --user 0 -W -a android.intent.action.MAIN -c android.intent.category.LAUNCHER -n $component" 60
  Assert-Mn ($launch -match '(?m)^Status:\s*ok\s*$' -and $launch -notmatch 'Exception|Error:|Timeout')
  $ms=[regex]::Match($launch,'WaitTime:\s*(\d+)')
  if ($ms.Success) { Write-Host ('MN_AM_WAIT_MS='+$ms.Groups[1].Value) }
  $first=Invoke-MnAdb "-s $serial shell pidof $pkg"
  Assert-Mn ($first -match '^[0-9]+$')
  Start-Sleep -Seconds 5
  Read-MnFrames 'FIRST'
  $phase='observation'
  if ($ObservationSeconds -gt 0) {
    Write-Host 'MN_OBSERVATION_OPEN'
    Start-Sleep -Seconds $ObservationSeconds
  }
  Assert-MnDevice
  $last=Invoke-MnAdb "-s $serial shell pidof $pkg"
  Assert-Mn ($last -ceq $first)
  Read-MnFrames 'LAST'
  Read-MnPermissions
  Write-Host 'MN_PROCESS_STABLE_AT_SAMPLES'
  Write-Host 'MN_MANUAL_CHECKS_REQUIRE_SEPARATE_EVIDENCE'
  $exitStatus=0
} catch {
  Write-Host ('MN_STOP_'+$phase)
} finally {
  if ($dir) {
    try { [IO.Directory]::Delete($dir,$true) }
    catch { Write-Host 'MN_TEMP_CLEANUP_FAILED'; $exitStatus=1 }
  }
}
exit $exitStatus
