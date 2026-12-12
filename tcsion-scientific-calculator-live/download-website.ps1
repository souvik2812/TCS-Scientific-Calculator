<#
.SYNOPSIS
    Downloads a public static web page and its linked CSS, JS, and image assets
    into a local folder while preserving relative paths.

.EXAMPLE
    .\download-website.ps1 -Url "https://www.tcsion.com/OnlineAssessment/ScientificCalculator/Calculator.html" -OutDir ".\site-copy"
#>
param(
    [Parameter(Mandatory = $true)]
    [string]$Url,

    [string]$OutDir = ".\downloaded-site",

    [switch]$IncludeExternal
)

$ErrorActionPreference = "Stop"
$baseUri = [System.Uri]$Url
$outRoot = [System.IO.Path]::GetFullPath($OutDir)
New-Item -ItemType Directory -Force -Path $outRoot | Out-Null

# Compute base directory path on the server so local paths mirror the URL layout
$basePathDir = $baseUri.AbsolutePath
if (-not $basePathDir.EndsWith("/")) {
    $idx = $basePathDir.LastIndexOf("/")
    $basePathDir = if ($idx -ge 0) { $basePathDir.Substring(0, $idx + 1) } else { "/" }
}

$downloaded = [System.Collections.Generic.HashSet[string]]::new([System.StringComparer]::OrdinalIgnoreCase)

function Resolve-LocalPath {
    param([System.Uri]$TargetUri)

    $relPath = $TargetUri.AbsolutePath
    if ($TargetUri.Authority -eq $baseUri.Authority -and $relPath.StartsWith($basePathDir, [System.StringComparison]::OrdinalIgnoreCase)) {
        $relPath = $relPath.Substring($basePathDir.Length)
    } elseif ($TargetUri.Authority -ne $baseUri.Authority) {
        $relPath = "external/" + $TargetUri.Host + $relPath
    }

    $relPath = $relPath.TrimStart('/')
    if ([string]::IsNullOrWhiteSpace($relPath) -or $relPath.EndsWith('/')) {
        $relPath += "index.html"
    }
    $candidate = [System.IO.Path]::GetFullPath((Join-Path $outRoot ($relPath -replace '/', '\')))
    $rootPrefix = $outRoot.TrimEnd('\') + '\'
    if (-not $candidate.StartsWith($rootPrefix, [System.StringComparison]::OrdinalIgnoreCase)) {
        throw "Resolved path escaped output directory: $candidate"
    }
    return $candidate
}

function Save-Asset {
    param([System.Uri]$TargetUri)

    $cleanUri = [System.Uri]($TargetUri.GetLeftPart([System.UriPartial]::Path))
    if ($cleanUri.Scheme -notin @("http", "https")) { return $null }
    if (-not $IncludeExternal -and $cleanUri.Authority -ne $baseUri.Authority) { return $null }
    if (-not $downloaded.Add($cleanUri.AbsoluteUri)) { return (Resolve-LocalPath $cleanUri) }

    $localPath = Resolve-LocalPath $cleanUri
    $parentDir = Split-Path $localPath -Parent
    if (-not (Test-Path $parentDir)) { New-Item -ItemType Directory -Force -Path $parentDir | Out-Null }

    Write-Host "Downloading $($cleanUri.AbsoluteUri) -> $localPath"
    Invoke-WebRequest -Uri $cleanUri.AbsoluteUri -OutFile $localPath -UseBasicParsing -TimeoutSec 20
    return $localPath
}

function Extract-Refs {
    param([string]$Text, [string]$Pattern)
    $list = @()
    foreach ($m in [regex]::Matches($Text, $Pattern, [System.Text.RegularExpressions.RegexOptions]::IgnoreCase)) {
        $raw = $m.Groups[1].Value.Trim(" `t`r`n`"'")
        if ([string]::IsNullOrWhiteSpace($raw)) { continue }
        if ($raw -match '^(#|data:|javascript:|mailto:|tel:|about:)') { continue }
        $list += $raw
    }
    return $list
}

# 1. Download main HTML entry page
$entryPath = Save-Asset -TargetUri $baseUri
$html = [System.IO.File]::ReadAllText($entryPath)

# 2. Extract HTML asset references (src, href, poster, srcset first entries)
$htmlRefs = @()
$htmlRefs += Extract-Refs -Text $html -Pattern '<(?:script|img|source|video|audio|iframe|embed)\b[^>]*?\bsrc\s*=\s*["'']?([^"''\s>]+)'
$htmlRefs += Extract-Refs -Text $html -Pattern '<link\b[^>]*?\bhref\s*=\s*["'']?([^"''\s>]+)'
$htmlRefs += Extract-Refs -Text $html -Pattern 'url\(\s*([^)]+?)\s*\)'

$cssFiles = @()
foreach ($ref in ($htmlRefs | Sort-Object -Unique)) {
    try {
        $resolved = [System.Uri]::new($baseUri, $ref)
        $saved = Save-Asset -TargetUri $resolved
        if ($saved -and $saved.EndsWith(".css", [System.StringComparison]::OrdinalIgnoreCase)) {
            $cssFiles += [pscustomobject]@{ Uri = $resolved; Path = $saved }
        }
    } catch {
        Write-Warning "Skipped invalid reference '$ref': $($_.Exception.Message)"
    }
}

# 3. Extract URL(...) and @import assets referenced inside downloaded CSS files
foreach ($css in $cssFiles) {
    $cssText = [System.IO.File]::ReadAllText($css.Path)
    $cssRefs = @()
    $cssRefs += Extract-Refs -Text $cssText -Pattern 'url\(\s*([^)]+?)\s*\)'
    $cssRefs += Extract-Refs -Text $cssText -Pattern '@import\s+["'']([^"'']+)["'']'

    foreach ($ref in ($cssRefs | Sort-Object -Unique)) {
        try {
            $resolved = [System.Uri]::new($css.Uri, $ref)
            [void](Save-Asset -TargetUri $resolved)
        } catch {
            Write-Warning "Skipped CSS asset '$ref': $($_.Exception.Message)"
        }
    }
}

Write-Host "`nDone! Downloaded $($downloaded.Count) files into: $outRoot"
