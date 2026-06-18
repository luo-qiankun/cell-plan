# 快速开始 - 中文字体修复版

> ✅ 已修复Docker环境PDF中文显示问题！通过Maven依赖内置iText Asian字体包，无需安装系统字体。

## 🚀 快速部署（推荐Docker方式）

### 第一步：验证配置（可选）

**Windows：**
```bash
verify-font-support.bat
```

**Linux/Mac：**
```bash
chmod +x verify-font-support.sh
./verify-font-support.sh
```

### 第二步：启动服务

```bash
# 构建并启动所有服务（包括MySQL数据库）
docker-compose up -d

# 查看日志，确认字体加载成功
docker-compose logs -f app
```

**期望看到的日志：**
```
成功加载中文字体：STSong-Light
```

### 第三步：访问应用

打开浏览器访问：http://localhost:8080

### 第四步：测试中文PDF

1. 上传体检报告（TXT或其他支持格式）
2. 等待AI分析完成
3. 自动下载生成的PDF报告
4. 检查PDF中的中文是否正确显示

---

## 📝 修改内容摘要

### ✅ 已修改的文件

| 文件 | 修改内容 | 说明 |
|------|---------|------|
| **pom.xml** | 添加itext-asian依赖 | 提供内置中文字体支持 |
| **PdfService.java** | 使用iText Asian字体 | 不再依赖系统字体 |
| **Dockerfile** | 移除系统字体安装 | 减小镜像体积70MB |
| **README.md** | 添加Docker部署说明 | 完善文档 |

### 📄 新增的文档

| 文件 | 说明 |
|------|------|
| **PDF中文字体支持说明.md** | 详细技术文档 |
| **更新日志-中文字体修复.md** | 完整修改记录 |
| **verify-font-support.bat** | Windows验证脚本 |
| **verify-font-support.sh** | Linux/Mac验证脚本 |
| **QUICKSTART-中文字体修复版.md** | 本文档 |

---

## 🔍 关键技术点

### 使用的字体
- **主字体**：STSong-Light（简体中文宋体）
- **备用字体**：STSongStd-Light
- **编码**：UniGB-UCS2-H（简体中文Unicode）

### Maven依赖
```xml
<dependency>
    <groupId>com.itextpdf</groupId>
    <artifactId>itext-asian</artifactId>
    <version>5.2.0</version>
</dependency>
```

### 优势
- ✅ 无需安装系统字体
- ✅ Docker容器开箱即用
- ✅ 跨平台一致性
- ✅ 减小镜像体积约70MB
- ✅ 简化部署流程

---

## 🛠️ 故障排查

### 问题1：PDF中文仍然不显示

**解决方法：**
```bash
# 1. 检查Maven依赖
mvn dependency:tree | grep itext-asian

# 2. 清理并重新构建
mvn clean install

# 3. 重新构建Docker镜像
docker-compose down
docker rmi health-report-analyzer:latest
docker-compose build --no-cache
docker-compose up -d
```

### 问题2：找不到字体

**查看日志：**
```bash
docker-compose logs app | grep "字体"
```

**期望输出：**
```
成功加载中文字体：STSong-Light
```

**如果看到错误：**
```
加载中文字体失败，PDF可能无法正确显示中文
```

**解决方法：**
1. 确认Maven依赖已正确安装
2. 检查网络连接（Maven需要下载依赖）
3. 清理Maven缓存：`mvn dependency:purge-local-repository`

### 问题3：Docker镜像构建失败

**解决方法：**
```bash
# 清理Docker缓存
docker system prune -a

# 重新构建
docker-compose build --no-cache
```

---

## 📊 验证清单

在部署完成后，请检查以下项目：

- [ ] Maven依赖 `itext-asian:5.2.0` 已正确安装
- [ ] 应用成功启动
- [ ] 日志显示 "成功加载中文字体：STSong-Light"
- [ ] 可以访问 http://localhost:8080
- [ ] 上传测试文件成功
- [ ] PDF生成成功并自动下载
- [ ] PDF中的中文正确显示（标题、正文、表格）
- [ ] 字体清晰美观

---

## 🎯 下一步

### 本地开发

如果需要在本地开发环境运行：

```bash
# 1. 配置数据库（见README.md）
# 2. 配置AI API密钥（见README.md）
# 3. 运行应用
mvn spring-boot:run
```

### 生产部署

1. **修改密码**：编辑 `docker-compose.yml`，修改MySQL密码
2. **配置API**：编辑 `application.yml`，配置AI API密钥
3. **启动服务**：`docker-compose up -d`
4. **配置反向代理**：使用Nginx等配置HTTPS
5. **监控日志**：`docker-compose logs -f`
6. **定期备份**：备份MySQL数据卷

---

## 📚 相关文档

- [README.md](./README.md) - 项目完整文档
- [PDF中文字体支持说明.md](./PDF中文字体支持说明.md) - 技术详细说明
- [更新日志-中文字体修复.md](./更新日志-中文字体修复.md) - 详细修改记录

---

## 💡 提示

1. **首次启动**：可能需要等待几分钟下载Maven依赖
2. **网络问题**：如果下载缓慢，可以配置Maven国内镜像
3. **日志查看**：遇到问题先查看日志：`docker-compose logs -f app`
4. **数据持久化**：MySQL数据存储在Docker卷中，不会丢失

---

## ✅ 成功标志

当您看到以下内容时，说明部署成功：

1. **控制台日志**：
```
成功加载中文字体：STSong-Light
Tomcat started on port(s): 8080 (http)
```

2. **网页访问**：http://localhost:8080 正常打开

3. **PDF测试**：生成的PDF中中文显示正常

---

## 🎉 完成！

现在您可以正常使用体检报告分析系统，生成的PDF将完美支持中文显示！

如有任何问题，请查看详细文档或提交Issue。

