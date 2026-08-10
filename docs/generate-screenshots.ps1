Add-Type -AssemblyName System.Drawing

$ErrorActionPreference = "Stop"
$OutDir = Join-Path $PSScriptRoot "images"
New-Item -ItemType Directory -Force $OutDir | Out-Null

function C($hex) {
  return [System.Drawing.ColorTranslator]::FromHtml($hex)
}

function Font($size, $style = "Regular") {
  return New-Object System.Drawing.Font("Segoe UI", $size, [System.Drawing.FontStyle]::$style, [System.Drawing.GraphicsUnit]::Pixel)
}

function New-Canvas {
  $bmp = New-Object System.Drawing.Bitmap 1365, 768
  $g = [System.Drawing.Graphics]::FromImage($bmp)
  $g.SmoothingMode = [System.Drawing.Drawing2D.SmoothingMode]::AntiAlias
  $g.TextRenderingHint = [System.Drawing.Text.TextRenderingHint]::ClearTypeGridFit
  $g.Clear((C "#f6f7f9"))
  return @{ Bitmap = $bmp; Graphics = $g }
}

function Save-Canvas($canvas, $name) {
  $path = Join-Path $OutDir $name
  $canvas.Bitmap.Save($path, [System.Drawing.Imaging.ImageFormat]::Png)
  $canvas.Graphics.Dispose()
  $canvas.Bitmap.Dispose()
}

function Draw-Text($g, $text, $x, $y, $size, $color = "#172026", $style = "Regular", $maxWidth = 1000) {
  $brush = New-Object System.Drawing.SolidBrush((C $color))
  $font = Font $size $style
  $rect = New-Object System.Drawing.RectangleF([float]$x, [float]$y, [float]$maxWidth, [float]200)
  $g.DrawString($text, $font, $brush, $rect)
  $font.Dispose()
  $brush.Dispose()
}

function Fill-Rect($g, $x, $y, $w, $h, $fill, $border = $null) {
  $brush = New-Object System.Drawing.SolidBrush((C $fill))
  $g.FillRectangle($brush, $x, $y, $w, $h)
  $brush.Dispose()
  if ($border) {
    $pen = New-Object System.Drawing.Pen((C $border), 1)
    $g.DrawRectangle($pen, $x, $y, $w, $h)
    $pen.Dispose()
  }
}

function Draw-Button($g, $text, $x, $y, $w, $primary = $true) {
  if ($primary) {
    Fill-Rect $g $x $y $w 36 "#0f766e" "#0f766e"
    Draw-Text $g $text ($x + 14) ($y + 8) 14 "#ffffff" "Bold" ($w - 28)
  } else {
    Fill-Rect $g $x $y $w 36 "#ffffff" "#cbd5df"
    Draw-Text $g $text ($x + 14) ($y + 8) 14 "#172026" "Bold" ($w - 28)
  }
}

function Draw-Metric($g, $label, $value, $x, $y, $w) {
  Fill-Rect $g $x $y $w 96 "#ffffff" "#d9dee5"
  Draw-Text $g $label ($x + 20) ($y + 22) 14 "#66727f"
  Draw-Text $g $value ($x + 20) ($y + 52) 24 "#172026" "Bold"
}

function Draw-Header($g, $title, $subtitle) {
  Draw-Text $g $title 259 26 30 "#172026" "Bold"
  Draw-Text $g $subtitle 260 66 14 "#44546a"
}

function Draw-TableHeader($g, $x, $y, $w) {
  Draw-Text $g "FILE" ($x + 10) $y 11 "#66727f" "Bold"
  Draw-Text $g "FIELD" ($x + 420) $y 11 "#66727f" "Bold"
  Draw-Text $g "LEVEL" ($x + 650) $y 11 "#66727f" "Bold"
  Draw-Text $g "SCORE" ($x + 810) $y 11 "#66727f" "Bold"
  Draw-Text $g "DATE" ($x + 910) $y 11 "#66727f" "Bold"
  $pen = New-Object System.Drawing.Pen((C "#e4e7ec"), 1)
  $g.DrawLine($pen, $x, ($y + 30), ($x + $w), ($y + 30))
  $pen.Dispose()
}

function Draw-AnalysisRow($g, $x, $y, $w) {
  Draw-Text $g "CV Mau Web Developer Intern.pdf" ($x + 10) $y 13 "#172026"
  Draw-Text $g "Web Development" ($x + 420) $y 13 "#172026"
  Draw-Text $g "Experienced" ($x + 650) $y 13 "#172026"
  Draw-Text $g "66" ($x + 810) $y 13 "#172026"
  Draw-Text $g "8/10/2026" ($x + 910) $y 13 "#172026"
  $pen = New-Object System.Drawing.Pen((C "#e4e7ec"), 1)
  $g.DrawLine($pen, $x, ($y + 30), ($x + $w), ($y + 30))
  $pen.Dispose()
}

