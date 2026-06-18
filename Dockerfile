# 多阶段构建 Dockerfile
# 阶段1: 构建应用
FROM maven:3-eclipse-temurin-8 AS build
WORKDIR /app

# 复制 pom.xml 并下载依赖（利用 Docker 缓存）
COPY pom.xml .
RUN mvn dependency:go-offline -B

# 复制源代码
COPY src ./src

# 构建应用
RUN mvn clean package -DskipTests -B

# 阶段2: 运行应用
FROM eclipse-temurin:8-jre
WORKDIR /app

# 注意：不再需要安装系统字体，中文字体支持已通过 iText Asian (Maven依赖) 内置
# itext-asian 包含 STSong-Light 等中文字体，无需依赖系统字体

# 从构建阶段复制 jar 文件
COPY --from=build /app/target/*.jar app.jar

# 创建必要的目录
RUN mkdir -p /app/uploads /app/output /app/templates

# 暴露端口
EXPOSE 8080

# 设置时区
ENV TZ=Asia/Shanghai
RUN ln -snf /usr/share/zoneinfo/$TZ /etc/localtime && echo $TZ > /etc/timezone

# 启动应用
ENTRYPOINT ["java", "-jar", "-Djava.security.egd=file:/dev/./urandom", "app.jar"]

