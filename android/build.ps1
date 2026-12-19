param(
    [int]$VersionCode = 1,
    [string]$VersionName = "0.1.0",
    [string]$Out = "",
    [string]$Notes = "Ctomall AI 首个 Android 预览版：设计原型内置、GitHub 在线一键升级。"
)

# Ctomall AI · Android preview APK builder (aapt2 + javac + d8 + apksigner).
# No Gradle / AndroidX needed. Uses only the local Android SDK + JDK.
$ErrorActionPreference = 'Stop'

$root       = Split-Path -Parent $MyInvocation.MyCommand.Path
$repo       = Split-Path -Parent $root
$sdk        = if ($env:ANDROID_HOME) { $env:ANDROID_HOME } else { 'E:\dev\android-sdk' }
$bt         = Join-Path $sdk 'build-tools\36.0.0'
$androidJar = Join-Path $sdk 'platforms\android-36\android.jar'
$jdk        = if ($env:JAVA_HOME) { $env:JAVA_HOME } else { 'E:\dev\jdk17\jdk-17.0.21+9' }
$java       = Join-Path $jdk 'bin\java.exe'
$javac      = Join-Path $jdk 'bin\javac.exe'
$keytool    = Join-Path $jdk 'bin\keytool.exe'

foreach ($tool in @(
    $java, $javac, $keytool,
    (Join-Path $bt 'aapt2.exe'), (Join-Path $bt 'zipalign.exe'),
    (Join-Path $bt 'lib\apksigner.jar'), (Join-Path $bt 'lib\d8.jar'), $androidJar
)) { if (-not (Test-Path $tool)) { throw "missing tool: $tool" } }

if (-not $Out) { $Out = Join-Path $repo "release\CtomallAI-v$VersionName.apk" }
$build = Join-Path $root 'build'
if (Test-Path $build) { Remove-Item -LiteralPath $build -Recurse -Force }
New-Item -ItemType Directory -Force -Path $build, "$build\gen", "$build\classes", "$build\dex" | Out-Null

Write-Host "== Ctomall AI $VersionName ($VersionCode) =="

# ---------------------------------------------------------------- web assets
$assets = Join-Path $root 'assets'
$www    = Join-Path $assets 'www'
if (Test-Path $www) { Remove-Item -LiteralPath $www -Recurse -Force }
New-Item -ItemType Directory -Force -Path "$www\assets\fonts" | Out-Null
Copy-Item (Join-Path $repo 'index.html') "$www\index.html" -Force
foreach ($name in @('app.js', 'data.js', 'styles.css', 'app-icon.svg')) {
    Copy-Item (Join-Path $repo "assets\$name") "$www\assets\$name" -Force
}
foreach ($font in @('ctomall-sans-sc.woff2', 'geist-latin.woff2', 'geist-mono-latin.woff2')) {
    Copy-Item (Join-Path $repo "assets\fonts\$font") "$www\assets\fonts\$font" -Force
}
Write-Host 'copied H5 prototype into assets/www'

# ---------------------------------------------------------------- manifest version
$manifestPath = Join-Path $root 'AndroidManifest.xml'
$manifest = [IO.File]::ReadAllText($manifestPath, [Text.Encoding]::UTF8)
$manifest = [regex]::Replace($manifest, 'android:versionCode="\d+"', ('android:versionCode="{0}"' -f $VersionCode))
$manifest = [regex]::Replace($manifest, 'android:versionName="[^"]*"', ('android:versionName="{0}"' -f $VersionName))
[IO.File]::WriteAllText($manifestPath, $manifest, (New-Object System.Text.UTF8Encoding($false)))
Write-Host "version: $VersionName ($VersionCode)"

