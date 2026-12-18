@echo off
setlocal
set "APP_HOME=%~dp0.."
cd /d "%APP_HOME%" || exit /b 1
if exist "%APP_HOME%\bin\simple-env.bat" call "%APP_HOME%\bin\simple-env.bat"
set "JAVA_EXE=java"
if defined JAVA_HOME set "JAVA_EXE=%JAVA_HOME%\bin\java.exe"
"%JAVA_EXE%" %JAVA_OPTS% -cp "%APP_HOME%\config;%APP_HOME%\lib\*" org.ikasan.studio.boot.Application %*
exit /b %ERRORLEVEL%
