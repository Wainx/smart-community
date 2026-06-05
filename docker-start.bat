@echo off
chcp 65001 >nul
setlocal enabledelayedexpansion

:: ============================================
:: 智慧社区平台 - Docker 启动脚本 (Windows)
:: ============================================
:: 此脚本用于在 Docker 服务器 (10.107.248.40) 上
:: 启动 MySQL 和 Redis 服务
:: ============================================

if "%1"=="" goto :help
if "%1"=="start" goto :start
if "%1"=="stop" goto :stop
if "%1"=="restart" goto :restart
if "%1"=="status" goto :status
if "%1"=="logs" goto :logs
if "%1"=="clean" goto :clean
if "%1"=="help" goto :help
goto :help

:start
echo [INFO] 启动 MySQL 和 Redis 服务...
docker-compose up -d
if %errorlevel% equ 0 (
    echo [INFO] 服务启动成功！
    echo [INFO] 等待服务初始化...
    timeout /t 10 /nobreak >nul
    goto :status
) else (
    echo [ERROR] 服务启动失败
    exit /b 1
)

:stop
echo [INFO] 停止 MySQL 和 Redis 服务...
docker-compose down
echo [INFO] 服务已停止
goto :eof

:restart
echo [INFO] 重启 MySQL 和 Redis 服务...
docker-compose restart
echo [INFO] 服务已重启
goto :eof

:status
echo.
echo [INFO] 服务状态：
docker-compose ps
echo.
echo [INFO] 连接信息：
echo   - MySQL: 10.107.248.40:3306
echo     - 数据库: smart_community
echo     - 用户名: community
echo     - 密码: community123456
echo     - Root密码: root123456
echo.
echo   - Redis: 10.107.248.40:6379
echo.
echo [INFO] 本地应用配置：
echo   - 在本地 IDE 中运行 SmartCommunityApplication.java
echo   - 访问接口文档: http://localhost:8080/doc.html
goto :eof

:logs
if "%2"=="" (
    docker-compose logs -f
) else (
    docker-compose logs -f %2
)
goto :eof

:clean
echo [WARN] 即将删除所有数据（包括数据库数据）！
set /p confirm=确认删除？(y/n):
if /i "!confirm!"=="y" (
    docker-compose down -v
    echo [INFO] 数据已清理
) else (
    echo [INFO] 取消操作
)
goto :eof

:help
echo 智慧社区平台 Docker 管理脚本
echo.
echo 使用方式: docker-start.bat [命令]
echo.
echo 命令:
echo   start     启动 MySQL 和 Redis 服务
echo   stop      停止所有服务
echo   restart   重启所有服务
echo   status    查看服务状态
echo   logs      查看日志（可指定服务名，如: logs mysql）
echo   clean     清理所有数据
echo   help      显示帮助信息
echo.
echo 部署说明：
echo   1. 将此脚本和 docker-compose.yml、sql 目录上传到 Docker 服务器 (10.107.248.40)
echo   2. 在 Docker 服务器上执行: docker-start.bat start
echo   3. 在本地 IDE 中运行 SmartCommunityApplication.java
goto :eof
