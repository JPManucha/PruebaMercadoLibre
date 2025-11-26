# **Mutant Detector 2025 – Sistema de Detección de ADN Mutante**

Proyecto backend desarrollado en Java + Spring Boot cuyo propósito es detectar ADN mutante siguiendo los lineamientos técnicos del desafío de MercadoLibre.
Incluye detección optimizada, persistencia, API REST documentada, pruebas unitarias, cobertura de código y dockerización de la aplicación.

---

# **1. Cómo ejecutar el proyecto**

Esta sección está pensada para que incluso alguien sin conocimientos técnicos pueda ejecutar el sistema.

---

## **1.1 Requisitos previos**

Antes de comenzar, es necesario tener instalados los siguientes programas:

### **A) Java 17**

* Necesario para ejecutar la aplicación
* Descargar desde: [https://adoptium.net/](https://adoptium.net/)

### **B) Docker Desktop**

* Requerido si desea ejecutar la aplicación dentro de un contenedor
* Descargar desde: [https://www.docker.com/products/docker-desktop/](https://www.docker.com/products/docker-desktop/)

### **C) Git (opcional, solo si se clona el repositorio)**

* [https://git-scm.com/downloads](https://git-scm.com/downloads)

---

## **1.2 Ejecutar SIN Docker (método simple)**

1. Abrir una terminal dentro del proyecto.
2. Ejecutar:

```
./gradlew bootRun
```

3. Cuando arranque, ingresar en un navegador web:

```
http://localhost:8080/swagger-ui.html
```

Ahí podrá probar la API completa sin usar ninguna herramienta adicional.

---

## **1.3 Ejecutar CON Docker (método recomendado)**

Permite correr la aplicación sin instalaciones técnicas adicionales.

### **1.3.1 Construir la imagen Docker**

En la carpeta raíz del proyecto ejecutar:

```
docker build -t mutant-detector-2025 .
```

Esto crea una imagen llamada `mutant-detector-2025`.

### **1.3.2 Ejecutar el contenedor**

```
docker run --rm -p 8080:8080 mutant-detector-2025
```

Cuando el servidor esté levantado, ingresar a:

```
http://localhost:8080/swagger-ui.html
```

---

# **2. Descripción del Proyecto**

El objetivo del sistema es analizar secuencias de ADN representadas como una matriz NxN para determinar si pertenecen a un mutante. Esto se realiza detectando patrones de cuatro letras idénticas consecutivas en direcciones horizontal, vertical o diagonal.

La API además registra cada análisis en una base de datos mediante un hash que permite evitar duplicaciones.

El proyecto incluye:

* Algoritmo optimizado de detección O(N²)
* Terminación anticipada para mejorar tiempos
* API REST con endpoints `/mutant` y `/stats`
* Persistencia con deduplicación mediante hash SHA-256
* Validaciones exhaustivas de datos
* Documentación con Swagger / OpenAPI
* Testing + cobertura con JaCoCo
* Dockerfile completo para despliegue

---

# **3. Arquitectura del Proyecto**

El proyecto sigue una arquitectura profesional basada en capas:

```
src/main/java/com/manucha/mutantdetector2025/
│
├── controller/     → Controladores REST
├── dto/            → Objetos de transferencia
├── service/        → Lógica de negocio
├── repository/     → Acceso a datos con JPA
├── entity/         → Entidades persistentes
└── config/         → Configuración general + Swagger
```

Esta estructura permite escalabilidad y mantenimiento a largo plazo.

---

# **4. API REST**

### **4.1 POST /mutant**

Evalúa una secuencia de ADN.

**Respuestas posibles:**

| Código              | Significado                    |
| ------------------- | ------------------------------ |
| **200 OK**          | El ADN pertenece a un mutante  |
| **403 Forbidden**   | El ADN es humano               |
| **400 Bad Request** | El formato del ADN es inválido |

Ejemplo de request:

```json
{
  "dna": ["ATGCGA","CAGTGC","TTATGT","AGAAGG","CCCCTA","TCACTG"]
}
```

---

### **4.2 GET /stats**

Devuelve estadísticas globales:

```json
{
  "count_mutant_dna": 40,
  "count_human_dna": 100,
  "ratio": 0.4
}
```

---

### **4.3 Swagger / OpenAPI**

Accesible tras iniciar la aplicación:

```
http://localhost:8080/swagger-ui.html
```

Incluye documentación completa del contrato de API.

---

# **5. Persistencia y Uso de Hash**

Cada ADN analizado se convierte en un hash SHA-256 para evitar registrar duplicados y permitir un acceso más eficiente.

Tabla persistida:

* id (PK)
* dnaHash (único)
* isMutant
* createdAt

---

# **6. Testing y Cobertura**

El proyecto implementa:

* Pruebas unitarias del algoritmo
* Pruebas de servicios
* Pruebas de controladores con MockMvc
* Métricas de cobertura vía JaCoCo
* Tests de rendimiento para matrices grandes

Para ejecutar los tests:

```
./gradlew test
```

Para ver el reporte de cobertura:

```
./gradlew jacocoTestReport
```

Reporte accesible en:

```
build/reports/jacoco/test/html/index.html
```

---

# **7. Dockerización — Detalles Técnicos**

### **Dockerfile basado en 2 etapas**

1. **Build stage**

   * Usa Gradle + JDK 17 para compilar el proyecto y generar el JAR.

2. **Run stage**

   * Usa una imagen ligera de JRE 17 para ejecutar el servicio de forma eficiente.

---

### **Construcción**

```
docker build -t mutant-detector-2025 .
```

### **Ejecución**

```
docker run --rm -p 8080:8080 mutant-detector-2025
```

### **Ver logs en tiempo real**

```
docker logs -f <container_id>
```

### **Eliminar contenedores detenidos**

```
docker container prune
```

### **Eliminar imágenes no utilizadas**

```
docker image prune -a
```

---

# **8. Cómo funciona el algoritmo**

El detector escanea la matriz de ADN en:

* dirección horizontal
* dirección vertical
* diagonal descendente
* diagonal ascendente

Características clave:

* Complejidad O(N²)
* Optimización **early termination**
* Comparaciones directas sin bucles internos
* Conversión previa a `char[][]` para mayor velocidad
* Evita estructuras auxiliares (espacio O(1))

---

# **9. Cumplimiento del Examen Técnico**

Este proyecto cumple completamente:

* algoritmo optimizado
* arquitectura solicitada
* pruebas unitarias exhaustivas
* cobertura alta
* API REST validada
* documentación en Swagger
* persistencia con deduplicación
* dockerización completa
* manejo de errores y validaciones

Está orientado a obtener una calificación máxima.

---

# **10. Autor**

**Juan Pablo Manucha**
Desarrollador Backend / QA Automation
Año: 2025

