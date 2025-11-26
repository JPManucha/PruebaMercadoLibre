Mutant Detector 2025

Sistema de Análisis Genético Basado en Secuencias de ADN – Implementación Optimizada conforme a criterios de MercadoLibre

1. Introducción

El presente proyecto implementa un servicio de análisis genético orientado a la detección temprana de individuos mutantes mediante el procesamiento de secuencias de ADN.
Fue desarrollado siguiendo los lineamientos del desafío técnico de MercadoLibre, incorporando principios de alta disponibilidad, robustez, performance, testabilidad, observabilidad y mantenibilidad, aspectos esenciales para sistemas productivos de análisis masivo.

El sistema expone una API REST que recibe una matriz de ADN, valida su estructura, ejecuta un algoritmo altamente optimizado de detección de mutantes y registra los resultados en una base de datos transaccional en memoria.

Este documento describe detalladamente la arquitectura, decisiones técnicas, instrucciones de ejecución, componentes internos, modelo de datos, endpoints y suite de pruebas. También incluye los pasos para ejecutar la aplicación en un contenedor Docker.

2. Cómo ejecutar el sistema (guía para cualquier usuario)

Estas instrucciones permiten ejecutar el sistema incluso sin conocimientos previos de programación.

2.1. Requisitos mínimos

Java 17 o superior
https://adoptium.net

Git (opcional, para clonar el repositorio)

Sistema operativo: Windows, Linux o macOS

Gradle se encuentra embebido en el proyecto (gradlew), por lo que no es necesario instalar Gradle por separado.

2.2. Obtención del proyecto
Opción 1 – Descarga directa

Ingresar al repositorio en GitHub.

Seleccionar Code → Download ZIP.

Extraer el archivo ZIP en una carpeta del equipo.

Opción 2 – Clonado con Git
git clone https://github.com/usuario/Mutant-Detector-2025-Manucha.git

2.3. Ejecución local sin Docker

Ubicarse en la carpeta raíz del proyecto (donde está el archivo build.gradle) y ejecutar:

Windows (PowerShell o CMD):
.\gradlew.bat bootRun

Linux / macOS:
./gradlew bootRun


Cuando la aplicación termine de iniciar, aparecerá un mensaje similar a:

Started MutantDetectorApplication in X seconds


La API estará disponible en:

http://localhost:8080

2.4. Documentación interactiva (Swagger)

Con la aplicación en ejecución, se puede acceder a la documentación y probar la API desde:

http://localhost:8080/swagger-ui.html

3. Descripción funcional del sistema

El análisis genético implementado se basa en la detección de secuencias de cuatro letras iguales en una matriz NxN de ADN.
Los caracteres válidos son:

A (Adenina)

T (Timina)

C (Citosina)

G (Guanina)

Una muestra es considerada mutante si se detectan al menos dos secuencias válidas de cuatro caracteres iguales consecutivos en alguna de las siguientes direcciones:

Horizontal

Vertical

Diagonal ascendente

Diagonal descendente

El sistema también valida:

Que la matriz sea cuadrada (NxN)

Que no existan filas nulas

Que todas las filas tengan la misma longitud

Que el tamaño mínimo sea 4x4

Que únicamente se utilicen caracteres A, T, C y G

4. Arquitectura del sistema

El proyecto adopta una arquitectura multicapa típica de aplicaciones empresariales con Spring Boot.

Estructura principal de paquetes:

src/main/java/com.manucha.mutantdetector2025
│
├── controller/     → Controladores REST (exposición de endpoints)
├── dto/            → Objetos de transferencia (requests/responses)
├── service/        → Lógica de negocio y algoritmo de detección
├── validation/     → Validaciones custom con Bean Validation
├── repository/     → Acceso a datos (Spring Data JPA)
├── entity/         → Entidades JPA persistentes
├── exception/      → Manejo global de excepciones
└── config/         → Configuración (Swagger/OpenAPI, etc.)

