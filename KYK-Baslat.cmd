@echo off
setlocal
cd /d "%~dp0"
set "JDK=C:\Program Files\Java\jdk-25"
if not exist "%JDK%\bin\javaw.exe" set "JDK=%JAVA_HOME%"
if not exist "%JDK%\bin\javaw.exe" (
  echo JDK 25 bulunamadi. JAVA_HOME ayarini kontrol edin.
  pause
  exit /b 1
)
if not exist "bin\AnaGiris.class" (
  call Derle-Test.cmd
  if errorlevel 1 exit /b 1
)
start "" "%JDK%\bin\javaw.exe" -cp "bin;lib/*" AnaGiris
