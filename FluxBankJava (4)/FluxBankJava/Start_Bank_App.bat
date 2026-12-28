@echo off
cd /d "%~dp0"
rem First run only: put a "Start Bank App" button on the Desktop
if not exist ".button_made" (
  set "FB=%~dp0"
  powershell -NoProfile -Command "$s=(New-Object -ComObject WScript.Shell).CreateShortcut([Environment]::GetFolderPath('Desktop')+'\Start Bank App.lnk'); $s.TargetPath=$env:FB+'Start_Bank_App.bat'; $s.WorkingDirectory=$env:FB; $s.WindowStyle=7; $s.IconLocation=$env:SystemRoot+'\System32\imageres.dll,11'; $s.Save()"
  if not errorlevel 1 echo done> ".button_made"
)
call "Start FluxBank.bat"
