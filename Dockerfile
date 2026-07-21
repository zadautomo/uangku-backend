# Stage 1: Build aplikasi Spring Boot
FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /app
COPY . .
RUN mvn clean package -DskipTests -f app/app/pom.xml

# Stage 2: Run aplikasi
FROM eclipse-temurin:17-jre
WORKDIR /app
COPY --from=build /app/app/app/target/*.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]