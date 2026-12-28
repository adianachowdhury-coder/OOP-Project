@echo off
setlocal
cd /d "%~dp0"
set "JAVAW="
for /d %%D in ("%USERPROFILE%\.jdks\*") do if exist "%%D\bin\javaw.exe" set "JAVAW=%%D\bin\javaw.exe"
if not defined JAVAW if exist "%JAVA_HOME%\bin\javaw.exe" set "JAVAW=%JAVA_HOME%\bin\javaw.exe"
if not defined JAVAW for /d %%D in ("%ProgramFiles%\Java\*" "%ProgramFiles%\Eclipse Adoptium\*") do if exist "%%D\bin\javaw.exe" set "JAVAW=%%D\bin\javaw.exe"
if not defined JAVAW for /d %%D in ("%ProgramFiles%\JetBrains\*") do if exist "%%D\jbr\bin\javaw.exe" set "JAVAW=%%D\jbr\bin\javaw.exe"
if not defined JAVAW for /f "delims=" %%J in ('where javaw 2^>nul') do set "JAVAW=%%J"
if not defined JAVAW (
  echo Java was not found. Please install a JDK.
  pause
  exit /b 1
)
start "" "%JAVAW%" -jar FluxBank.jar
