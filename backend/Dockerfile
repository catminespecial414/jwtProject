# 使用 Java17 运行时环境
FROM eclipse-temurin:17-jre

# 设置工作目录
WORKDIR /app

# 复制 SpringBoot jar 包
COPY target/backend-0.0.1-SNAPSHOT.jar app.jar

# 暴露端口
EXPOSE 8080

# 启动 SpringBoot
ENTRYPOINT ["java","-jar","app.jar","--spring.profiles.active=docker"]
