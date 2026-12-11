# syntax=docker/dockerfile:1
# Contenedor atlas-backend: API Spring Boot 4 (Java 21).

# ---- Etapa 1: compilar el JAR con Maven ----
# Las puertas de calidad (Spotless, Checkstyle, PMD, SpotBugs, pruebas) corren en el pipeline;
# aquí solo se empaqueta para que la imagen se construya rápido.
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /app
COPY pom.xml checkstyle.xml pmd-ruleset.xml spotbugs-exclude.xml ./
RUN mvn -q -B dependency:go-offline -DskipTests || true
COPY src ./src
RUN mvn -q -B -DskipTests -Dspotless.skip=true -Dcheckstyle.skip=true package

# ---- Etapa 2: imagen final mínima y sin root ----
# Alpine + JRE 21: superficie de ataque reducida. Se aplican los parches del sistema operativo
# disponibles al construir (Trivy exige 0 CVE HIGH/CRITICAL del SO).
FROM eclipse-temurin:21-jre-alpine
RUN apk upgrade --no-cache && addgroup -S app && adduser -S app -G app
WORKDIR /app
COPY --from=build /app/target/atlas-backend-2.0.0.jar app.jar
USER app
ENV TZ=America/Santiago
EXPOSE 8080
HEALTHCHECK --interval=10s --timeout=3s --start-period=40s --retries=12 \
  CMD wget -qO- http://localhost:8080/actuator/health | grep -q '"UP"' || exit 1
ENTRYPOINT ["java", "-XX:MaxRAMPercentage=75", "-jar", "app.jar"]
