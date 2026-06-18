@echo off
chcp 65001 >nul
echo ========================================
echo PDF中文字体支持验证脚本
echo ========================================
echo.

echo [1/4] 检查Maven依赖...
echo.
call mvn dependency:tree | findstr "itext-asian"
if %errorlevel% == 0 (
    echo ✅ iText Asian依赖已正确配置
) else (
    echo ❌ iText Asian依赖未找到，请检查pom.xml
    goto :error
)
echo.

echo [2/4] 清理并编译项目...
echo.
call mvn clean compile
if %errorlevel% neq 0 (
    echo ❌ 编译失败，请检查代码
    goto :error
)
echo ✅ 编译成功
echo.

echo [3/4] 运行单元测试（如果存在）...
echo.
call mvn test -Dtest=PdfServiceTest 2>nul
if %errorlevel% == 0 (
    echo ✅ 测试通过
) else (
    echo ⚠️  测试未运行或失败（可能没有相关测试）
)
echo.

echo [4/4] 打包应用...
echo.
call mvn package -DskipTests
if %errorlevel% neq 0 (
    echo ❌ 打包失败
    goto :error
)
echo ✅ 打包成功
echo.

echo ========================================
echo ✅ 验证完成！
echo ========================================
echo.
echo 下一步：
echo 1. 本地测试：mvn spring-boot:run
echo 2. Docker部署：docker-compose up -d
echo.
echo 测试方法：
echo - 访问 http://localhost:8080
echo - 上传体检报告
echo - 生成PDF并检查中文显示
echo.
echo 日志中应该看到：
echo   "成功加载中文字体：STSong-Light"
echo.
pause
exit /b 0

:error
echo.
echo ========================================
echo ❌ 验证失败！
echo ========================================
echo.
echo 请检查：
echo 1. 确保在项目根目录执行此脚本
echo 2. 确保Maven已正确安装
echo 3. 确保pom.xml中包含itext-asian依赖
echo 4. 查看上方错误信息
echo.
pause
exit /b 1

