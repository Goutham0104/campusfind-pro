$loginBody = '{"username":"alexj","password":"password123"}'
$login = Invoke-RestMethod -Uri "http://localhost:8080/api/auth/login" -Method Post -ContentType "application/json" -Body $loginBody
Write-Host ">>> Logged in successfully as: $($login.fullName) ($($login.role))"

$token = $login.token
$authHeaders = @{
    "Authorization" = "Bearer $token"
}

# 1. Test smart matches for Item 1 (Macbook)
Write-Host "`n>>> Testing Smart Matching for Item 1 (MacBook):"
$matches = Invoke-RestMethod -Uri "http://localhost:8080/api/items/1/matches" -Method Get
foreach ($m in $matches) {
    Write-Host "   Matched: '$($m.item.title)' | Score: $($m.matchScore)% | Reason: $($m.matchReason)"
}

# 2. Test claims submission on Found Item 2
Write-Host "`n>>> Submitting Claim for Item 2:"
$claimBody = @{
    itemId = 2
    proofDescription = "I can confirm this is my MacBook Air. Password starts with 'Alex' and the bottom case has serial C02G901. Has an Apple sticker inside box."
}
# Send multipart claim
Add-Type -AssemblyName System.Net.Http
$client = [System.Net.Http.HttpClient]::new()
$client.DefaultRequestHeaders.Add("Authorization", "Bearer $token")
$content = [System.Net.Http.MultipartFormDataContent]::new()
$content.Add([System.Net.Http.StringContent]::new("2"), "itemId")
$content.Add([System.Net.Http.StringContent]::new("Serial C02G901 - Space grey with GitHub Octocat sticker on top left"), "proofDescription")

$claimRes = $client.PostAsync("http://localhost:8080/api/claims", $content).Result
$claimJson = $claimRes.Content.ReadAsStringAsync().Result
Write-Host "   Claim Result: $claimJson"

# 3. Test Admin Stats and Permissions
Write-Host "`n>>> Testing Admin Authentication & Analytics:"
$adminLoginBody = '{"username":"admin","password":"admin123"}'
$adminLogin = Invoke-RestMethod -Uri "http://localhost:8080/api/auth/login" -Method Post -ContentType "application/json" -Body $adminLoginBody
$adminHeaders = @{ "Authorization" = "Bearer $($adminLogin.token)" }

$stats = Invoke-RestMethod -Uri "http://localhost:8080/api/admin/stats" -Method Get -Headers $adminHeaders
Write-Host "   Admin Stats: Total Items: $($stats.totalItems), Lost: $($stats.totalLost), Found: $($stats.totalFound), Claims: $($stats.pendingClaims), Users: $($stats.totalUsers)"

# 4. Verify Student cannot access Admin API (403 Forbidden check)
Write-Host "`n>>> Testing Role Protection (Student accessing Admin API):"
try {
    Invoke-RestMethod -Uri "http://localhost:8080/api/admin/stats" -Method Get -Headers $authHeaders
    Write-Host "   FAIL: Unauthorized student accessed admin stats!"
} catch {
    Write-Host "   SUCCESS: Security rejected access with: $($_.Exception.Message)"
}
