# --- Étape 1 : compilation ---
FROM maven:3-eclipse-temurin-25 AS build
WORKDIR /app

COPY pom.xml .
COPY src ./src

# Compile le projet en utilisant le cache persistant (et force IPv4 pour éviter les lenteurs réseau)
RUN --mount=type=cache,target=/root/.m2  mvn -B package -DskipTests -Djava.net.preferIPv4Stack=true -Dmaven.artifact.threads=10

# --- Étape 2 : exécution ---
FROM eclipse-temurin:25-jre
WORKDIR /app
COPY --from=build /app/target/*.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