# ---------------------------------------------------------------- resources + R
& (Join-Path $bt 'aapt2.exe') compile --dir (Join-Path $root 'res') -o "$build\res.zip"
if ($LASTEXITCODE -ne 0) { throw 'aapt2 compile failed' }
& (Join-Path $bt 'aapt2.exe') link `
    -o "$build\base.apk" `
    -I $androidJar `
    --manifest $manifestPath `
    --java "$build\gen" `
    -A $assets `
    --auto-add-overlay `
    --min-sdk-version 26 `
    --target-sdk-version 35 `
    --version-code $VersionCode `
    --version-name $VersionName `
    "$build\res.zip"
if ($LASTEXITCODE -ne 0) { throw 'aapt2 link failed' }


# ---------------------------------------------------------------- Java
$sources = @(Get-ChildItem (Join-Path $root 'java') -Recurse -Filter *.java | ForEach-Object { $_.FullName })
$rJava = "$build\gen\com\ctomall\ai\R.java"
if (-not (Test-Path $rJava)) { throw "R.java not generated at $rJava" }
$sources += $rJava
& $javac --release 17 -encoding UTF-8 -nowarn -classpath $androidJar -d "$build\classes" @sources
if ($LASTEXITCODE -ne 0) { throw 'javac failed' }

# ---------------------------------------------------------------- dex
$classes = @(Get-ChildItem "$build\classes" -Recurse -Filter *.class | ForEach-Object { $_.FullName })
& $java -cp "$bt\lib\d8.jar" com.android.tools.r8.D8 --release --min-api 26 --lib $androidJar --output "$build\dex" @classes
if ($LASTEXITCODE -ne 0) { throw 'd8 failed' }

# ---------------------------------------------------------------- package
Add-Type -AssemblyName System.IO.Compression.FileSystem
$zip = [System.IO.Compression.ZipFile]::Open("$build\base.apk", 'Update')
[System.IO.Compression.ZipFileExtensions]::CreateEntryFromFile(
    $zip, "$build\dex\classes.dex", 'classes.dex',
    [System.IO.Compression.CompressionLevel]::Optimal) | Out-Null
$jniDir = Join-Path $root 'jniLibs'
if (Test-Path $jniDir) {
    Get-ChildItem $jniDir -Recurse -Filter *.so | ForEach-Object {
        $entry = 'lib/{0}/{1}' -f $_.Directory.Name, $_.Name
        [System.IO.Compression.ZipFileExtensions]::CreateEntryFromFile(
            $zip, $_.FullName, $entry,
            [System.IO.Compression.CompressionLevel]::Optimal) | Out-Null
        Write-Host "packed $entry ($([math]::Round($_.Length / 1KB)) KB)"
    }
}
$zip.Dispose()

# Normalise aapt2's Windows backslash asset paths in place (byte length unchanged),
# then zipalign again. This keeps resources.arsc stored uncompressed as Android requires.
& node (Join-Path $repo 'tools\fix-zip-paths.mjs') "$build\base.apk"
if ($LASTEXITCODE -ne 0) { throw 'fix zip paths failed' }

& (Join-Path $bt 'zipalign.exe') -f -p 4 "$build\base.apk" "$build\aligned.apk"
if ($LASTEXITCODE -ne 0) { throw 'zipalign failed' }

# ---------------------------------------------------------------- signing
$signingDir = Join-Path $root 'signing'
$propsPath = Join-Path $signingDir 'keystore.properties'
if (-not (Test-Path $propsPath)) {
    New-Item -ItemType Directory -Force -Path $signingDir | Out-Null
    $rng = [System.Security.Cryptography.RandomNumberGenerator]::Create()
    $bytes = New-Object byte[] 24
    $rng.GetBytes($bytes)
    $rng.Dispose()
    $password = (($bytes | ForEach-Object { $_.ToString('x2') }) -join '')
    $ks = Join-Path $signingDir 'ctomall-ai-release.jks'
    & $keytool -genkeypair -v `
        -keystore $ks `
        -storepass $password `
        -alias ctomall-ai `
        -keypass $password `
        -keyalg RSA `
        -keysize 3072 `
        -validity 10000 `
        -dname 'CN=Ctomall AI, OU=Ctomall, O=Ctomall, C=CN' | Out-Null
    if ($LASTEXITCODE -ne 0) { throw 'keytool failed' }
    $props = @(
        'keystoreFile=ctomall-ai-release.jks'
        "storePassword=$password"
        'keyAlias=ctomall-ai'
        "keyPassword=$password"
    ) -join "`n"
    [IO.File]::WriteAllText($propsPath, $props, (New-Object System.Text.UTF8Encoding($false)))
    Write-Host 'generated new release signing key (android/signing, gitignored)'
}
$props = @{}
foreach ($line in Get-Content $propsPath) {
    if ($line -match '^\s*([^=]+)=(.*)$') { $props[$Matches[1].Trim()] = $Matches[2].Trim() }
}
$ksPath = Join-Path $signingDir $props['keystoreFile']
$storePass = $props['storePassword']
$alias = $props['keyAlias']
$keyPass = $props['keyPassword']
$outDir = Split-Path -Parent $Out
if (-not (Test-Path $outDir)) { New-Item -ItemType Directory -Force -Path $outDir | Out-Null }
& $java -jar "$bt\lib\apksigner.jar" sign `
    --ks $ksPath `
    --ks-key-alias $alias `
    --ks-pass "pass:$storePass" `
    --key-pass "pass:$keyPass" `
    --min-sdk-version 26 `
    --out $Out `
    "$build\aligned.apk"
if ($LASTEXITCODE -ne 0) { throw 'apksigner sign failed' }
$verifyOut = & $java -jar "$bt\lib\apksigner.jar" verify --verbose --print-certs $Out 2>&1
if ($LASTEXITCODE -ne 0) { $verifyOut | Write-Host; throw 'apksigner verify failed' }
$verifyOut | Select-Object -First 14 | ForEach-Object { Write-Host $_ }

$sha = (Get-FileHash $Out -Algorithm SHA256).Hash.ToLower()
$size = (Get-Item $Out).Length
[ordered]@{
    versionCode = $VersionCode
    versionName = $VersionName
    size        = $size
    sha256      = $sha
    path        = $Out
    builtAt     = (Get-Date).ToString('o')
    notes       = $Notes
} | ConvertTo-Json | Set-Content -Path "$build\last-build.json" -Encoding UTF8
Write-Host ""
Write-Host "APK: $Out"
Write-Host "size: $([math]::Round($size / 1KB, 1)) KB"
Write-Host "sha256: $sha"
