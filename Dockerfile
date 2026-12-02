# ==========================================================
# Dockerfile: instrucciones para que Render arme y ejecute el proyecto
# ==========================================================

# ETAPA 1: COMPILA EL PROYECTO (Maven + Java 21) Y GENERA EL .JAR
FROM maven:3.9-eclipse-temurin-21 AS construccion
WORKDIR /app
COPY pom.xml .
COPY src ./src
RUN mvn -q clean package -DskipTests

# ETAPA 2: SOLO EJECUTA EL .JAR (imagen mas liviana, sin Maven)
FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --from=construccion /app/target/SpringDataFinal-0.0.1-SNAPSHOT.jar app.jar
EXPOSE 8080
# -Xmx300m: limita la memoria, porque el plan gratis de Render tiene 512 MB
ENTRYPOINT ["java", "-Xmx300m", "-jar", "app.jar"]
