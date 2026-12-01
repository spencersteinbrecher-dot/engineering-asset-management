
FROM maven:3.9.5-eclipse-temurin-17 AS build

WORKDIR /app

COPY pom.xml .

RUN mvn -B dependency:go-offline

COPY src ./src

RUN mvn -B clean package -DskipTests

FROM eclipse-temurin:17-jre

WORKDIR /app

RUN groupadd --system appgroup \
    && useradd --system --gid appgroup appuser

COPY --from=build \
    /app/target/engineering-asset-management-1.0.0-SNAPSHOT.jar \
    /app/application.jar

USER appuser

EXPOSE 8080

ENTRYPOINT ["java", "-jar", "/app/application.jar"]
