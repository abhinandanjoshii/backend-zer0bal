FROM maven:3.9.3-eclipse-temurin-21 AS build
WORKDIR /app
COPY . .
RUN mvn clean package -DskipTests
FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --from=build /app/target/zer0balance-0.0.1-SNAPSHOT.jar zer0Balance-v1.0.jar
EXPOSE 9090
ENTRYPOINT ["java", "-jar", "zer0Balance-v1.0.jar"]
