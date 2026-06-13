# ============================================
# XMusic Backend — 多阶段 Docker 构建
# ============================================
# 阶段 1: Azul Zulu JDK 21 + Maven 编译
# 阶段 2: Azul Zulu JRE 21 运行时（Alpine 瘦镜像）
# ============================================

# ---------- 阶段 1: 构建 ----------
FROM azul/zulu-openjdk-alpine:21 AS builder

WORKDIR /build

# 安装 Maven
RUN apk add --no-cache maven

# 先复制根 POM + Backend POM，利用 Docker 缓存层加速
COPY pom.xml ./
COPY Backend/pom.xml Backend/

# 预下载依赖（利用缓存）
RUN mvn dependency:go-offline -pl Backend -am -B

# 复制源码
COPY Backend/src Backend/src/

# 编译打包（跳过测试，测试需要数据库）
RUN mvn package -pl Backend -am -DskipTests -B

# ---------- 阶段 2: 运行时 ----------
FROM azul/zulu-openjdk-alpine:21-jre-headless

WORKDIR /app

# 创建非 root 用户
RUN addgroup -S xmusic && adduser -S xmusic -G xmusic

# 从构建阶段复制 JAR
COPY --from=builder /build/Backend/target/*.jar app.jar

# 切换到非 root 用户
USER xmusic

EXPOSE 8080

# JVM 参数（可根据内存调整）
ENV JAVA_OPTS="-Xms256m -Xmx512m -XX:+UseG1GC -XX:MaxGCPauseMillis=200"

ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar app.jar"]
