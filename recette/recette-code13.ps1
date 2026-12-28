param(
    [Parameter(Mandatory=$true)][ValidatePattern('^[a-f0-9]{40}$')][string]$PayloadCommit,
    [Parameter(Mandatory=$true)][ValidatePattern('^[a-f0-9]{64}$')][string]$ManifestSha256
)
$ErrorActionPreference='Stop'
Set-StrictMode -Version Latest
$Repo='kenzimayaka-glitch/NAXA-Android-Recette'
$Package='cm.naxa.kiosko'
$Expected='3f99305acb7df9fb5c92eef46e50f265abeb41f3be8d215b4fb33d259b2c6312'
$Previous='40def4e7c38472ee16ff1352f58733ff766af8dca6ae038dc5fd4105f05a6f7c'
$Certificate='ae528795d08e6615fa1f48bf341c75afbcc107f683ada0b66fdbea38a02648de'
$Adb=Join-Path $env:USERPROFILE 'NAXA-ADB\platform-tools\adb.exe'
if($env:GITHUB_REPOSITORY -ne $Repo -or $env:GITHUB_REF -ne 'refs/heads/main' -or -not $env:GH_TOKEN){throw 'Execution context not authorized'}
if(-not (Test-Path -LiteralPath $Adb -PathType Leaf)){throw 'ADB unavailable'}
$Work=Join-Path $env:RUNNER_TEMP ('kiosko-code13-'+$env:GITHUB_RUN_ID+'-'+[Guid]::NewGuid().ToString('N'))
if(Test-Path -LiteralPath $Work){throw 'Temporary path collision'}
New-Item -ItemType Directory -Path $Work | Out-Null
$Headers=@{Authorization=('Bearer '+$env:GH_TOKEN);Accept='application/vnd.github.raw+json'}
function Download-Payload([string]$Name,[string]$Path) {
    if($Name -notmatch '^(manifest\.json|part[0-9]{2}\.bin)$'){throw 'Unapproved payload filename'}
    $Uri="https://api.github.com/repos/$Repo/contents/payload/$Name"+"?ref=$PayloadCommit"
    Invoke-WebRequest -UseBasicParsing -Uri $Uri -Headers $Headers -MaximumRedirection 0 -OutFile $Path -ErrorAction Stop
}
function Assert-File([string]$Path,[long]$Size,[string]$Sha) {
    if(-not (Test-Path -LiteralPath $Path -PathType Leaf)){throw 'Expected file missing'}
    if((Get-Item -LiteralPath $Path).Length -ne $Size){throw 'File size mismatch'}
    if((Get-FileHash -LiteralPath $Path -Algorithm SHA256).Hash.ToLowerInvariant() -ne $Sha){throw 'SHA256 mismatch'}
}
function Invoke-Adb([string[]]$Arguments) {
    $prior=$ErrorActionPreference
    try {
        $ErrorActionPreference='Continue'
        $Output=& $Adb @Arguments 2>&1
        $code=$LASTEXITCODE
    } finally {$ErrorActionPreference=$prior}
    if($code -ne 0){throw 'ADB command failed'}
    return @($Output | ForEach-Object { [string]$_ })
}
function Get-PackageState([string]$Serial,[int]$Code,[string]$Version) {
    $text=(Invoke-Adb @('-s',$Serial,'shell','dumpsys','package',$Package)) -join "`n"
    if($text -notmatch "(?m)\bversionCode=$Code(?:\s|$)" -or $text -notmatch ("(?m)\bversionName="+[Regex]::Escape($Version)+"\s*$")) {throw 'Unexpected package version'}
    $uid=[Regex]::Match($text,'(?m)\buserId=(\d+)')
    if(-not $uid.Success){throw 'Package UID unavailable'}
    $paths=@(Invoke-Adb @('-s',$Serial,'shell','pm','path',$Package) | Where-Object {$_ -match '^package:'})
    if($paths.Count -ne 1){throw 'Expected monolithic base APK'}
    $pathMatch=[Regex]::Match($paths[0],'^package:(/data/app/.+/base\.apk)$')
    if(-not $pathMatch.Success){throw 'Expected monolithic base APK'}
    return @{Uid=$uid.Groups[1].Value;Path=$pathMatch.Groups[1].Value}
}
try {
    $manifestPath=Join-Path $Work 'manifest.json'
    Download-Payload 'manifest.json' $manifestPath
    if((Get-FileHash -LiteralPath $manifestPath -Algorithm SHA256).Hash.ToLowerInvariant() -ne $ManifestSha256){throw 'Manifest integrity mismatch'}
    $m=Get-Content -LiteralPath $manifestPath -Raw | ConvertFrom-Json
    if($m.schema -ne 1 -or $m.package -ne $Package -or $m.versionCode -ne 13 -or $m.versionName -ne '0.1.12' -or $m.size -ne 14581255 -or $m.sha256 -ne $Expected -or $m.certificateSha256 -ne $Certificate -or $m.source -ne 'f641b44e6013fec26b11be3f05238ae011a1bf44' -or $m.signatureRun -ne 52251905381 -or $m.signatureJob -ne 161591152825 -or $m.previous.versionCode -ne 12 -or $m.previous.versionName -ne '0.1.11' -or $m.previous.size -ne 14515719 -or $m.previous.sha256 -ne $Previous -or @($m.parts).Count -ne 28){throw 'Unexpected release manifest'}
    $apk=Join-Path $Work 'kiosko.apk'
    $stream=[System.IO.File]::Open($apk,[System.IO.FileMode]::CreateNew,[System.IO.FileAccess]::Write,[System.IO.FileShare]::None)
    try {
        for($i=0;$i -lt 28;$i++){
            $part=$m.parts[$i];$name=('part{0:D2}.bin' -f $i)
            if($part.file -ne $name -or $part.sha256 -notmatch '^[a-f0-9]{64}$' -or $part.size -le 0 -or $part.size -gt 524288){throw 'Malformed part manifest'}
            $path=Join-Path $Work $name
            Download-Payload $name $path
            Assert-File $path ([long]$part.size) $part.sha256
            $chunk=[System.IO.File]::OpenRead($path)
            try {$chunk.CopyTo($stream)} finally {$chunk.Dispose()}
            Remove-Item -LiteralPath $path -Force
        }
    } finally {$stream.Dispose()}
    Assert-File $apk 14581255 $Expected
    Write-Output 'CODE13_PAYLOAD_SHA256_SIZE_AND_28_PARTS_OK'

    # SDK verifier is optional on this disk-constrained runner. The pinned
    # byte identity already binds both APKs to the isolated apksigner proof.
    # Android install -r additionally enforces compatibility with the
    # incumbent signing identity. Never install if any available verifier fails.
    $tools=$null
    $sdkRoots=@()
    if($env:ANDROID_SDK_ROOT){$sdkRoots+= $env:ANDROID_SDK_ROOT}
    if($env:ANDROID_HOME){$sdkRoots+= $env:ANDROID_HOME}
    foreach($sdk in $sdkRoots | Select-Object -Unique){
        $bt=Join-Path $sdk 'build-tools'
        if(Test-Path -LiteralPath $bt){
            $tools=Get-ChildItem -LiteralPath $bt -Directory | Sort-Object Name -Descending | Where-Object {Test-Path -LiteralPath (Join-Path $_.FullName 'apksigner.bat')} | Select-Object -First 1
            if($tools){break}
        }
    }
    if($tools){
        $signer=Join-Path $tools.FullName 'apksigner.bat'
        $certText=(& $signer verify --print-certs $apk 2>&1) -join "`n"
        if($LASTEXITCODE -ne 0 -or $certText -notmatch "(?i)Signer #1 certificate SHA-256 digest:\s*$Certificate(?:\s|$)"){throw 'Candidate signer verification failed'}
        $aapt=Join-Path $tools.FullName 'aapt.exe'
        if(Test-Path -LiteralPath $aapt){
            $badging=(& $aapt dump badging $apk 2>&1) -join "`n"
            if($LASTEXITCODE -ne 0 -or $badging -notmatch "package: name='cm\.naxa\.kiosko' versionCode='13' versionName='0\.1\.12'"){throw 'Candidate package verification failed'}
        }
        Write-Output 'LOCAL_APKSIGNER_CERTIFICATE_OK'
    }else{
        Write-Output 'CERTIFICATE_BOUND_BY_OFFICIAL_SHA256_AND_ANDROID_REPLACEMENT'
    }
    Invoke-Adb @('start-server') | Out-Null
    $rows=@(Invoke-Adb @('devices') | Where-Object {$_ -match '^\S+\s+\S+' -and $_ -notmatch '^List of devices' -and $_ -notmatch '^\*'})
    if($rows.Count -ne 1){throw 'Exactly one authorized Android device required'}
    $deviceMatch=[Regex]::Match($rows[0],'^(\S+)\s+device\s*$')
    if(-not $deviceMatch.Success){throw 'Exactly one authorized Android device required'}
    $serial=$deviceMatch.Groups[1].Value
    $model=((Invoke-Adb @('-s',$serial,'shell','getprop','ro.product.model')) -join '').Trim()
    $api=((Invoke-Adb @('-s',$serial,'shell','getprop','ro.build.version.sdk')) -join '').Trim()
    if($model -ne 'BND-L21' -or $api -ne '26'){throw 'Wrong physical telephone'}
    $before=Get-PackageState $serial 12 '0.1.11'
    $old=Join-Path $Work 'previous.apk'
    Invoke-Adb @('-s',$serial,'pull',$before.Path,$old) | Out-Null
    Assert-File $old 14515719 $Previous
    if($tools){
        $oldCert=(& $signer verify --print-certs $old 2>&1) -join "`n"
        if($LASTEXITCODE -ne 0 -or $oldCert -notmatch "(?i)Signer #1 certificate SHA-256 digest:\s*$Certificate(?:\s|$)"){throw 'Incumbent signer verification failed'}
    }
    Write-Output 'PHYSICAL_PRECHECK_BND_L21_API26_CODE12_SHA256_OK'
    $install=Invoke-Adb @('-s',$serial,'install','-r',$apk)
    if(($install -join "`n") -notmatch '(?m)^Success\s*$'){throw 'Android did not confirm replacement'}
    $after=Get-PackageState $serial 13 '0.1.12'
    if($after.Uid -ne $before.Uid){throw 'Package UID changed'}
    $installed=Join-Path $Work 'installed.apk'
    Invoke-Adb @('-s',$serial,'pull',$after.Path,$installed) | Out-Null
    Assert-File $installed 14581255 $Expected
    Write-Output 'PHYSICAL_INSTALL_R_CODE12_TO_13_UID_SHA256_SIGNER_COMPATIBILITY_OK'
    Invoke-Adb @('-s',$serial,'shell','am','force-stop',$Package) | Out-Null
    $start=Invoke-Adb @('-s',$serial,'shell','am','start','-W','-n',"$Package/.MainActivity")
    if(($start -join "`n") -notmatch '(?m)^Status:\s+ok\s*$'){throw 'Activity start not confirmed'}
    Start-Sleep -Seconds 3
    $pidResult=((Invoke-Adb @('-s',$serial,'shell','pidof',$Package)) -join ' ').Trim()
    if($pidResult -notmatch '^\d+(?:\s+\d+)*$'){throw 'Kiosko process not running'}
    Write-Output 'PHYSICAL_CODE13_COLD_START_OK'
    Write-Output 'NO_LOGIN_OR_BUSINESS_TEST_PERFORMED'
} finally {
    Remove-Item -LiteralPath $Work -Recurse -Force -ErrorAction SilentlyContinue
}
