@echo off
chcp 65001 >nul
cd /d %~dp0
javac -encoding UTF-8 -d out src\*.java || (pause & exit /b)
java -Dstdout.encoding=UTF-8 -Dstdin.encoding=UTF-8 -cp out Main
pause
