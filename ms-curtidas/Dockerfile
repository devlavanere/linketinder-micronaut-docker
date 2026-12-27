# Estágio 1: Build do Fat JAR com Gradle 8 + JDK 17 pré-instalados
FROM gradle:8-jdk17 AS builder
WORKDIR /app

COPY gradle.properties settings.gradle build.gradle ./
COPY src ./src
RUN gradle shadowJar -x test --no-daemon

# Estágio 2: Imagem final leve apenas com JRE 17
FROM eclipse-temurin:17-jre-alpine
WORKDIR /app

COPY --from=builder /app/build/libs/*-all.jar app.jar

ENV JAVA_OPTS="-Xms64m -Xmx256m"
ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar app.jar"]
