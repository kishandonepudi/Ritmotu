# Puts raw device screenshots on Play-sized cards (9:16 phone, 16:9 tablet) with a caption.
# Run from the repo root: powershell -File assets/store/render-store-frames.ps1
param([string]$Version = "1.0.0")
Add-Type -AssemblyName System.Drawing

$root = Join-Path $PSScriptRoot "screenshots\$Version"
$out = Join-Path $root "play"
New-Item -ItemType Directory -Force $out | Out-Null

$indigo = [System.Drawing.ColorTranslator]::FromHtml("#121A3D")
$paper = [System.Drawing.ColorTranslator]::FromHtml("#F6F7FB")
$amber = [System.Drawing.ColorTranslator]::FromHtml("#FFD36E")
$blue = [System.Drawing.ColorTranslator]::FromHtml("#1942A8")
$white = [System.Drawing.Color]::White
$ink = [System.Drawing.ColorTranslator]::FromHtml("#0B0E14")

function Render-Frame($src, $dst, $w, $h, $title, $sub, $light) {
    $bmp = New-Object System.Drawing.Bitmap $w, $h
    $g = [System.Drawing.Graphics]::FromImage($bmp)
    $g.SmoothingMode = "AntiAlias"; $g.InterpolationMode = "HighQualityBicubic"; $g.TextRenderingHint = "AntiAliasGridFit"
    $bg = if ($light) { $paper } else { $indigo }
    $g.Clear($bg)
    $titleColor = if ($light) { $blue } else { $amber }
    $subColor = if ($light) { $ink } else { $white }
    $landscape = $w -gt $h
    $titleSize = if ($landscape) { 56 } else { 72 }
    $subSize = if ($landscape) { 30 } else { 38 }
    $top = if ($landscape) { 185 } else { 330 }
    $fmt = New-Object System.Drawing.StringFormat; $fmt.Alignment = "Center"
    $g.DrawString($title, (New-Object System.Drawing.Font "Segoe UI", $titleSize, ([System.Drawing.FontStyle]::Bold), ([System.Drawing.GraphicsUnit]::Pixel)),
        (New-Object System.Drawing.SolidBrush $titleColor), (New-Object System.Drawing.RectangleF 40, ($top * 0.18), ($w - 80), ($titleSize * 1.4)), $fmt)
    $g.DrawString($sub, (New-Object System.Drawing.Font "Segoe UI", $subSize, ([System.Drawing.FontStyle]::Regular), ([System.Drawing.GraphicsUnit]::Pixel)),
        (New-Object System.Drawing.SolidBrush $subColor), (New-Object System.Drawing.RectangleF 40, ($top * 0.18 + $titleSize * 1.4), ($w - 80), ($subSize * 2.8)), $fmt)
    $img = [System.Drawing.Image]::FromFile($src)
    $maxH = $h - $top - 40; $maxW = $w - 120
    $scale = [Math]::Min($maxH / $img.Height, $maxW / $img.Width)
    $iw = [int]($img.Width * $scale); $ih = [int]($img.Height * $scale)
    $x = [int](($w - $iw) / 2); $y = $top
    $border = if ($light) { [System.Drawing.ColorTranslator]::FromHtml("#646C7C") } else { [System.Drawing.ColorTranslator]::FromHtml("#A8B4EC") }
    $g.FillRectangle((New-Object System.Drawing.SolidBrush $border), ($x - 6), ($y - 6), ($iw + 12), ($ih + 12))
    $g.DrawImage($img, $x, $y, $iw, $ih)
    $img.Dispose()
    $bmp.Save($dst, [System.Drawing.Imaging.ImageFormat]::Png)
    $g.Dispose(); $bmp.Dispose()
}

$phone = @(
    @("01-remote", "Big keys. Clear words.", "Easy for everyone, seniors included", $false),
    @("02-tvs", "Know which TV is which", "Name, type and address on every TV", $false),
    @("06-look", "Pick your look", "Colorful or Light, change it any time", $false),
    @("07-light", "Easy to read", "High-contrast text and a border on every button", $true),
    @("03-touchpad", "D-pad or touchpad", "Swipe to move, tap for OK", $false),
    @("04-keyboard", "Type with your phone", "Search on the TV without pressing letter by letter", $false),
    @("08-light-tvs", "Pair once, that's it", "Ritmotu remembers your TV and reconnects", $true),
    @("05-about", "Private by design", "No account, no ads, no cloud", $false)
)
$i = 1
foreach ($p in $phone) {
    Render-Frame (Join-Path $root "phone\$($p[0]).png") (Join-Path $out ("phone-{0:D2}.png" -f $i)) 1080 1920 $p[1] $p[2] $p[3]
    $i++
}

$tablet = @(
    @("01-remote", "Big keys. Clear words.", "The whole remote on one screen, no scrolling", $false),
    @("02-light", "Easy to read", "High-contrast text and a border on every button", $true),
    @("03-look", "Pick your look", "Colorful or Light, change it any time", $true),
    @("04-tvs", "Know which TV is which", "Name, type and address on every TV", $false)
)
$i = 1
foreach ($t in $tablet) {
    Render-Frame (Join-Path $root "tablet\$($t[0]).png") (Join-Path $out ("tablet-{0:D2}.png" -f $i)) 1920 1080 $t[1] $t[2] $t[3]
    $i++
}
"done"
