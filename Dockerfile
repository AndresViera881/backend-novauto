# =====================================================================
# NOVAUTO ERP — Backend (Spring Boot) · Dockerfile multi-stage
# =====================================================================

# ---------- Etapa 1: build ----------
# Usamos una imagen con Maven + JDK 21 para compilar y empaquetar el JAR.
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /app

# Copiamos primero el pom para aprovechar la caché de capas de Docker:
# si el pom no cambia, no se vuelven a descargar dependencias.
COPY pom.xml .
RUN mvn -B dependency:go-offline

# Ahora el código fuente y empaquetamos (saltando tests en la imagen;
# los tests se corren en CI, no al construir la imagen de despliegue).
COPY src ./src
RUN mvn -B clean package -DskipTests

# ---------- Etapa 2: runtime ----------
# Imagen ligera con solo el JRE 21 para ejecutar el JAR.
FROM eclipse-temurin:21-jre-alpine AS runtime
WORKDIR /app

# Usuario no-root por seguridad (buena práctica en contenedores).
RUN addgroup -S novauto && adduser -S novauto -G novauto

# Copiamos el JAR construido en la etapa anterior.
COPY --from=build /app/target/*.jar app.jar

# Puerto de la API.
EXPOSE 8080
USER novauto

# Arranque. Las variables de entorno (DB_URL, JWT_SECRET, Cloudinary...)
# se inyectan desde docker-compose o el orquestador.
ENTRYPOINT ["java", "-jar", "app.jar"]
