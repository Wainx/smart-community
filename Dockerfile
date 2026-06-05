# ============================================
# 智慧社区平台 - Dockerfile
# ============================================

# 基础镜像：使用 Eclipse Temurin JDK 17
FROM eclipse-temurin:17-jdk-alpine AS builder

# 设置工作目录
WORKDIR /app

# 复制 Maven 配置和源代码
COPY pom.xml .
COPY src ./src

# 安装 Maven
RUN apk add --no-cache maven

# 打包应用（跳过测试）
RUN mvn clean package -DskipTests -Dmaven.repo.local=/app/.m2/repository

# ============================================
# 运行阶段：使用精简的 JRE 镜像
# ============================================
FROM eclipse-temurin:17-jre-alpine

# 设置工作目录
WORKDIR /app

# 创建上传目录
RUN mkdir -p /app/uploads

# 从构建阶段复制 JAR 文件
COPY --from=builder /app/target/*.jar app.jar

# 暴露端口
EXPOSE 8080

# JVM 参数优化
ENV JAVA_OPTS="-Xms256m -Xmx512m -XX:+UseG1GC -XX:+HeapDumpOnOutOfMemoryError"

# 启动应用
ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar app.jar"]
