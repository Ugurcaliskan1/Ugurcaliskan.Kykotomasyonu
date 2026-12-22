@echo off
setlocal
cd /d "%~dp0"
set "JDK=C:\Program Files\Java\jdk-25"
if not exist "%JDK%\bin\javac.exe" set "JDK=%JAVA_HOME%"
if not exist "%JDK%\bin\javac.exe" goto error
"%JDK%\bin\javac.exe" --release 24 -encoding UTF-8 -proc:none -cp "lib/*" -d bin src\AnaGiris.java src\paket\model\*.java src\paket\veritabani\*.java src\paket\arayuz\*.java test\ModelTest.java
if errorlevel 1 goto error
"%JDK%\bin\java.exe" -cp "bin;lib/*" ModelTest
if errorlevel 1 goto error
exit /b 0
:error
echo Derleme veya test basarisiz. JDK 25 ve proje dosyalarini kontrol edin.
pause
exit /b 1
