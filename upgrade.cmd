@echo off
setlocal EnableExtensions DisableDelayedExpansion
if not "%RUNNER_OS%"=="Windows" exit /b 1
if not "%RUNNER_ARCH%"=="X64" exit /b 1
if not "%NS_RUNNER_CLASS%"=="self-hosted" exit /b 1
if "%RUNNER_DEBUG%"=="1" exit /b 1
if defined ADB_SERVER_SOCKET exit /b 1
if defined ANDROID_ADB_SERVER_ADDRESS exit /b 1
if defined ANDROID_ADB_SERVER_PORT exit /b 1
if not "%NS_CENTRAL_SLOT%"=="services-9-to-10" exit /b 1
if not "%GITHUB_REPOSITORY_ID%"=="1514636164" exit /b 1
set "D=%RUNNER_TEMP%\ns-ten-%GITHUB_RUN_ID%"
if exist "%D%" exit /b 1
mkdir "%D%" || exit /b 1
cd /d "%~dp0apk" || exit /b 1
certutil -hashfile part00.bin SHA256 | findstr /I /X /C:"3c8890152f8deeff7471892bbad6857d41af433892ed1a09c140fb90af2c1d75" >nul || exit /b 1
certutil -hashfile part01.bin SHA256 | findstr /I /X /C:"dfe6e1004a8b8ed6f835c142c15c4bee263bdad1d332bdcc4b642118e4624dca" >nul || exit /b 1
certutil -hashfile part02.bin SHA256 | findstr /I /X /C:"a04199c27d0f132f3e5b445d96fc03a2a6162db7b9ff188fc99335e71a5e9be4" >nul || exit /b 1
certutil -hashfile part03.bin SHA256 | findstr /I /X /C:"3077749ab8786e94e9bea1f90f262a09b256cfb3e9d4ecc2001412cefc6ed555" >nul || exit /b 1
certutil -hashfile part04.bin SHA256 | findstr /I /X /C:"31b6119d331101d319eb966288739fd730129019c275ce9fbdcfb8a018c0a3a8" >nul || exit /b 1
certutil -hashfile part05.bin SHA256 | findstr /I /X /C:"e4b1af7c55bcb0908f8fa12f36b2fe0fd8053fd2fb69c95bc95396da0917175f" >nul || exit /b 1
certutil -hashfile part06.bin SHA256 | findstr /I /X /C:"b52c7dcfb40d711995b799cd7390badd965b0cbde751cdd4ae6d117cdcd178a2" >nul || exit /b 1
certutil -hashfile part07.bin SHA256 | findstr /I /X /C:"31028835b4bf3ad2d32fdbb5e94d20de6123439b5952f4f1447e009a8fa70300" >nul || exit /b 1
certutil -hashfile part08.bin SHA256 | findstr /I /X /C:"4d8692b72b6d8f97f047e096154f5a936223df32d3cfc43946d570da2eb9d16a" >nul || exit /b 1
certutil -hashfile part09.bin SHA256 | findstr /I /X /C:"96024173f55e77abdad6ffd36dfbc87f380a72d4e4c7cbdf0fa2ad65d7627af1" >nul || exit /b 1
certutil -hashfile part10.bin SHA256 | findstr /I /X /C:"612714c234468e89568497517734a50687bddc58ef54281bb90a2754dce30418" >nul || exit /b 1
certutil -hashfile part11.bin SHA256 | findstr /I /X /C:"7872416e6de7260f18f3dea9dd6abbb9bf2c7c860e12beda3fafeb7cb74cdb57" >nul || exit /b 1
certutil -hashfile part12.bin SHA256 | findstr /I /X /C:"d832f1b67ae8cc9417f85afebcf43f5de78034d78906dbbc4ed272779965c8fc" >nul || exit /b 1
certutil -hashfile part13.bin SHA256 | findstr /I /X /C:"b2b1b03af796f1d33c228aca2f6cfa2df2198e03e9b84f35312ed312caf6142c" >nul || exit /b 1
certutil -hashfile part14.bin SHA256 | findstr /I /X /C:"e3faace6ddf6a5fa6466bc62f6486d5862f0ddb301d8fa0216f6e4b188313eb0" >nul || exit /b 1
certutil -hashfile part15.bin SHA256 | findstr /I /X /C:"0036a77c4c5f4d543d1d017854421948898a367d85d3ea8a9693da5f68535bd4" >nul || exit /b 1
certutil -hashfile part16.bin SHA256 | findstr /I /X /C:"134f8068f8fd2d843c6d88f1121aeaffee8c9c01d9351dee9efa755986833323" >nul || exit /b 1
certutil -hashfile part17.bin SHA256 | findstr /I /X /C:"a440a5709e27c0121f9c11e8cfaab225195f37294ed93e4bb7c060d99b2fda01" >nul || exit /b 1
certutil -hashfile part18.bin SHA256 | findstr /I /X /C:"704ac00cb4e8c394310be62ca4c50d81d7351471bc364caff4c405060c70ddea" >nul || exit /b 1
certutil -hashfile part19.bin SHA256 | findstr /I /X /C:"9e552681d55654b7809edea810456b87407dc7431aa7bd3ebe643957d87291b1" >nul || exit /b 1
certutil -hashfile part20.bin SHA256 | findstr /I /X /C:"96c79c1ade5d84d9d7db4f4387e410d2867b8770437ae8cef07ea2d8b66d47ee" >nul || exit /b 1
certutil -hashfile part21.bin SHA256 | findstr /I /X /C:"0753455694acb726e349ed867286720162212b2944f1c8c41099801de944a4c8" >nul || exit /b 1
certutil -hashfile part22.bin SHA256 | findstr /I /X /C:"135e9956ec277d4f6e7f54f79f7eb28e652834cd591099e4dbcc599adfc9869b" >nul || exit /b 1
certutil -hashfile part23.bin SHA256 | findstr /I /X /C:"b5d80aa44d37426049ef4187a00bd54129ca21de9cf0a869b35af76e917bff2c" >nul || exit /b 1
certutil -hashfile part24.bin SHA256 | findstr /I /X /C:"ff3f1f5345f1383d8b4bd2e96d6e974177544d4719ad2e02122c8e9f927add45" >nul || exit /b 1
certutil -hashfile part25.bin SHA256 | findstr /I /X /C:"2a479d14e3514305921a002cd4cdf50306cb885ccdc149f4972cb12dcfe4b118" >nul || exit /b 1
certutil -hashfile part26.bin SHA256 | findstr /I /X /C:"04a9a375289840ccfa4b3121d16cf44718a889b52a78d858789faf53c471859e" >nul || exit /b 1
certutil -hashfile part27.bin SHA256 | findstr /I /X /C:"00b7c093f9a44b858ac68dcb56c706e7bedb021d5d4ec848cd6809f3d6e520c8" >nul || exit /b 1
certutil -hashfile part28.bin SHA256 | findstr /I /X /C:"cb7aad219ebf3245a37e7a03aa7bde0c90eda45233ea48acf7b1c97856ebe036" >nul || exit /b 1
certutil -hashfile part29.bin SHA256 | findstr /I /X /C:"16c0d4a9bb55f89c82f100d68f3f77a9cc8b3021245e7fe5da432c3452f71676" >nul || exit /b 1
certutil -hashfile part30.bin SHA256 | findstr /I /X /C:"fdf5ac2b87c2f25fb5be3c546db91dde3c989c36ce1f6254bbb59eb9f22bc1ea" >nul || exit /b 1
certutil -hashfile part31.bin SHA256 | findstr /I /X /C:"94a02b74a9b51a89edbef0b029f9ef1775cd15eea90ce86469200716fba0fcc1" >nul || exit /b 1
certutil -hashfile part32.bin SHA256 | findstr /I /X /C:"0aba730c6593df205c354124160543bf5d386437cbef79e07b3f912edaa0120c" >nul || exit /b 1
certutil -hashfile part33.bin SHA256 | findstr /I /X /C:"e530d7302f7f9b0aa10693a403ac4843cbf06bb31068d0cb5815bec96ed6df07" >nul || exit /b 1
certutil -hashfile part34.bin SHA256 | findstr /I /X /C:"551213efe606e8e3c96dcbcb31e104473adb19bba12a1842b236b3aa46dcbaec" >nul || exit /b 1
certutil -hashfile part35.bin SHA256 | findstr /I /X /C:"4fe0580530c92ce2abb5da5d57b0ac46db9b66cfd9b3d4dfbfaed727f4b4e6d4" >nul || exit /b 1
certutil -hashfile part36.bin SHA256 | findstr /I /X /C:"b66d72e97a511d714c19a4b2dc6bfaa7c3d2f599858269999a93113b9990660e" >nul || exit /b 1
certutil -hashfile part37.bin SHA256 | findstr /I /X /C:"bb89430e880f89a421e17aa01a636af461b175c3588e3c784a67876c61a844dc" >nul || exit /b 1
certutil -hashfile part38.bin SHA256 | findstr /I /X /C:"8041910a96bdb730ebab60f84460f9a95b02f04c2615f0501abd26115d54503e" >nul || exit /b 1
certutil -hashfile part39.bin SHA256 | findstr /I /X /C:"e244f711481675e061ecf743eb483ac9dca151a5f924748ab4a1e06502b0ea0e" >nul || exit /b 1
certutil -hashfile part40.bin SHA256 | findstr /I /X /C:"037b97c46521561054098158e17978bee883f7cb27171753f89a930c1162bc13" >nul || exit /b 1
certutil -hashfile part41.bin SHA256 | findstr /I /X /C:"ecf55515923a6eea62344fae0c465aeae46431deab2dd236d0ed7dbca5fcb4c2" >nul || exit /b 1
certutil -hashfile part42.bin SHA256 | findstr /I /X /C:"58b7c812ca2b27880b40dcfe79ddd47be137fe285f1559991eed6331ac909031" >nul || exit /b 1
certutil -hashfile part43.bin SHA256 | findstr /I /X /C:"bd236f4d324f3d87bc3836ad2de99970ecfc7f168c9ab525307ee20c146a87d6" >nul || exit /b 1
certutil -hashfile part44.bin SHA256 | findstr /I /X /C:"132d4fe9b10fe1b6695ee7d79def243a24c2f5d381357dc90827c3fbde14feb5" >nul || exit /b 1
certutil -hashfile part45.bin SHA256 | findstr /I /X /C:"4d9e084d317bd7fa8dc33066c4dd298b5b4acbce5a9d4aec659998c24313cf8d" >nul || exit /b 1
copy /b part00.bin+part01.bin+part02.bin+part03.bin+part04.bin+part05.bin+part06.bin+part07.bin+part08.bin+part09.bin+part10.bin+part11.bin+part12.bin+part13.bin+part14.bin+part15.bin+part16.bin+part17.bin+part18.bin+part19.bin+part20.bin+part21.bin+part22.bin+part23.bin+part24.bin+part25.bin+part26.bin+part27.bin+part28.bin+part29.bin+part30.bin+part31.bin+part32.bin+part33.bin+part34.bin+part35.bin+part36.bin+part37.bin+part38.bin+part39.bin+part40.bin+part41.bin+part42.bin+part43.bin+part44.bin+part45.bin "%D%\release.apk" >nul || exit /b 1
for %%I in ("%D%\release.apk") do if not "%%~zI"=="33762865" exit /b 1
certutil -hashfile "%D%\release.apk" SHA256 | findstr /I /C:"e95042e5ee0157d451b303f3e5f8dbe0d51d63bec1205d513217c34ca39e8676" >nul || exit /b 1
echo NS_APK_OK code=10 version=0.3.5 bytes=33762865 sha256=e95042e5ee0157d451b303f3e5f8dbe0d51d63bec1205d513217c34ca39e8676
echo NS_CI_PROOF 52276691456 signer=ad8cdf74f2adb15c0eb6d9384247a8b02f867cca3fda4627afe5b73a2ef4e16d minSdk=26
set "ADB=%USERPROFILE%\NAXA-ADB\platform-tools\adb.exe"
if not exist "%ADB%" exit /b 1
set "PKG=cm.naxa.naxaservices"
set "SERIAL="
call :device || exit /b 1
echo NS_DEVICE_OK BND-L21 API26 user0
set "BEFORE="
set "BASE="
"%ADB%" -s "%SERIAL%" shell pm list packages --user 0 %PKG% > "%D%\present" 2>nul || exit /b 1
findstr /X /L /C:"package:%PKG%" "%D%\present" >nul || exit /b 1
call :pull || exit /b 1
certutil -hashfile "%D%\base.apk" SHA256 > "%D%\prior" || exit /b 1
findstr /I /C:"f351dd75d8af66e9d93933e8a186bbd225843b140d7d6dada3ac19ee96a6b332" "%D%\prior" >nul && set "BASE=9"
if not defined BASE exit /b 1
echo NS_KNOWN_BASE=%BASE%
call :uid || exit /b 1
set "BEFORE=%APPUID%"
"%ADB%" -s "%SERIAL%" shell pidof %PKG% >"%D%\active" 2>nul
findstr /L /C:"versionCode=9 " "%D%\state" >nul || exit /b 1
findstr /L /C:"versionName=0.3.4" "%D%\state" >nul || exit /b 1
for %%I in ("%D%\active") do if not "%%~zI"=="0" exit /b 1
:install
call :device || exit /b 1
certutil -hashfile "%D%\release.apk" SHA256 | findstr /I /C:"e95042e5ee0157d451b303f3e5f8dbe0d51d63bec1205d513217c34ca39e8676" >nul || exit /b 1
echo NS_INSTALL_BEGIN
"%ADB%" -s "%SERIAL%" install -r --user 0 "%D%\release.apk" >"%D%\result" 2>&1 || goto uncertain
findstr /X /C:"Success" "%D%\result" >nul || goto uncertain
echo NS_INSTALL_SUCCESS
:installed
call :device || exit /b 1
call :pull || exit /b 1
certutil -hashfile "%D%\base.apk" SHA256 | findstr /I /C:"e95042e5ee0157d451b303f3e5f8dbe0d51d63bec1205d513217c34ca39e8676" >nul || exit /b 1
call :uid || exit /b 1
if defined BEFORE if not "%BEFORE%"=="%APPUID%" exit /b 1
if defined BEFORE echo NS_UID_PRESERVED
findstr /L /C:"versionCode=10 " "%D%\state" >nul || exit /b 1
findstr /L /C:"versionName=0.3.5" "%D%\state" >nul || exit /b 1
echo NS_INSTALLED_EXACT sha256=e95042e5ee0157d451b303f3e5f8dbe0d51d63bec1205d513217c34ca39e8676
exit /b 0
:device
"%ADB%" devices >"%D%\devices" 2>nul || exit /b 1
set "COUNT=0"
set "SEEN="
for /f "usebackq skip=1 tokens=1,2" %%A in ("%D%\devices") do (
  set /a COUNT+=1 >nul
  if "%%B"=="device" set "SEEN=%%A"
)
if not "%COUNT%"=="1" exit /b 1
if not defined SEEN exit /b 1
findstr /R /B /C:"[A-Za-z0-9][A-Za-z0-9]*[ 	]device" "%D%\devices" >nul || exit /b 1
if defined SERIAL if not "%SERIAL%"=="%SEEN%" exit /b 1
set "SERIAL=%SEEN%"
"%ADB%" -s "%SERIAL%" shell getprop ro.product.model | findstr /X /L /C:"BND-L21" >nul || exit /b 1
"%ADB%" -s "%SERIAL%" shell getprop ro.build.version.sdk | findstr /X /L /C:"26" >nul || exit /b 1
"%ADB%" -s "%SERIAL%" shell am get-current-user | findstr /X /L /C:"0" >nul || exit /b 1
exit /b 0
:pull
"%ADB%" -s "%SERIAL%" shell pm path %PKG% > "%D%\paths" 2>nul || exit /b 1
set "APKPATH="
set "NUM=0"
for /f "usebackq tokens=1,* delims=:" %%A in ("%D%\paths") do (
  set /a NUM+=1 >nul
  if "%%A"=="package" set "APKPATH=%%B"
)
if not "%NUM%"=="1" exit /b 1
if not defined APKPATH exit /b 1
findstr /R /X /C:"package:/data/app/cm\.naxa\.naxaservices-[a-zA-Z0-9_+=-]*/base\.apk" "%D%\paths" >nul || exit /b 1
if exist "%D%\base.apk" del "%D%\base.apk"
"%ADB%" -s "%SERIAL%" pull "%APKPATH%" "%D%\base.apk" >nul 2>&1 || exit /b 1
exit /b 0
:uid
"%ADB%" -s "%SERIAL%" shell dumpsys package %PKG% >"%D%\state" 2>nul || exit /b 1
set "APPUID="
for /f "tokens=1,* delims==" %%A in ('findstr /C:"userId=" "%D%\state"') do if not defined APPUID set "APPUID=%%B"
if not defined APPUID exit /b 1
exit /b 0
:uncertain
findstr /R /C:"INSTALL_FAILED_[A-Z_]*" "%D%\result" >nul && echo NS_ANDROID_INSTALL_REJECTED
echo NS_INSTALL_UNCERTAIN_CHECK_FIRST
exit /b 1
