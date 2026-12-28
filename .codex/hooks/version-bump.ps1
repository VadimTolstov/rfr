$ErrorActionPreference = 'Stop'
$root = Split-Path -Parent (Split-Path -Parent $PSScriptRoot)
$event = [Console]::In.ReadToEnd() | ConvertFrom-Json
if ($event.hook_event_name -ne 'Stop') {
  '{}'
  exit 0
}

function Read-ModuleVersion([string]$path, [string]$content) {
  if ($path.EndsWith('.json')) {
    $number = ($content | ConvertFrom-Json).version
  } elseif ($content -match '(?m)^version\s*=\s*[''"]([^''"]+)[''"]') {
    $number = $Matches[1]
  } else {
    throw "Missing version in $path"
  }
  if ($number -notmatch '^\d+\.\d+\.\d+$') {
    throw "Expected X.Y.Z in $path"
  }
  return [version]$number
}

try {
  $main = git -C $root symbolic-ref --quiet --short refs/remotes/origin/HEAD
  if ($LASTEXITCODE -ne 0) {
    $main = 'master'
  }
  $base = git -C $root merge-base HEAD $main
  if ($LASTEXITCODE -ne 0 -or !$base) {
    throw "Cannot find the merge base with $main"
  }
  $problems = foreach ($path in 'rfr-gql-client/package.json', 'rfr-api/build.gradle', 'rfr-auth/build.gradle') {
    $module = $path.Split('/')[0]
    git -C $root diff --quiet $base -- $module
    if ($LASTEXITCODE -gt 1) {
      throw "Cannot compare $module with $main"
    }
    if ($LASTEXITCODE -eq 0) {
      $files = git -C $root ls-files --others --exclude-standard -- $module
      if ($LASTEXITCODE -ne 0) {
        throw "Cannot list untracked files in $module"
      }
      if (!$files) {
        continue
      }
    }
    $source = git -C $root show "$($base):$path"
    if ($LASTEXITCODE -ne 0) {
      throw "Cannot read $path at $base"
    }
    $before = Read-ModuleVersion $path ($source -join [Environment]::NewLine)
    $after = Read-ModuleVersion $path (Get-Content -LiteralPath (Join-Path $root $path) -Raw -Encoding UTF8)
    if ($after.Major -ne $before.Major -or $after.Minor -le $before.Minor) {
      "$path ($after) requires $($before.Major).$($before.Minor + 1).0 or a later minor in the same major"
    }
  }
  if (!$problems) {
    '{}'
    exit 0
  }
  $reason = "Module version check against $($base.Substring(0, 8)): " + ($problems -join '; ')
} catch {
  $reason = "Module version check failed: $($_.Exception.Message)"
}

# A second Stop must let the agent report missing permissions or an unresolved check.
if ($event.stop_hook_active) {
  @{ systemMessage = $reason } | ConvertTo-Json -Compress
} else {
  @{
    decision = 'block'
    reason = "$reason. Correct only authorized changes within this task, otherwise report the issue. Never edit unrelated files."
  } | ConvertTo-Json -Compress
}