function Draw-Shell($g, $active, $user = "huuquyet") {
  Fill-Rect $g 0 0 233 768 "#ffffff" "#d9dee5"
  Draw-Text $g "Resume Analyzer" 22 22 14 "#000000" "Bold"
  $items = @(
    @("Dashboard", "Dashboard", 72),
    @("Upload", "Upload", 116),
    @("History", "History", 160),
    @("Credits", "Credits", 204),
    @("Admin", "Admin", 248)
  )
  foreach ($item in $items) {
    $label = $item[0]
    $key = $item[1]
    $y = [int]$item[2]
    if ($active -eq $key) {
      Fill-Rect $g 18 ($y - 13) 197 38 "#edf7f6"
      Draw-Text $g $label 34 ($y - 4) 14 "#0f766e"
    } else {
      Draw-Text $g $label 34 ($y - 4) 14 "#344054"
    }
  }
  Draw-Text $g $user 22 531 12 "#66727f"
  Draw-Text $g "Sign out" 22 566 14 "#344054"
}

function Screenshot-Landing {
  $c = New-Canvas
  $g = $c.Graphics
  Fill-Rect $g 162 104 1040 560 "#ffffff" "#d9dee5"
  Draw-Text $g "AI RESUME ANALYZER" 210 155 12 "#0f766e" "Bold"
  Draw-Text $g "Resume analysis with credits, history, and admin controls." 210 195 42 "#172026" "Bold" 620
  Draw-Text $g "A clean product-grade rebuild of the legacy Python analyzer using React, Spring Boot, MySQL, and a Python AI service." 210 340 18 "#5f6b76" "Regular" 620
  Draw-Button $g "Create account" 210 460 150 $true
  Draw-Button $g "Sign in" 372 460 100 $false
  Draw-Metric $g "Free credits" "2" 860 305 240
  Draw-Metric $g "Stored files" "0" 860 415 240
  Draw-Metric $g "Admin flow" "Full" 860 525 240
  Save-Canvas $c "landing.png"
}

function Screenshot-Register {
  $c = New-Canvas
  $g = $c.Graphics
  Fill-Rect $g 472 42 420 575 "#ffffff" "#d9dee5"
  Draw-Text $g "START WITH 2 FREE CREDITS" 517 77 12 "#0f766e" "Bold"
  Draw-Text $g "Create account" 517 125 40 "#172026" "Bold"
  Draw-Text $g "Full name" 517 198 14 "#000000" "Bold"
  Fill-Rect $g 517 222 330 42 "#ffffff" "#cbd5df"
  Draw-Text $g "Huu Quyet" 530 231 15 "#000000"
  Draw-Text $g "Email" 517 280 14 "#000000" "Bold"
  Fill-Rect $g 517 304 330 42 "#ffffff" "#cbd5df"
  Draw-Text $g "huuquyet120406@gmail.com" 530 313 15 "#000000"
  Draw-Text $g "Password" 517 362 14 "#000000" "Bold"
  Fill-Rect $g 517 386 330 42 "#ffffff" "#cbd5df"
  Draw-Text $g "***********" 530 393 18 "#000000"
  Draw-Button $g "Register" 517 470 330 $true
  Draw-Button $g "Continue with Google" 517 526 330 $false
  Save-Canvas $c "register.png"
}

function Screenshot-Dashboard {
  $c = New-Canvas
  $g = $c.Graphics
  Draw-Shell $g "Dashboard"
  Draw-Header $g "Dashboard" "Upload, review, and manage resume analysis credits."
  Draw-Metric $g "Credits" "103" 259 101 350
  Draw-Metric $g "Analyses" "1" 624 101 350
  Draw-Metric $g "Role" "CANDIDATE" 989 101 350
  Fill-Rect $g 259 215 1080 162 "#ffffff" "#d9dee5"
  Draw-Text $g "Recent analyses" 278 240 16 "#172026" "Bold"
  Draw-Button $g "Analyze CV" 1200 233 120 $false
  Draw-TableHeader $g 278 292 1042
  Draw-AnalysisRow $g 278 326 1042
  Save-Canvas $c "candidate-dashboard.png"
}

function Screenshot-Upload {
  $c = New-Canvas
  $g = $c.Graphics
  Draw-Shell $g "Upload" "Resume Analyzer Admin"
  Draw-Header $g "Upload CV" "PDF only, up to 5MB. The source file is not stored after analysis."
  Fill-Rect $g 259 99 504 123 "#ffffff" "#d9dee5"
  Fill-Rect $g 278 118 466 37 "#ffffff" "#cbd5df"
  Draw-Text $g "Choose File   No file chosen" 292 127 14 "#000000"
  Draw-Button $g "Analyze resume" 278 167 466 $true
  Save-Canvas $c "upload-cv.png"
}

function Screenshot-History {
  $c = New-Canvas
  $g = $c.Graphics
  Draw-Shell $g "History"
  Draw-Header $g "Analysis History" "Previous results saved as metadata and structured analysis only."
  Fill-Rect $g 259 99 1082 114 "#ffffff" "#d9dee5"
  Draw-TableHeader $g 278 132 1042
  Draw-AnalysisRow $g 278 166 1042
  Save-Canvas $c "analysis-history.png"
}

