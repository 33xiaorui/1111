@echo off
chcp 65001 >nul
title 科研项目经费管理系统 - 启动

echo.
echo  ╔══════════════════════════════════════════╗
echo  ║   科研项目经费管理系统 - 一键启动        ║
echo  ╚══════════════════════════════════════════╝
echo.

echo  [1/3] 检查 MySQL 连接...
mysql -u root -p123456 -e "USE research_management;" 2>nul
if %errorlevel% neq 0 (
    echo  [!] MySQL 连接失败，请确认 MySQL 已启动且数据库 research_management 已创建
    pause
    exit /b 1
)
echo  [OK] MySQL 已就绪

echo.
echo  [2/3] 启动后端 SpringBoot (端口 8080) ...
start "Backend - SpringBoot :8080" cmd /k "cd /d %~dp0backend && mvn spring-boot:run -q"
timeout /t 8 /nobreak >nul

echo  [3/3] 启动前端 Vite Dev (端口 5173) ...
start "Frontend - Vite :5173" cmd /k "cd /d %~dp0frontend && npm run dev"

echo.
echo  ╔══════════════════════════════════════════╗
echo  ║   启动完成                               ║
echo  ╠══════════════════════════════════════════╣
echo  ║   前端: http://localhost:5173             ║
echo  ║   后端: http://localhost:8080             ║
echo  ║                                          ║
echo  ║   测试账号:                               ║
echo  ║   researcher1  / 123456  (科研人员)      ║
echo  ║   college_admin / 123456  (学院管理员)    ║
echo  ║   school_admin  / 123456  (校级管理员)    ║
echo  ║   finance1      / 123456  (财务人员)      ║
echo  ╚══════════════════════════════════════════╝
echo.
echo  关闭此窗口不会停止服务，请关闭对应的命令行窗口来停止。
echo.
pause
