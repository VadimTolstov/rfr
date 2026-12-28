$ErrorActionPreference = 'Stop'
$event = [Console]::In.ReadToEnd() | ConvertFrom-Json
$command = [string]$event.tool_input.command

if ($event.hook_event_name -eq 'PreToolUse' -and $event.tool_name -eq 'Bash') {
  $prefix = '(?im)(?:^|[;&|])\s*(?:(?:rtk(?:\.exe)?|"[^"]*rtk\.exe"|''[^'']*rtk\.exe''|[^\s;&|]*rtk\.exe)\s+(?:proxy\s+)?)?'
  $git = 'git(?:\.exe)?\s+(?:(?:-[Cc](?:\s+(?:"[^"]+"|''[^'']+''|\S+)|\S+))\s+)*'
  $deletion = '(?:(?:command\s+|xargs\s+)?(?:/bin/)?(?:rm|rmdir|unlink)|Remove-Item|del|rd)(?:\s|$)|find\s+[^;\r\n|&]*\s-(?:delete\b|exec\s+rm\b)'
  if ($command -match ($prefix + $git + 'push(?:\s|$)')) {
    $reason = 'Git push is forbidden, including git -C and git -c invocations'
  } elseif ($command -match ($prefix + '(?:' + $git + '(?:clean|rm)(?:\s|$)|' + $deletion + ')')) {
    $reason = 'Direct deletion is forbidden, rename authorized files to timestamped backups instead'
  } else {
    exit 0
  }
  [ordered]@{
    hookSpecificOutput = [ordered]@{
      hookEventName = 'PreToolUse'
      permissionDecision = 'deny'
      permissionDecisionReason = $reason
    }
  } | ConvertTo-Json -Compress
  exit 0
}

if ($event.hook_event_name -eq 'PostToolUse' -and $event.tool_name -eq 'apply_patch' -and $command -match '(?im)^\*\*\*\s+(?:(?:Update|Add|Delete) File|Move to):\s+.*\.(?:java|tsx?)\s*$') {
  $root = Split-Path -Parent (Split-Path -Parent $PSScriptRoot)
  $checker = Join-Path $root 'check-code.bat'
  if (-not (Test-Path -LiteralPath $checker)) {
    [Console]::Error.WriteLine('check-code.bat was not found in the project root')
    exit 2
  }
  $preference = $ErrorActionPreference
  $ErrorActionPreference = 'Continue'
  $output = & $env:ComSpec /c "`"$checker`"" 2>&1
  $code = $LASTEXITCODE
  $ErrorActionPreference = $preference
  if ($code -ne 0) {
    [Console]::Error.WriteLine(($output -join [Environment]::NewLine))
    [Console]::Error.WriteLine("check-code.bat failed with exit code $code")
    exit 2
  }
  if ($output.Count -gt 0) {
    [ordered]@{
      hookSpecificOutput = [ordered]@{
        hookEventName = 'PostToolUse'
        additionalContext = $output -join [Environment]::NewLine
      }
    } | ConvertTo-Json -Compress
  }
}

exit 0
