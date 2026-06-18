# PDF中文字体支持说明

## 问题背景

在Docker容器中部署应用时，生成的PDF文件无法显示中文。这是因为Docker容器中通常不包含中文字体，而原先的实现依赖系统字体。

## 解决方案

通过Maven依赖引入iText Asian字体包，内置中文字体支持，无需依赖系统字体。

## 修改内容

### 1. pom.xml 添加依赖

在`pom.xml`中添加了iText Asian字体包依赖：

```xml
<!-- iText Asian字体支持 - 包含中文字体 -->
<dependency>
    <groupId>com.itextpdf</groupId>
    <artifactId>itext-asian</artifactId>
    <version>5.2.0</version>
</dependency>
```

### 2. PdfService.java 修改字体加载逻辑

**修改前：**
- 使用`fontProvider.addSystemFonts()`依赖系统字体
- Docker容器中缺少中文字体导致显示异常

**修改后：**
- 使用iText Asian字体包中的`STSong-Light`（简体中文宋体）
- 使用`UniGB-UCS2-H`编码支持中文
- 添加备用字体`STSongStd-Light`作为降级方案
- 不再依赖系统字体，确保Docker环境中稳定运行

## 支持的字体

iText Asian字体包提供以下CJK（中日韩）字体：

### 简体中文
- **STSong-Light** - 宋体（当前使用）
- **STSongStd-Light** - 宋体标准版（备用）

### 繁体中文
- MSung-Light - 明体
- MHei-Medium - 黑体

### 日文
- HeiseiMin-W3 - 平成明朝
- HeiseiKakuGo-W5 - 平成角哥特

### 韩文
- HYGoThic-Medium - 韩文哥特体
- HYSMyeongJo-Medium - 韩文明体

## 使用方法

### 本地开发

1. 确保Maven依赖已安装：
```bash
mvn clean install
```

2. 运行应用：
```bash
mvn spring-boot:run
```

3. 生成的PDF将自动使用内置中文字体

### Docker部署

1. 重新构建Docker镜像：
```bash
docker build -t health-report-analyzer:latest .
```

2. 运行容器：
```bash
docker-compose up -d
```

3. 生成的PDF将正确显示中文内容

## 技术细节

### 字体加载流程

1. 创建`FontProvider`实例
2. 添加标准PDF字体
3. 使用`PdfFontFactory.createFont()`加载STSong-Light字体
   - 字体名称：`STSong-Light`
   - 编码：`UniGB-UCS2-H`（支持简体中文）
   - 嵌入策略：`PREFER_NOT_EMBEDDED`（优先不嵌入，减小文件大小）
4. 将字体添加到`FontProvider`
5. 配置`ConverterProperties`使用该字体提供器

### 编码说明

- **UniGB-UCS2-H**: 简体中文Unicode编码，支持GB2312-80字符集
- **UniCNS-UCS2-H**: 繁体中文Unicode编码
- **UniJIS-UCS2-H**: 日文Unicode编码
- **UniKS-UCS2-H**: 韩文Unicode编码

### 字体嵌入策略

- **PREFER_NOT_EMBEDDED**: 优先不嵌入字体，仅引用字体名称
  - 优点：PDF文件体积小
  - 缺点：阅读器需要有对应字体
  - iText Asian字体包是标准字体，大多数PDF阅读器都支持

- **FORCE_EMBEDDED**: 强制嵌入字体到PDF
  - 优点：保证任何阅读器都能正确显示
  - 缺点：PDF文件体积较大

## 优势

1. **跨平台兼容性**：无需安装系统字体，适用于所有环境
2. **Docker友好**：容器化部署无需额外配置
3. **稳定可靠**：使用标准字体库，避免字体缺失问题
4. **维护简单**：通过Maven管理，无需手动安装字体文件
5. **文件体积小**：使用标准字体引用，不嵌入字体数据

## 验证方法

生成PDF后，检查：
1. 中文字符是否正确显示
2. 字体是否清晰美观
3. 表格中的中文是否正常显示
4. 各级标题中的中文是否正确渲染

## 故障排查

如果PDF仍然无法显示中文：

1. **检查日志**：查看应用日志中的字体加载信息
   - 成功：`成功加载中文字体：STSong-Light`
   - 失败：`加载中文字体失败，PDF可能无法正确显示中文`

2. **检查Maven依赖**：
```bash
mvn dependency:tree | grep itext-asian
```
应该显示：
```
[INFO] +- com.itextpdf:itext-asian:jar:5.2.0:compile
```

3. **重新构建**：
```bash
mvn clean package
```

4. **重建Docker镜像**：
```bash
docker-compose down
docker rmi health-report-analyzer:latest
docker-compose build --no-cache
docker-compose up -d
```

## 更新日期

2025-10-14

## 作者

Health Report Analyzer Team

