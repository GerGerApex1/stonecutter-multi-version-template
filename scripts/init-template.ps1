<#
.SYNOPSIS
    Initializes this multi-version Kotlin template with your mod's group, ID, display name, and author.
.EXAMPLE
    .\scripts\init-template.ps1 -Group "me.yourname" -ModId "coolmod" -ModName "CoolMod" -Author "YourName"
#>
param(
    [Parameter(Mandatory = $true)]
    [ValidatePattern('^[a-z][a-z0-9_]*(\.[a-z][a-z0-9_]*)*$')]
    [string]$Group,

    [Parameter(Mandatory = $true)]
    [ValidatePattern('^[a-z][a-z0-9_]{1,62}$')]
    [string]$ModId,

    [Parameter(Mandatory = $true)]
    [string]$ModName,

    [string]$Author = "YourName"
)

$ErrorActionPreference = "Stop"
$RepoRoot = Split-Path -Parent $PSScriptRoot

$PropsPath = Join-Path $RepoRoot "gradle.properties"
$PropsLines = Get-Content $PropsPath
$OldGroup = ($PropsLines | Where-Object { $_ -match '^mod\.group=' } | Select-Object -First 1) -replace '^mod\.group=', ''
$OldId    = ($PropsLines | Where-Object { $_ -match '^mod\.id=' }    | Select-Object -First 1) -replace '^mod\.id=', ''

if (-not $OldGroup) { $OldGroup = "com.example" }
if (-not $OldId)    { $OldId    = "modtemplate" }

$OldPkg = "$OldGroup.$OldId"
$NewPkg = "$Group.$ModId"

Write-Host "Initializing Kotlin template: $OldPkg -> $NewPkg ($ModName)" -ForegroundColor Cyan

# 1. Update gradle.properties
$UpdatedProps = $PropsLines | ForEach-Object {
    if ($_ -match '^mod\.id=')      { "mod.id=$ModId" }
    elseif ($_ -match '^mod\.name=')    { "mod.name=$ModName" }
    elseif ($_ -match '^mod\.group=')   { "mod.group=$Group" }
    elseif ($_ -match '^mod\.authors=') { "mod.authors=$Author" }
    else { $_ }
}
Set-Content -Path $PropsPath -Value $UpdatedProps -Encoding UTF8

# 2. Rename resource files (mixins & access wideners)
$ResDir = Join-Path $RepoRoot "modloaders\src\main\resources"
foreach ($Suffix in @(".mixins.json", ".accesswidener", ".official.accesswidener")) {
    $OldFile = Join-Path $ResDir "$OldId$Suffix"
    $NewFile = Join-Path $ResDir "$ModId$Suffix"
    if ((Test-Path $OldFile) -and ($OldFile -ne $NewFile)) {
        Move-Item -Path $OldFile -Destination $NewFile -Force
    }
}

# 3. Move Kotlin & Java (Mixin) package directories and rewrite package/import references
foreach ($Module in @("common", "modloaders")) {
    foreach ($Lang in @("kotlin", "java")) {
        $SrcRoot = Join-Path $RepoRoot "$Module\src\main\$Lang"
        if (-not (Test-Path $SrcRoot)) { continue }

        Get-ChildItem -Path $SrcRoot -Recurse -File | Where-Object { $_.Extension -in @(".kt", ".java") } | ForEach-Object {
            $Content = Get-Content $_.FullName -Raw
            $Content = $Content.Replace($OldPkg, $NewPkg).Replace("${OldId}`$", "${ModId}`$")
            Set-Content -Path $_.FullName -Value $Content -NoNewline -Encoding UTF8
        }

        $OldDir = Join-Path $SrcRoot ($OldPkg -replace '\.', '\')
        $NewDir = Join-Path $SrcRoot ($NewPkg -replace '\.', '\')
        if ((Test-Path $OldDir) -and ($OldDir -ne $NewDir)) {
            $TempDir = Join-Path $RepoRoot ".tmp_pkg_move_${Module}_${Lang}"
            if (Test-Path $TempDir) { Remove-Item $TempDir -Recurse -Force }
            Move-Item -Path $OldDir -Destination $TempDir
            New-Item -ItemType Directory -Force (Split-Path -Parent $NewDir) | Out-Null
            Move-Item -Path $TempDir -Destination $NewDir
        }
    }
}

Write-Host "Template initialized successfully! Run './gradlew build' to verify." -ForegroundColor Green
