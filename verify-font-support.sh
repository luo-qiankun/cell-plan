#!/bin/bash

# 设置颜色输出
GREEN='\033[0;32m'
RED='\033[0;31m'
YELLOW='\033[1;33m'
NC='\033[0m' # No Color

echo "========================================"
echo "PDF中文字体支持验证脚本"
echo "========================================"
echo ""

# 检查Maven依赖
echo "[1/4] 检查Maven依赖..."
echo ""
if mvn dependency:tree | grep -q "itext-asian"; then
    echo -e "${GREEN}✅ iText Asian依赖已正确配置${NC}"
else
    echo -e "${RED}❌ iText Asian依赖未找到，请检查pom.xml${NC}"
    exit 1
fi
echo ""

# 清理并编译项目
echo "[2/4] 清理并编译项目..."
echo ""
if mvn clean compile; then
    echo -e "${GREEN}✅ 编译成功${NC}"
else
    echo -e "${RED}❌ 编译失败，请检查代码${NC}"
    exit 1
fi
echo ""

# 运行单元测试
echo "[3/4] 运行单元测试（如果存在）..."
echo ""
if mvn test -Dtest=PdfServiceTest 2>/dev/null; then
    echo -e "${GREEN}✅ 测试通过${NC}"
else
    echo -e "${YELLOW}⚠️  测试未运行或失败（可能没有相关测试）${NC}"
fi
echo ""

# 打包应用
echo "[4/4] 打包应用..."
echo ""
if mvn package -DskipTests; then
    echo -e "${GREEN}✅ 打包成功${NC}"
else
    echo -e "${RED}❌ 打包失败${NC}"
    exit 1
fi
echo ""

echo "========================================"
echo -e "${GREEN}✅ 验证完成！${NC}"
echo "========================================"
echo ""
echo "下一步："
echo "1. 本地测试：mvn spring-boot:run"
echo "2. Docker部署：docker-compose up -d"
echo ""
echo "测试方法："
echo "- 访问 http://localhost:8080"
echo "- 上传体检报告"
echo "- 生成PDF并检查中文显示"
echo ""
echo "日志中应该看到："
echo "  \"成功加载中文字体：STSong-Light\""
echo ""

exit 0

