# 体检报告智能分析系统

一个基于Spring Boot的前后端一体化项目，用于上传体检报告、调用大模型API进行分析，并生成专业的PDF格式报告。支持MySQL数据库存储历史记录，方便查看和管理历史分析结果。

## 功能特点

- 🏥 **智能分析**：基于大模型API对体检报告进行专业分析
- 📄 **文件上传**：支持TXT、PDF、DOC、DOCX格式的体检报告
- 📊 **报告生成**：自动生成包含分析结果的PDF文档
- 🎨 **美观界面**：现代化的Web界面，支持拖拽上传
- 🔒 **安全可靠**：文件安全处理，隐私保护
- 💾 **数据存储**：MySQL数据库存储历史记录和分析结果
- 📋 **历史管理**：支持查看、搜索、删除历史分析记录
- 🔍 **高级搜索**：按姓名、时间范围搜索历史记录

## 技术栈

- **后端**：Spring Boot 2.7.14
- **数据库**：MySQL 8.0
- **ORM**：Spring Data JPA + Hibernate
- **前端**：HTML5 + CSS3 + JavaScript
- **模板引擎**：Thymeleaf
- **文档处理**：iText7 + FlexMark + iText Asian (中文字体支持)
- **HTTP客户端**：Apache HttpClient
- **JSON处理**：Jackson + FastJSON
- **构建工具**：Maven
- **容器化**：Docker + Docker Compose

## 快速开始

### 1. 环境要求

- Java 8 或更高版本
- Maven 3.6 或更高版本
- MySQL 8.0 或更高版本

### 2. 数据库配置

#### 2.1 创建数据库

执行 `database_init.sql` 文件创建数据库和表：

```bash
mysql -u root -p < database_init.sql
```

#### 2.2 配置数据库连接

编辑 `src/main/resources/application.yml` 文件，配置数据库连接：

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/health_report_db?useUnicode=true&characterEncoding=utf8&useSSL=false&serverTimezone=Asia/Shanghai
    username: root
    password: your-mysql-password
    driver-class-name: com.mysql.cj.jdbc.Driver
  jpa:
    hibernate:
      ddl-auto: update
    show-sql: true
```

### 3. 配置API密钥

编辑 `src/main/resources/application.yml` 文件，配置您的大模型API：

```yaml
ai:
  api:
    url: https://api.openai.com/v1/chat/completions  # 您的API地址
    key: your-api-key-here                           # 您的API密钥
    model: gpt-3.5-turbo                             # 使用的模型
    max-tokens: 2000                                 # 最大token数
```

### 4. 编译运行

```bash
# 编译项目
mvn clean compile

# 运行项目
mvn spring-boot:run
```

### 5. 访问应用

打开浏览器访问：http://localhost:8080

## Docker 部署（推荐）

### 方式一：使用 Docker Compose（最简单）

1. **准备配置文件**

编辑 `application.yml` 配置AI API密钥：

```yaml
ai:
  api:
    url: https://api.openai.com/v1/chat/completions
    key: your-api-key-here
    model: gpt-3.5-turbo
```

2. **启动所有服务**

```bash
# 构建并启动
docker-compose up -d

# 查看日志
docker-compose logs -f

# 停止服务
docker-compose down
```

Docker Compose会自动启动：
- MySQL 8.0 数据库（端口3307）
- 体检报告分析系统（端口8080）

3. **访问应用**

打开浏览器访问：http://localhost:8080

### 方式二：使用构建脚本

**Windows系统：**
```bash
build-and-push.bat
```

**Linux/Mac系统：**
```bash
chmod +x build-and-push.sh
./build-and-push.sh
```

### Docker部署优势

✅ **环境一致性**：无需安装Java、Maven等开发环境
✅ **快速部署**：一键启动所有服务
✅ **中文字体支持**：内置iText Asian字体包，无需安装系统字体
✅ **数据持久化**：自动创建数据卷，数据不会丢失
✅ **易于维护**：容器化管理，便于更新和回滚

### PDF中文字体支持

本项目使用 **iText Asian 字体包**通过Maven依赖提供中文字体支持，具有以下特点：

- ✅ **跨平台兼容**：无需安装系统字体，适用于所有环境
- ✅ **Docker友好**：容器化部署无需额外配置
- ✅ **稳定可靠**：使用标准STSong-Light（宋体）字体
- ✅ **维护简单**：通过Maven管理，无需手动处理字体文件
- ✅ **文件体积小**：使用字体引用，不嵌入字体数据

详细说明请查看：[PDF中文字体支持说明.md](./PDF中文字体支持说明.md)

## 使用说明

1. **上传文件**：在网页界面点击或拖拽上传体检报告文件
2. **AI分析**：系统会自动调用大模型API对报告内容进行分析
3. **生成报告**：分析完成后，系统会自动生成PDF格式的分析报告并下载
4. **查看历史**：点击"查看历史记录"可以查看所有历史分析结果
5. **搜索记录**：在历史记录页面可以按姓名、时间范围搜索记录
6. **管理记录**：可以查看详情、下载报告、删除记录

## 项目结构

```
src/
├── main/
│   ├── java/com/example/
│   │   ├── HealthReportAnalyzerApplication.java    # 主启动类
│   │   ├── config/
│   │   │   └── AppConfig.java                     # 配置类
│   │   ├── controller/
│   │   │   └── HealthReportController.java        # 控制器
│   │   ├── dto/
│   │   │   ├── AiRequest.java                     # AI请求DTO
│   │   │   └── AiResponse.java                    # AI响应DTO
│   │   ├── entity/
│   │   │   └── HealthReport.java                  # 体检报告实体类
│   │   ├── repository/
│   │   │   └── HealthReportRepository.java        # 数据访问接口
│   │   └── service/
│   │       ├── AiService.java                     # AI服务
│   │       ├── PdfService.java                    # PDF生成服务
│   │       ├── FileService.java                   # 文件处理服务
│   │       └── HealthReportDbService.java         # 数据库服务
│   └── resources/
│       ├── application.yml                         # 配置文件
│       └── templates/
│           ├── index.html                          # 首页
│           ├── history.html                        # 历史记录页面
│           ├── report-detail.html                  # 报告详情页面
│           └── error.html                          # 错误页面
├── database_init.sql                               # 数据库初始化脚本
└── README.md                                       # 项目说明文档
```

## 配置说明

### 文件上传配置

```yaml
spring:
  servlet:
    multipart:
      max-file-size: 10MB      # 单个文件最大大小
      max-request-size: 10MB   # 请求最大大小
