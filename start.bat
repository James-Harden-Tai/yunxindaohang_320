@echo off
echo ========================================
echo   孕心导航风格个人媒体平台 - 启动脚本
echo ========================================
echo.

echo [1/4] 检查环境...
where java >nul 2>nul
if %errorlevel% neq 0 (
    echo 错误: 未找到 Java，请安装 JDK 17+
    pause
    exit /b 1
)

where node >nul 2>nul
if %errorlevel% neq 0 (
    echo 错误: 未找到 Node.js，请安装 Node.js 18+
    pause
    exit /b 1
)

echo [2/4] 启动后端服务...
cd backend
start cmd /k "mvn spring-boot:run"
cd ..

echo 等待后端服务启动...
timeout /t 15 /nobreak >nul

echo [3/4] 启动前端服务...
cd frontend
if not exist "node_modules" (
    echo 安装前端依赖...
    call npm install
)
start cmd /k "npm run dev"
cd ..

echo.
echo ========================================
echo   服务启动完成！
echo ========================================
echo.
echo   前端地址: http://localhost:3000
echo   后端地址: http://localhost:8080
echo.
echo   测试账号:
echo   手机号: 13800138001  密码: 123456
echo.
echo ========================================
pause
