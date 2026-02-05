FROM maven:3.9-eclipse-temurin-17-alpine AS build
WORKDIR /app
COPY . .
# Build .jar và bỏ qua test để deploy nhanh hơn
RUN mvn clean package -DskipTests

# --- Giai đoạn 2: Run ---
FROM eclipse-temurin:17-jdk-alpine
WORKDIR /app
COPY --from=build /app/target/*.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