function Screenshot-Credits {
  $c = New-Canvas
  $g = $c.Graphics
  Draw-Shell $g "Credits"
  Draw-Header $g "Credits" "Mock purchases complete instantly in this portfolio build."
  $packages = @(
    @("Starter Pack", "5 credits", "$49.00", 259),
    @("Career Pack", "15 credits", "$99.00", 624),
    @("Pro Pack", "40 credits", "$199.00", 989)
  )
  foreach ($pack in $packages) {
    $x = [int]$pack[3]
    Fill-Rect $g $x 99 351 214 "#ffffff" "#d9dee5"
    Draw-Text $g $pack[0] ($x + 20) 123 16 "#172026" "Bold"
    Draw-Text $g $pack[1] ($x + 20) 164 26 "#172026" "Bold"
    Draw-Text $g $pack[2] ($x + 20) 221 14 "#44546a"
    Draw-Button $g "Buy credits" ($x + 19) 258 313 $true
  }
  Save-Canvas $c "credits.png"
}

function Screenshot-Admin {
  $c = New-Canvas
  $g = $c.Graphics
  Draw-Shell $g "Admin" "Resume Analyzer Admin"
  Draw-Header $g "Admin" "Users, analysis history, purchases, credits, charts, and CSV export."
  Draw-Metric $g "Users" "2" 259 87 256
  Draw-Metric $g "Analyses" "1" 529 87 256
  Draw-Metric $g "Purchases" "7" 800 87 256
  Draw-Metric $g "Credits" "103" 1070 87 256
  Fill-Rect $g 259 201 1067 238 "#ffffff" "#d9dee5"
  Draw-Text $g "Users" 278 226 16 "#172026" "Bold"
  Draw-Button $g "Export CSV" 1180 219 130 $false
  Draw-Text $g "NAME" 288 282 11 "#66727f" "Bold"
  Draw-Text $g "EMAIL" 565 282 11 "#66727f" "Bold"
  Draw-Text $g "ROLE" 900 282 11 "#66727f" "Bold"
  Draw-Text $g "CREDITS" 1053 282 11 "#66727f" "Bold"
  Draw-Text $g "ACTION" 1164 282 11 "#66727f" "Bold"
  Draw-Text $g "Resume Analyzer Admin" 288 328 13 "#172026"
  Draw-Text $g "admin@resume-analyzer.local" 565 328 13 "#172026"
  Draw-Text $g "ADMIN" 900 328 13 "#172026"
  Draw-Text $g "0" 1053 328 13 "#172026"
  Draw-Button $g "Adjust" 1164 314 92 $false
  Draw-Text $g "huuquyet" 288 386 13 "#172026"
  Draw-Text $g "huuquyet120406@gmail.com" 565 386 13 "#172026"
  Draw-Text $g "CANDIDATE" 900 386 13 "#172026"
  Draw-Text $g "103" 1053 386 13 "#172026"
  Draw-Button $g "Adjust" 1164 374 92 $false
  Fill-Rect $g 259 458 1067 146 "#ffffff" "#d9dee5"
  Draw-Text $g "Recent analyses" 278 483 16 "#172026" "Bold"
  Draw-TableHeader $g 278 522 1042
  Draw-AnalysisRow $g 278 556 1042
  Save-Canvas $c "admin-dashboard.png"
}

function Screenshot-Result {
  $c = New-Canvas
  $g = $c.Graphics
  Draw-Shell $g "History"
  Draw-Header $g "CV Mau Web Developer Intern.pdf" "Web Development - Score 66"
  Draw-Metric $g "Candidate" "Huu Quyet" 259 101 350
  Draw-Metric $g "Level" "Experienced" 624 101 350
  Draw-Metric $g "Pages" "1" 989 101 350
  Fill-Rect $g 259 215 1080 105 "#ffffff" "#d9dee5"
  Draw-Text $g "Skills" 278 240 16 "#172026" "Bold"
  Draw-Text $g "React    JavaScript    HTML    CSS    MySQL" 278 279 14 "#172026"
  Fill-Rect $g 259 340 1080 105 "#ffffff" "#d9dee5"
  Draw-Text $g "Recommended skills" 278 365 16 "#172026" "Bold"
  Draw-Text $g "TypeScript    Spring Boot    Docker    Testing" 278 404 14 "#172026"
  Fill-Rect $g 259 465 1080 120 "#ffffff" "#d9dee5"
  Draw-Text $g "Courses" 278 490 16 "#172026" "Bold"
  Draw-Text $g "Modern React with TypeScript" 278 529 14 "#172026"
  Draw-Text $g "Spring Boot REST APIs" 278 557 14 "#172026"
  Save-Canvas $c "analysis-result.png"
}

Screenshot-Landing
Screenshot-Register
Screenshot-Dashboard
Screenshot-Upload
Screenshot-History
Screenshot-Credits
Screenshot-Admin
Screenshot-Result

Get-ChildItem $OutDir -Filter *.png | Select-Object Name, Length
