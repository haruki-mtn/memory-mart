$thumbnailDirectory = Join-Path $PSScriptRoot '../app/src/main/res/drawable-nodpi'
$expectedNames = @(
    1..20 | ForEach-Object { 'thumb_mm_{0:D4}' -f $_ }
    1..16 | ForEach-Object { 'thumb_user_{0:D2}' -f $_ }
    1..2 | ForEach-Object { 'thumb_my_{0:D2}' -f $_ }
)

$filesByName = @{}
if (Test-Path -LiteralPath $thumbnailDirectory -PathType Container) {
    Get-ChildItem -LiteralPath $thumbnailDirectory -File -Filter 'thumb_*' -ErrorAction Stop |
        Group-Object -Property BaseName |
        ForEach-Object { $filesByName[$_.Name] = $_.Group }
}

$presentCount = 0
foreach ($name in $expectedNames) {
    $files = $filesByName[$name]
    if ($files.Count -gt 1) {
        Write-Warning ("同名のファイルがあります ({0}): {1}" -f $name, ($files.Name -join ', '))
    }

    if ($files.Name -ccontains "$name.jpg") {
        $presentCount++
        Write-Output "$name  あり"
    } else {
        Write-Output "$name  なし"
    }
}

Write-Output "あり $presentCount／$($expectedNames.Count)"
