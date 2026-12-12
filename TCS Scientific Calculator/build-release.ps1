$ErrorActionPreference = "Stop"
$Root = Split-Path -Parent $MyInvocation.MyCommand.Path
Set-Location $Root

$Version = "1.0.1"
$Rid = "win-x64"

$StageDir         = Join-Path $Root "obj\dist-staging"
$PublishNormalDir = Join-Path $StageDir "publish-normal"
$PublishAotDir    = Join-Path $StageDir "publish-aot"
$DistDir          = Join-Path $Root "dist"

$PortableExeOut   = Join-Path $DistDir "TCS-Scientific-Calculator-Portable-$Version-$Rid.exe"
$MsiOut           = Join-Path $DistDir "TCS-Scientific-Calculator-$Version-$Rid.msi"
$SetupExeOut      = Join-Path $DistDir "TCS-Scientific-Calculator-Setup-$Version-$Rid.exe"

Write-Host "1. Running engine unit tests..."
dotnet run --project Tests\EngineTests.csproj
if ($LASTEXITCODE -ne 0) { throw "Tests failed" }

Write-Host "2. Cleaning dist\ to keep only the 3 release files + download.html..."
New-Item -ItemType Directory -Force -Path $DistDir, $StageDir | Out-Null
Get-ChildItem $DistDir | Where-Object { $_.Name -ne "download.html" } | Remove-Item -Recurse -Force

Write-Host "3. Publishing Standard payload for MSI/Setup (AlwaysOnTop optional via wizard)..."
dotnet publish TCSScientificCalculator.csproj `
  -c Release `
  -r $Rid `
  --self-contained true `
  -p:EnableAlwaysOnTop=false `
  -p:PublishSingleFile=true `
  -p:IncludeNativeLibrariesForSelfExtract=true `
  -p:DebugType=None `
  -p:DebugSymbols=false `
  -o $PublishNormalDir
if ($LASTEXITCODE -ne 0) { throw "dotnet publish normal failed" }

Write-Host "4. Publishing Portable EXE (Always on Top enabled, clean TCS UI)..."
dotnet publish TCSScientificCalculator.csproj `
  -c Release `
  -r $Rid `
  --self-contained true `
  -p:EnableAlwaysOnTop=true `
  -p:PublishSingleFile=true `
  -p:IncludeNativeLibrariesForSelfExtract=true `
  -p:DebugType=None `
  -p:DebugSymbols=false `
  -o $PublishAotDir
if ($LASTEXITCODE -ne 0) { throw "dotnet publish portable failed" }
Copy-Item (Join-Path $PublishAotDir "TCSScientificCalculator.exe") $PortableExeOut -Force

$WixCmd = Get-Command wix -ErrorAction SilentlyContinue
if (-not $WixCmd) {
    throw "WiX CLI ('wix') not found. Install with: dotnet tool install --global wix"
}

Write-Host "5. Building Windows Installer (.msi) with interactive shortcut & Always-on-Top checkboxes..."
wix build `
  (Join-Path $Root "installer\Package.wxs") `
  (Join-Path $Root "installer\OptionsUI.wxs") `
  -ext WixToolset.UI.wixext/5.0.2 `
  -d DefaultAlwaysOnTop=0 `
  -d ExeSource="obj\dist-staging\publish-normal\TCSScientificCalculator.exe" `
  -pdb (Join-Path $StageDir "msi.wixpdb") `
  -arch x64 -o $MsiOut
if ($LASTEXITCODE -ne 0) { throw "wix msi build failed" }

Write-Host "6. Building Setup Installer (.exe) with WiX Burn..."
wix build (Join-Path $Root "installer\Bundle.wxs") `
  -ext WixToolset.BootstrapperApplications.wixext/5.0.2 `
  -d BundleMsiSource="dist\TCS-Scientific-Calculator-$Version-$Rid.msi" `
  -d BundleUpgradeCode="E9B6B932-4C7D-4E58-9C12-7B3A9D6E3091" `
  -pdb (Join-Path $StageDir "setup.wixpdb") `
  -arch x64 -o $SetupExeOut
if ($LASTEXITCODE -ne 0) { throw "wix bundle build failed" }

Write-Host ""
Write-Host "Build complete! dist\ contents:"
Get-ChildItem $DistDir | Format-Table Name, @{Label="Size (MB)"; Expression={[math]::Round($_.Length / 1MB, 2)}}, FullName -AutoSize
