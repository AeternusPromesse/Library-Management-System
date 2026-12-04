@echo off
rem 图书馆管理系统一键启动脚本（双击运行即可）
chcp 65001 >nul
cd /d "%~dp0"
java -Dfile.encoding=UTF-8 -cp "target\classes;%USERPROFILE%\.m2\repository\com\google\code\gson\gson\2.11.0\gson-2.11.0.jar;%USERPROFILE%\.m2\repository\com\mysql\mysql-connector-j\8.4.0\mysql-connector-j-8.4.0.jar" com.library.Main
pause
