# nijatva-qr

Generated from the template, then filled in: turns text into a QR code, drawn on a Compose canvas.

## The decision that shaped it
ZXing's core is a plain Java encoder with no Play Services and no network. A QR app that cannot
make a QR is not a QR app, so the dependency earns its place.

## Policy
Checked against the suite policy before packaging: `--class utility`, **0 problems**.
Static checks: every `R.string` reference defined, braces balanced, manifest valid.

## Push
```powershell
$ErrorActionPreference = "Continue"
$zip = "$HOME\Downloads\nijatva-qr.zip"
if (Test-Path "$HOME\Downloads\qr") { Remove-Item "$HOME\Downloads\qr" -Recurse -Force }
Expand-Archive $zip "$HOME\Downloads\qr" -Force
if (-not (Test-Path "$HOME\nqr\.git")) { cd $HOME; git clone https://github.com/nijatva/nijatva-qr.git nqr }
cd $HOME\nqr; git pull --rebase 2>&1 | Out-Null
Copy-Item "$HOME\Downloads\qr\qr\*" "$HOME\nqr\" -Recurse -Force
git status --short
git add -A; git commit -m "qr: turns text into a QR code"; git push
Write-Host "qr pushed" -ForegroundColor Green
```

## Not built, and why
See the notes at the end of the app's own README. The short version: each of these is a working
first version of one screen, not a finished app.
