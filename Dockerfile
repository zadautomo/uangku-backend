# Stage 1: Build
FROM maven:3.9-eclipse-temurin-25-noble AS build
WORKDIR /workspace
COPY . .
WORKDIR /workspace/app/app
RUN mvn clean package -DskipTests

# Stage 2: Run
FROM eclipse-temurin:25-jre-noble
WORKDIR /app
COPY --from=build /workspace/app/app/target/*.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]