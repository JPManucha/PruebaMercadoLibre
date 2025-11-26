# Etapa 1: build de la app con Gradle
FROM gradle:8.7-jdk17 AS builder

WORKDIR /home/gradle/project

# Copiamos todo el proyecto
COPY . .

# Construimos el jar sin correr tests (opcional: podés sacar -x test)
RUN gradle bootJar -x test

# Etapa 2: imagen liviana solo con el JAR
FROM eclipse-temurin:17-jre-alpine

WORKDIR /app

# Nombre por defecto del jar generado por Gradle:
# <nombre-proyecto>-<version>.jar
COPY --from=builder /home/gradle/project/build/libs/Mutant-Detector-2025-Manucha-1.0-SNAPSHOT.jar app.jar

EXPOSE 8080

ENTRYPOINT ["java","-jar","/app/app.jar"]
