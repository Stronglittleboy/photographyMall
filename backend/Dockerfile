# 使用预构建的Maven+JDK镜像
FROM maven:3.9.6-eclipse-temurin-17

WORKDIR /app

# 复制项目文件
COPY pom.xml .
COPY src ./src

# 构建应用
RUN mvn clean package -DskipTests

# 运行应用
EXPOSE 8080
CMD ["java", "-jar", "target/photography-shop-1.0.0.jar"]