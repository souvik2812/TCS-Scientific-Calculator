$ErrorActionPreference = "Stop"
$Root = Split-Path -Parent $MyInvocation.MyCommand.Path
Set-Location $Root

$Version = "1.0.1"
$Rid = "win-x64"
$PublishDir = Join-Path $Root "dist\publish-$Rid"
$PortableExeOut = Join-Path $Root "dist\ScientificCalculator-Portable-$Version-$Rid.exe"
$SetupExeOut = Join-Path $Root "dist\ScientificCalculator-Setup-$Version-$Rid.exe"
$MsiOut = Join-Path $Root "dist\ScientificCalculator-$Version-$Rid.msi"
$LegacyExe = Join-Path $Root "dist\ScientificCalculator-$Version-$Rid.exe"

Write-Host "1. Running engine unit tests..."
dotnet run --project Tests\EngineTests.csproj
if ($LASTEXITCODE -ne 0) { throw "Tests failed" }

Write-Host "2. Publishing standalone single-file EXE..."
dotnet publish ScientificCalculator.csproj `
  -c Release `
  -r $Rid `
  --self-contained true `
  -p:PublishSingleFile=true `
  -p:IncludeNativeLibrariesForSelfExtract=true `
  -p:DebugType=None `
  -p:DebugSymbols=false `
  -o $PublishDir
if ($LASTEXITCODE -ne 0) { throw "dotnet publish failed" }

Copy-Item (Join-Path $PublishDir "ScientificCalculator.exe") $PortableExeOut -Force
if (Test-Path $LegacyExe) {
    Remove-Item $LegacyExe -Force
}

Write-Host "3. Building Windows Installer (.msi) with WiX..."
$WixCmd = Get-Command wix -ErrorAction SilentlyContinue
if (-not $WixCmd) {
    throw "WiX CLI ('wix') not found. Install with: dotnet tool install --global wix"
}
wix build (Join-Path $Root "installer\Package.wxs") -arch x64 -o $MsiOut
if ($LASTEXITCODE -ne 0) { throw "wix msi build failed" }

Write-Host "4. Building Windows Setup Installer (.exe) with WiX Burn..."
wix build (Join-Path $Root "installer\Bundle.wxs") `
  -ext WixToolset.BootstrapperApplications.wixext/5.0.2 `
  -arch x64 `
  -o $SetupExeOut
if ($LASTEXITCODE -ne 0) { throw "wix bundle build failed" }

Write-Host ""
Write-Host "Build complete! Artifacts ready for download:"
Get-Item $SetupExeOut, $MsiOut, $PortableExeOut | Format-Table Name, @{Label="Size (MB)"; Expression={[math]::Round($_.Length / 1MB, 2)}}, FullName -AutoSize
