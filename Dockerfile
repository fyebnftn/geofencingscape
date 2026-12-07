FROM maven:3.9-eclipse-temurin-21-noble AS build
WORKDIR /app

COPY pom.xml ./
COPY src ./src
RUN mvn clean package -DskipTests

# Runtime Wolfi/Chainguard: base minimitzada i orientada a reduir CVEs.
FROM cgr.dev/chainguard/jre:latest
WORKDIR /app

COPY --from=build /app/target/*.jar app.jar

EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
