FROM maven:3.9-eclipse-temurin-17 AS builder
WORKDIR /app

COPY pom.xml .
RUN mvn dependency:go-offline -B

COPY src ./src
RUN mvn package -DskipTests -B \
    && mvn dependency:copy-dependencies -DoutputDirectory=target/lib -B

FROM eclipse-temurin:17-jre
WORKDIR /app

COPY --from=builder /app/target/*.jar app.jar
COPY --from=builder /app/target/lib ./lib

EXPOSE 7070

ENTRYPOINT ["java", "-cp", "app.jar:lib/*", "com.github.OsBacanos.App"]
