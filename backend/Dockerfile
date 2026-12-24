# ---------- Stage 1: build the jar ----------
FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /app
# Copy the pom first so Docker caches the dependency download between builds.
COPY pom.xml .
RUN mvn -B -q dependency:go-offline
COPY src ./src
# Tests run separately with "mvn test"; the image build only packages the app.
RUN mvn -B -q clean package -DskipTests

# ---------- Stage 2: small runtime image ----------
FROM eclipse-temurin:17-jre-alpine
WORKDIR /app
RUN addgroup -S app && adduser -S app -G app
COPY --from=build /app/target/prepdeploy-backend.jar app.jar
USER app
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