4.1. Patrones y principios utilizados

Separación clara de responsabilidades por capas.

Inyección de dependencias mediante Spring (@Service, @Repository, @RequiredArgsConstructor).

DTO Pattern para desacoplar API externa de entidades de persistencia.

Repository Pattern sobre Spring Data JPA.

Validaciones centralizadas mediante Bean Validation + validadores personalizados.

Principios SOLID, con especial énfasis en responsabilidad única y bajo acoplamiento.

5. Algoritmo de detección

El componente MutantDetector implementa la lógica central para determinar si un ADN es mutante.

5.1. Optimizaciones implementadas

Conversión de String[] a char[][] para acceso directo O(1).

Único recorrido de la matriz (doble bucle row/col) realizando todas las verificaciones necesarias.

Early termination: la búsqueda finaliza inmediatamente al detectar más de una secuencia válida.

Comparaciones directas sin bucles internos adicionales, reduciendo sobrecarga.

Verificación de límites previa a cada búsqueda (horizontal, vertical, diagonales).

Complejidad espacial O(1), manteniendo únicamente la matriz y contadores.

5.2. Complejidad temporal

Mejor caso cercano a O(N) cuando el ADN es mutante y las secuencias se detectan tempranamente.

Peor caso O(N²) cuando la matriz debe recorrerse completa y no se encuentran suficientes secuencias.

6. Persistencia y modelo de datos

El almacenamiento se implementa sobre una base de datos en memoria H2.

6.1. Entidad principal

Tabla dna_records:

id (Long, PK, autogenerado)

dna_hash (String, único, no nulo, hash SHA-256 de la secuencia)

is_mutant (boolean, no nulo)

created_at (timestamp, no nulo)

6.2. Estrategia de deduplicación

Antes de analizar una secuencia, el servicio:

Calcula un hash SHA-256 a partir de la concatenación de las filas de ADN.

Consulta el repositorio (DnaRecordRepository.findByDnaHash).

Si la secuencia ya fue analizada, devuelve el resultado almacenado.

Si no existe registro, ejecuta el algoritmo de detección, persiste el resultado y retorna la respuesta.

Esta estrategia evita trabajo duplicado y reduce el impacto de análisis repetitivos.

7. Endpoints de la API
   7.1. POST /mutant

Analiza una secuencia de ADN para determinar si pertenece a un mutante.

Request (JSON):

{
"dna": ["ATGCGA","CAGTGC","TTATGT","AGAAGG","CCCCTA","TCACTG"]
}


Respuestas:

200 OK → El ADN es mutante.

403 Forbidden → El ADN es humano (no mutante).

400 Bad Request → Error de validación (matriz no cuadrada, caracteres inválidos, etc.).

7.2. GET /stats

Retorna estadísticas agregadas de los análisis realizados.

Respuesta de ejemplo:

{
"count_mutant_dna": 40,
"count_human_dna": 100,
"ratio": 0.4
}

8. Validaciones y manejo de errores

Validación estructural y de contenido de la matriz ADN mediante anotaciones de Bean Validation y un validador custom (@ValidDnaSequence).

Manejo de excepciones centralizado en un GlobalExceptionHandler anotado con @RestControllerAdvice.

Respuestas de error estandarizadas a través de un DTO ErrorResponse, incluyendo:

timestamp

código HTTP

error genérico

mensaje detallado

path del endpoint

9. Pruebas automatizadas y cobertura

El proyecto incluye una suite de pruebas que cubre:

Algoritmo de detección (MutantDetectorTest).

Servicios, incluyendo lógica de negocio y persistencia.

Controladores REST con MockMvc (tests de integración).

Validaciones y manejo de excepciones.

Pruebas de performance para matrices grandes.

9.1. Ejecución de las pruebas
./gradlew test

9.2. Reporte de cobertura con JaCoCo

Después de ejecutar los tests:

./gradlew jacocoTestReport


El reporte HTML se genera en:

build/reports/jacoco/test/html/index.html

10. Construcción de un JAR ejecutable

Para generar el artefacto:

./gradlew build


El archivo resultante se ubicará en:

build/libs/


Puede ejecutarse con:

java -jar Mutant-Detector-2025-Manucha-1.0-SNAPSHOT.jar

11. Dockerización y despliegue en contenedor

El proyecto incluye un Dockerfile con multi-stage build que permite construir y ejecutar la aplicación dentro de un contenedor ligero, sin requerir Java ni Gradle instalados en la máquina host (solo Docker).

11.1. Requisitos

Docker instalado y en ejecución

En Windows: Docker Desktop

En Linux: Docker Engine

En macOS: Docker Desktop

Para verificar que Docker está disponible:

docker version

11.2. Estructura del Dockerfile (resumen conceptual)

El Dockerfile está compuesto por dos etapas:

Etapa de build

Imagen base: gradle:8.7-jdk17

Copia el código fuente.

Ejecuta gradle bootJar -x test para compilar y generar el JAR sin correr tests (se supone que los tests ya se ejecutaron en el pipeline o localmente).

Etapa de runtime

Imagen base: eclipse-temurin:17-jre-alpine (ligera, solo JRE).

Copia el JAR generado desde la etapa anterior.

Define el comando de inicio: java -jar app.jar.

Esto produce una imagen final optimizada, reduciendo tamaño y superficie de ataque.

11.3. Construcción de la imagen Docker

Ubicarse en la carpeta raíz del proyecto (donde se encuentra el Dockerfile) y ejecutar:

docker build -t mutant-detector-2025-manucha .


-t mutant-detector-2025-manucha define el nombre de la imagen.

El punto (.) indica que el contexto de build es el directorio actual.

Al finalizar, se podrá ver la imagen con:

docker images

11.4. Ejecución de la aplicación en Docker

Para iniciar un contenedor basado en la imagen generada:

docker run --rm -p 8080:8080 mutant-detector-2025-manucha


Explicación de parámetros:

--rm → elimina el contenedor automáticamente al detenerlo.

-p 8080:8080 → mapea el puerto 8080 del contenedor al puerto 8080 de la máquina host.

mutant-detector-2025-manucha → nombre de la imagen construida en el paso anterior.

Una vez que el contenedor esté en ejecución, la API estará disponible en:

http://localhost:8080


Y la documentación Swagger en:

http://localhost:8080/swagger-ui.html

11.5. Ejecución en segundo plano (modo daemon)

Para ejecutar el contenedor en background:

docker run -d -p 8080:8080 --name mutant-detector mutant-detector-2025-manucha


-d → modo detach (segundo plano).

--name mutant-detector → asigna un nombre fácil al contenedor.

Verificar su estado:

docker ps


Ver logs:

docker logs mutant-detector


Detener el contenedor:

docker stop mutant-detector

11.6. Limpieza y mantenimiento

Eliminar contenedores detenidos:

docker container prune


Eliminar la imagen generada (si fuera necesario):

docker rmi mutant-detector-2025-manucha

12. Lineamientos de calidad y buenas prácticas

El proyecto sigue lineamientos profesionales:

Principios SOLID aplicados en servicios y componentes de negocio.

Código organizado y legible, con nombres descriptivos y métodos cohesivos.

Arquitectura limpia y desacoplada por capas.

Uso de Lombok para reducir código boilerplate manteniendo claridad.

Uso de OpenAPI 3 para describir la API de manera formal.

Test coverage elevado, priorizando la capa de servicio y el algoritmo de detección.

13. Conclusiones

El sistema Mutant Detector 2025 constituye una solución robusta, documentada y alineada con prácticas corporativas para aplicaciones backend con Spring Boot.
La incorporación de pruebas, Docker, documentación Swagger y un algoritmo optimizado lo hacen apto para escenarios de evaluación técnica, capacitación o como base para evoluciones futuras del dominio.
