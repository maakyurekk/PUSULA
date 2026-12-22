$ErrorActionPreference = "Stop"
Set-Location (Join-Path $PSScriptRoot "..")
if ($env:OS -ne 'Windows_NT') { throw "Bu betik Windows x64 icindir." }
function Invoke-Checked([scriptblock]$Command) {
    & $Command
    if ($LASTEXITCODE -ne 0) { throw "Komut basarisiz: $LASTEXITCODE" }
}
Invoke-Checked { mvn -B clean package dependency:copy-dependencies "-DoutputDirectory=target/dependencies" }
$cp = "target/classes;target/dependencies/*"
Invoke-Checked { javac -encoding UTF-8 -cp $cp -d target/test-demo scripts/SunumTest.java }
Invoke-Checked { java -cp "target/test-demo;$cp" SunumTest }
New-Item -Type Directory -Force target/jpackage-input,release | Out-Null
Copy-Item target/pusula-1.1.0.jar target/jpackage-input/
Copy-Item target/dependencies/*.jar target/jpackage-input/
$argsCommon = @('--name','PUSULA','--app-version','1.1.0','--vendor','Muhammed Akyurek','--input','target/jpackage-input','--main-jar','pusula-1.1.0.jar','--main-class','com.pusula.Launcher','--java-options','-Dpusula.mode=demo','--add-modules','java.se,jdk.crypto.ec,jdk.unsupported','--dest','release')
Invoke-Checked { jpackage --type app-image @argsCommon }
Compress-Archive -Path release/PUSULA -DestinationPath release/PUSULA-Windows-x64.zip -Force
Invoke-Checked { jpackage --type exe @argsCommon --win-per-user-install --win-menu --win-shortcut --install-dir PUSULA }
