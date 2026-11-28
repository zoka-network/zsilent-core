# ZSilent: did Windows Defender stop XMRig? Reads Defender only; it never
# changes it. Prints one JSON line with the latest detection of an xmrig.exe in
# the last $hours hours (as a stopped process or as a removed file), or nothing.
# XMRig is recognised by its file name, never by the threat's name.
[Console]::OutputEncoding = [Text.Encoding]::UTF8
$ErrorActionPreference = 'Stop'
if (-not $hours) { $hours = 6 }
$since = (Get-Date).AddHours(-$hours)
$hit = Get-MpThreatDetection | Where-Object {
    $_.InitialDetectionTime -ge $since -and (
        $_.ProcessName -match '(?i)\\xmrig\.exe$' -or ((@($_.Resources) -join ';') -match '(?i)\\xmrig\.exe'))
} | Sort-Object InitialDetectionTime | Select-Object -Last 1
if (-not $hit) { return }
if ($hit.ProcessName -match '(?i)\\xmrig\.exe$') {
    $path = $hit.ProcessName
} else {
    $path = (@($hit.Resources) | Where-Object { $_ -match '(?i)\\xmrig\.exe' } | Select-Object -First 1) -replace '^file:_', ''
}
$name = ''
try { $name = (Get-MpThreat | Where-Object { $_.ThreatID -eq $hit.ThreatID } | Select-Object -First 1).ThreatName } catch { }
$allowed = $false
try {
    $preferences = Get-MpPreference
    $ids = @($preferences.ThreatIDDefaultAction_Ids)
    $actions = @($preferences.ThreatIDDefaultAction_Actions)
    for ($i = 0; $i -lt $ids.Count; $i++) {
        if ([int64]$ids[$i] -eq [int64]$hit.ThreatID -and $i -lt $actions.Count -and [int]$actions[$i] -eq 6) { $allowed = $true }
    }
} catch { }
[pscustomobject]@{
    threatId = [int64]$hit.ThreatID
    name = [string]$name
    epochSeconds = ([DateTimeOffset]$hit.InitialDetectionTime).ToUnixTimeSeconds()
    path = [string]$path
    allowed = $allowed
} | ConvertTo-Json -Compress
