$failed = $false
function Check($name, $ok) {
  if ($ok) { Write-Host "PASS  $name" -ForegroundColor Green }
  else     { Write-Host "FAIL  $name" -ForegroundColor Red; $script:failed = $true }
}
function Code($method, $url, $body) {
  try { [int](Invoke-WebRequest -Method $method -Uri $url -ContentType 'application/json' -Body $body -UseBasicParsing).StatusCode }
  catch { [int]$_.Exception.Response.StatusCode }
}
$json = 'application/json'

$u = Invoke-RestMethod -Method Post -Uri http://localhost:8081/api/users -ContentType $json -Body "{`"name`":`"Smoke`",`"email`":`"s$(Get-Random)@example.com`"}"
Check "user created" ($null -ne $u.id)

$t = Invoke-RestMethod -Method Post -Uri http://localhost:8082/api/tasks -ContentType $json -Body "{`"userId`":`"$($u.id)`",`"title`":`"Smoke task`"}"
Check "task created with status TODO" ($t.status -eq 'TODO')

Check "unknown user rejected (404)" ((Code Post http://localhost:8082/api/tasks "{`"userId`":`"$([guid]::NewGuid())`",`"title`":`"x`"}") -eq 404)
Check "blank title rejected (400)"  ((Code Post http://localhost:8082/api/tasks "{`"userId`":`"$($u.id)`",`"title`":`"`"}") -eq 400)

$done = Invoke-RestMethod -Method Patch -Uri "http://localhost:8082/api/tasks/$($t.id)/status" -ContentType $json -Body '{"status":"COMPLETED"}'
Check "task completed" ($done.status -eq 'COMPLETED')

Start-Sleep -Seconds 3
$n = @(Invoke-RestMethod "http://localhost:8083/api/notifications/user/$($u.id)" | ForEach-Object { $_ })
Check "2 notifications generated" ($n.Count -eq 2)
Check "has TASK_CREATED and TASK_COMPLETED" (($n.eventType -contains 'TASK_CREATED') -and ($n.eventType -contains 'TASK_COMPLETED'))

$read = Invoke-RestMethod -Method Patch -Uri "http://localhost:8083/api/notifications/$($n[0].id)/read"
Check "notification marked read" ($read.isRead -eq $true)

foreach ($p in 8081, 8082, 8083) {
  Check "swagger docs on $p" ((Code Get "http://localhost:$p/v3/api-docs" $null) -eq 200)
}

if ($failed) { Write-Host "`nSOME CHECKS FAILED" -ForegroundColor Red; exit 1 }
else { Write-Host "`nALL CHECKS PASSED" -ForegroundColor Green }