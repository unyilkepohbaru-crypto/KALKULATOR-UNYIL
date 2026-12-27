# UNYIL KALKULATOR - Windows Printer Bridge
# Jalankan dengan Windows PowerShell: klik kanan > Run with PowerShell.
$ErrorActionPreference = "Stop"
$port = 32145
$listener = [System.Net.HttpListener]::new()
$listener.Prefixes.Add("http://127.0.0.1:$port/")
try { $listener.Start() } catch { Write-Host "Tidak dapat membuka port $port. Tutup aplikasi lain yang memakai port ini."; pause; exit }
Write-Host "UNYIL Printer Bridge aktif di http://127.0.0.1:$port/"
Write-Host "Biarkan jendela ini tetap terbuka saat menggunakan UNYIL KALKULATOR."
while ($listener.IsListening) {
  $ctx = $listener.GetContext()
  $req = $ctx.Request; $res = $ctx.Response
  $res.Headers.Add("Access-Control-Allow-Origin","*")
  $res.Headers.Add("Access-Control-Allow-Methods","GET,POST,OPTIONS")
  $res.Headers.Add("Access-Control-Allow-Headers","Content-Type")
  if ($req.HttpMethod -eq "OPTIONS") { $res.StatusCode=204; $res.Close(); continue }
  try {
    $payload = ""
    if ($req.Url.AbsolutePath -eq "/printers" -and $req.HttpMethod -eq "GET") {
      $items = @(Get-Printer | ForEach-Object {
        $paper = @()
        try { $cfg = Get-PrintConfiguration -PrinterName $_.Name; if ($cfg.PaperSize) { $paper += [string]$cfg.PaperSize } } catch {}
        [pscustomobject]@{ name=$_.Name; status=[string]$_.PrinterStatus; isDefault=[bool]$_.Default; paperSizes=$paper }
      })
      $payload = @{ printers=$items; defaultPrinter=(Get-CimInstance Win32_Printer | Where-Object Default | Select-Object -First 1 -ExpandProperty Name) } | ConvertTo-Json -Depth 5 -Compress
    } elseif ($req.Url.AbsolutePath -eq "/select" -and $req.HttpMethod -eq "POST") {
      $reader = [System.IO.StreamReader]::new($req.InputStream)
      $body = $reader.ReadToEnd() | ConvertFrom-Json
      $matches = @(Get-Printer -Name $body.name -ErrorAction Stop)
      if ($matches.Count -eq 0) { throw "Printer tidak ditemukan" }
      (New-Object -ComObject WScript.Network).SetDefaultPrinter($body.name)
      $payload = @{ success=$true; selected=$body.name } | ConvertTo-Json -Compress
    } else { $res.StatusCode=404; $payload='{"error":"Not found"}' }
    $bytes = [System.Text.Encoding]::UTF8.GetBytes($payload)
    $res.ContentType="application/json; charset=utf-8"; $res.ContentLength64=$bytes.Length
    $res.OutputStream.Write($bytes,0,$bytes.Length)
  } catch {
    $res.StatusCode=500; $bytes=[System.Text.Encoding]::UTF8.GetBytes((@{error=$_.Exception.Message}|ConvertTo-Json -Compress))
    $res.ContentType="application/json"; $res.ContentLength64=$bytes.Length; $res.OutputStream.Write($bytes,0,$bytes.Length)
  } finally { $res.Close() }
}