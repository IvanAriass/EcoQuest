# ── Stage 1: Build ────────────────────────────────────────────────────────────
FROM maven:3.9-eclipse-temurin-21 AS build

WORKDIR /app

# Descargar dependencias primero (cacheo de capas)
COPY pom.xml .
RUN mvn dependency:go-offline -q

# Compilar el proyecto
COPY src ./src
RUN mvn package -DskipTests -q

# ── Stage 2: Run ──────────────────────────────────────────────────────────────
FROM eclipse-temurin:21-jre-jammy

WORKDIR /app

COPY --from=build /app/target/aplicacion-0.0.1-SNAPSHOT.war app.war

# Directorio de imágenes subidas (en Render el disco es efímero)
RUN mkdir -p /app/imagenes/usuarios /app/imagenes/comunidades /app/imagenes/eventos /app/imagenes/productos

# Ajuste de memoria para planes gratuitos (512 MB)
ENV JAVA_TOOL_OPTIONS="-XX:MaxRAMPercentage=75.0"

EXPOSE 9000

ENTRYPOINT ["java", "-jar", "app.war"]
