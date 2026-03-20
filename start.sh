#!/bin/bash

echo "========================================"
echo "  孕心导航风格个人媒体平台 - 启动脚本"
echo "========================================"
echo

echo "[1/4] 检查环境..."
if ! command -v java &> /dev/null; then
    echo "错误: 未找到 Java，请安装 JDK 17+"
    exit 1
fi

if ! command -v node &> /dev/null; then
    echo "错误: 未找到 Node.js，请安装 Node.js 18+"
    exit 1
fi

echo "[2/4] 启动后端服务..."
cd backend
mvn spring-boot:run &
cd ..

echo "等待后端服务启动..."
sleep 15

echo "[3/4] 启动前端服务..."
cd frontend
if [ ! -d "node_modules" ]; then
    echo "安装前端依赖..."
    npm install
fi
npm run dev &
cd ..

echo
echo "========================================"
echo "  服务启动完成！"
echo "========================================"
echo
echo "  前端地址: http://localhost:3000"
echo "  后端地址: http://localhost:8080"
echo
echo "  测试账号:"
echo "  手机号: 13800138001  密码: 123456"
echo
echo "========================================"
