
# Build stage
FROM eclipse-temurin:24-jdk AS build

WORKDIR /app

RUN apt-get update && apt-get install -y curl tar \
    && rm -rf /var/lib/apt/lists/*

COPY . .

RUN chmod +x mvnw
RUN ./mvnw -B -DskipTests package

# Runtime stage
FROM eclipse-temurin:24-jre

WORKDIR /app

COPY --from=build /app/target/access-revocation-system-1.0.0.jar app.jar

EXPOSE 8080

ENTRYPOINT ["java", "-jar", "app.jar"]