```

### 文件存储配置

```yaml
file:
  upload:
    path: ./uploads/           # 上传文件存储路径
    template:
      path: ./templates/       # 模板文件路径
```

## API接口

### 主要接口

- `GET /` - 首页
- `POST /upload` - 上传并分析体检报告
- `GET /history` - 历史记录页面
- `GET /report/{id}` - 查看报告详情
- `POST /report/{id}/delete` - 删除报告
- `GET /download/{fileName}` - 下载报告文件
- `GET /api/reports/latest` - 获取最新报告（API）
- `GET /api/reports/stats` - 获取统计信息（API）

### 搜索参数

历史记录页面支持以下搜索参数：
- `name` - 按姓名搜索
- `startDate` - 开始日期（格式：yyyy-MM-dd）
- `endDate` - 结束日期（格式：yyyy-MM-dd）
- `page` - 页码（从0开始）
- `size` - 每页大小

## 数据库表结构

### health_reports 表

| 字段名 | 类型 | 说明 |
|--------|------|------|
| id | BIGINT | 主键，自增 |
| original_filename | VARCHAR(255) | 原始文件名 |
| file_id | VARCHAR(255) | AI服务文件ID |
| report_file_path | VARCHAR(500) | 报告文件路径 |
| name | VARCHAR(100) | 姓名 |
| gender | VARCHAR(10) | 性别 |
| age | VARCHAR(20) | 年龄 |
| height | VARCHAR(20) | 身高 |
| weight | VARCHAR(20) | 体重 |
| blood_pressure | VARCHAR(50) | 血压 |
| contact | VARCHAR(100) | 联系方式 |
| address | VARCHAR(200) | 地址 |
| examination_date | VARCHAR(50) | 检查日期 |
| markdown_content | LONGTEXT | Markdown格式的分析结果 |
| created_at | DATETIME | 创建时间 |
| updated_at | DATETIME | 更新时间 |

## 注意事项

1. **数据库配置**：确保MySQL服务正常运行，数据库连接配置正确
2. **API密钥安全**：请妥善保管您的API密钥，不要提交到版本控制系统
3. **文件格式**：目前主要支持文本格式的体检报告，PDF等格式需要额外处理
4. **网络连接**：需要稳定的网络连接来调用大模型API
5. **存储空间**：确保有足够的磁盘空间存储上传的文件和生成的报告
6. **数据备份**：建议定期备份数据库，防止数据丢失
7. **PDF中文字体**：
   - ✅ 已通过iText Asian字体包解决Docker环境中文显示问题
   - ✅ 无需手动安装系统字体
   - ✅ Maven会自动下载所需字体依赖

## 开发计划

- [x] MySQL数据库集成
- [x] 历史记录管理
- [x] 搜索和分页功能
- [x] 报告详情页面
- [x] Docker容器化部署
- [x] PDF中文字体支持（iText Asian）
- [ ] 支持更多文件格式（PDF、图片等）
- [ ] 添加用户认证和权限管理
- [ ] 支持批量处理多个报告
- [ ] 添加报告模板自定义功能
- [ ] 集成更多AI模型选择
- [ ] 数据导出功能（Excel、CSV）
- [ ] 报告统计分析图表

## 许可证

MIT License

## 贡献

欢迎提交Issue和Pull Request来改进这个项目！ 