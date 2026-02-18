# Challenge Intuit - ABM Clientes

Aplicación REST API desarrollada con Spring Boot para la gestión de clientes (ABM - Alta, Baja, Modificación). Este proyecto implementa un sistema completo de administración de clientes con validaciones, búsqueda mediante stored procedures, y documentación API interactiva.

## 📋 Tabla de Contenidos

- [Características](#-características)
- [Stack Tecnológico](#-stack-tecnológico)
- [Prerrequisitos](#-prerrequisitos)
- [Instalación](#-instalación)
- [Configuración](#-configuración)
- [Ejecución](#-ejecución)
- [API Endpoints](#-api-endpoints)
- [Documentación API](#-documentación-api)
- [Estructura del Proyecto](#-estructura-del-proyecto)
- [Base de Datos](#-base-de-datos)
- [Testing](#-testing)
- [Monitoreo y Logging](#-monitoreo-y-logging)

## ✨ Características

- **CRUD Completo**: Crear, leer, actualizar y eliminar clientes
- **Búsqueda Avanzada**: Búsqueda de clientes por nombre/apellido mediante stored procedures
- **Validaciones**: Validación de datos de entrada con Bean Validation
- **Documentación API**: Swagger/OpenAPI integrado para documentación interactiva
- **Múltiples Bases de Datos**: Soporte para H2 (desarrollo) y MySQL (producción)
- **Manejo de Errores**: Manejo centralizado de excepciones
- **Monitoreo**: Integración con Sentry para tracking de errores
- **Testing**: Suite de tests unitarios e integración con cobertura de código
- **CORS**: Configuración CORS para acceso desde cualquier origen

## 🛠 Stack Tecnológico

- **Java 21**
- **Spring Boot 3.2.0**
- **Spring Data JPA**
- **Spring Validation**
- **H2 Database** (desarrollo)
- **MySQL** (producción)
- **Lombok**
- **SpringDoc OpenAPI** (Swagger UI)
- **Sentry** (monitoreo de errores)
- **Maven**
- **JaCoCo** (cobertura de código)

## 📦 Prerrequisitos

Antes de comenzar, asegúrate de tener instalado:

- **Java 21** o superior
- **Maven 3.6+**
- **MySQL 8.0+** (opcional, solo si usas MySQL en lugar de H2)

## 🚀 Instalación

1. **Clonar el repositorio** (si aplica):
   ```bash
   git clone <repository-url>
   cd intuit
   ```

2. **Compilar el proyecto**:
   ```bash
   mvn clean install
   ```

## ⚙️ Configuración

### Configuración de Base de Datos

El proyecto está configurado para usar **H2** (base de datos en memoria) por defecto para desarrollo. La configuración se encuentra en `src/main/resources/application.properties`.

#### H2 (Desarrollo - Por Defecto)

La configuración H2 ya está activa y lista para usar. No requiere configuración adicional.

- **URL**: `jdbc:h2:mem:intuitdb`
- **Usuario**: `sa`
- **Contraseña**: (vacía)
- **Consola H2**: http://localhost:8080/h2-console

#### MySQL (Producción)

Para usar MySQL, descomenta las líneas correspondientes en `application.properties` y comenta la configuración de H2:

```properties
# Comentar configuración H2
#spring.datasource.url=jdbc:h2:mem:intuitdb
#spring.datasource.driverClassName=org.h2.Driver
#spring.datasource.username=sa
#spring.datasource.password=
#spring.jpa.database-platform=org.hibernate.dialect.H2Dialect

# Descomentar configuración MySQL
spring.datasource.url=jdbc:mysql://localhost:3306/intuit_db?createDatabaseIfNotExist=true&useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true&allowMultiQueries=true
spring.datasource.driverClassName=com.mysql.cj.jdbc.Driver
spring.datasource.username=root
spring.datasource.password=tu_password
spring.jpa.database-platform=org.hibernate.dialect.MySQL8Dialect
```

### Configuración de Sentry (Opcional)

Para habilitar el monitoreo de errores con Sentry:

1. Obtén tu DSN desde https://sentry.io
2. Configura la variable de entorno:
   ```bash
   export SENTRY_DSN=tu_dsn_aqui
   export SENTRY_ENVIRONMENT=production
   ```

O edita directamente en `application.properties`:
```properties
sentry.dsn=tu_dsn_aqui
sentry.environment=production
```

## ▶️ Ejecución

### Ejecutar la aplicación

```bash
mvn spring-boot:run
```

O si prefieres ejecutar el JAR compilado:

```bash
java -jar target/intuit-0.0.1-SNAPSHOT.jar
```

La aplicación estará disponible en: **http://localhost:8080**

## 📡 API Endpoints

### Base URL
```
http://localhost:8080/api/clientes
```

### Endpoints Disponibles

| Método | Endpoint | Descripción |
|--------|----------|-------------|
| `GET` | `/api/clientes` | Obtener todos los clientes |
| `GET` | `/api/clientes/{id}` | Obtener un cliente por ID |
| `GET` | `/api/clientes/search?q={nombre}` | Buscar clientes por nombre/apellido |
| `POST` | `/api/clientes` | Crear un nuevo cliente |
| `PUT` | `/api/clientes/{id}` | Actualizar un cliente existente |
| `DELETE` | `/api/clientes/{id}` | Eliminar un cliente |

### Ejemplos de Uso

#### 1. Obtener todos los clientes
```bash
curl http://localhost:8080/api/clientes
```

#### 2. Obtener un cliente por ID
```bash
curl http://localhost:8080/api/clientes/1
```

#### 3. Buscar clientes por nombre
```bash
curl "http://localhost:8080/api/clientes/search?q=Juan"
```

#### 4. Crear un nuevo cliente
```bash
curl -X POST http://localhost:8080/api/clientes \
  -H "Content-Type: application/json" \
  -d '{
    "nombre": "Juan",
    "apellido": "Pérez",
    "razonSocial": "JP Servicios SRL",
    "cuit": "20-12345678-9",
    "fechaNacimiento": "1985-06-15",
    "telefonoCelular": "1165874210",
    "email": "juan.perez@example.com"
  }'
```

#### 5. Actualizar un cliente
```bash
curl -X PUT http://localhost:8080/api/clientes/1 \
  -H "Content-Type: application/json" \
  -d '{
    "nombre": "Juan Carlos",
    "apellido": "Pérez",
    "razonSocial": "JP Servicios SRL",
    "cuit": "20-12345678-9",
    "fechaNacimiento": "1985-06-15",
    "telefonoCelular": "1165874210",
    "email": "juan.perez@example.com"
  }'
```

#### 6. Eliminar un cliente
```bash
curl -X DELETE http://localhost:8080/api/clientes/1
```

### Modelo de Datos (ClienteDTO)

```json
{
  "id": 1,
  "nombre": "Juan",
  "apellido": "Pérez",
  "razonSocial": "JP Servicios SRL",
  "cuit": "20-12345678-9",
  "fechaNacimiento": "1985-06-15",
  "telefonoCelular": "1165874210",
  "email": "juan.perez@example.com"
}
```

### Validaciones

- **nombre**: Obligatorio, máximo 100 caracteres
- **apellido**: Obligatorio, máximo 100 caracteres
- **razonSocial**: Obligatorio, máximo 150 caracteres
- **cuit**: Obligatorio, máximo 20 caracteres, único
- **fechaNacimiento**: Obligatorio, debe ser una fecha en el pasado
- **telefonoCelular**: Obligatorio, máximo 30 caracteres
- **email**: Obligatorio, formato de email válido, máximo 150 caracteres, único

## 📚 Documentación API

La aplicación incluye documentación interactiva mediante Swagger/OpenAPI:

- **Swagger UI**: http://localhost:8080/swagger-ui.html
- **OpenAPI JSON**: http://localhost:8080/api-docs

Desde Swagger UI puedes:
- Ver todos los endpoints disponibles
- Probar los endpoints directamente desde el navegador
- Ver los modelos de datos y validaciones
- Ver ejemplos de requests y responses

## 📁 Estructura del Proyecto

```
intuit/
├── src/
│   ├── main/
│   │   ├── java/com/demo/challenge/intuit/
│   │   │   ├── config/              # Configuraciones
│   │   │   │   ├── DatabaseInitializationConfig.java
│   │   │   │   ├── H2StoredProcedureHelper.java
│   │   │   │   └── OpenApiConfig.java
│   │   │   ├── controller/          # Controladores REST
│   │   │   │   ├── ClienteController.java
│   │   │   │   └── GlobalExceptionHandler.java
│   │   │   ├── dto/                 # Data Transfer Objects
│   │   │   │   └── ClienteDTO.java
│   │   │   ├── entity/              # Entidades JPA
│   │   │   │   └── Cliente.java
│   │   │   ├── repository/          # Repositorios
│   │   │   │   ├── ClienteRepository.java
│   │   │   │   └── ClienteStoredProcedureRepository.java
│   │   │   ├── service/             # Lógica de negocio
│   │   │   │   └── ClienteService.java
│   │   │   └── IntuitApplication.java
│   │   └── resources/
│   │       ├── application.properties
│   │       ├── logback-spring.xml
│   │       └── scripts/
│   │           └── schema.sql       # Script de inicialización de BD
│   └── test/                        # Tests
│       └── java/com/demo/challenge/intuit/
│           ├── controller/
│           ├── dto/
│           ├── repository/
│           ├── service/
│           └── IntuitApplicationTests.java
├── pom.xml
└── README.md
```

## 🗄️ Base de Datos

### Esquema de la Tabla `clientes`

| Campo | Tipo | Descripción |
|-------|------|-------------|
| `id` | INT (PK, AUTO_INCREMENT) | Identificador único |
| `nombre` | VARCHAR(100) | Nombre del cliente |
| `apellido` | VARCHAR(100) | Apellido del cliente |
| `razon_social` | VARCHAR(150) | Razón social de la empresa |
| `cuit` | VARCHAR(20) UNIQUE | CUIT del cliente (único) |
| `fecha_nacimiento` | DATE | Fecha de nacimiento |
| `telefono_celular` | VARCHAR(30) | Teléfono celular |
| `email` | VARCHAR(150) UNIQUE | Email del cliente (único) |
| `fecha_creacion` | TIMESTAMP | Fecha de creación (automático) |
| `fecha_modificacion` | TIMESTAMP | Fecha de última modificación (automático) |

### Stored Procedure

El proyecto utiliza un stored procedure para la búsqueda de clientes por nombre/apellido. El stored procedure se crea automáticamente al iniciar la aplicación y permite búsquedas case-insensitive con coincidencias parciales.

### Datos de Prueba

El script `schema.sql` incluye datos de prueba que se cargan automáticamente al iniciar la aplicación.

## 🧪 Testing

### Ejecutar Tests

```bash
mvn test
```

### Cobertura de Código

El proyecto utiliza JaCoCo para medir la cobertura de código. Para generar el reporte:

```bash
mvn test jacoco:report
```

El reporte estará disponible en: `target/site/jacoco/index.html`

### Requisitos de Cobertura

- **Cobertura mínima por paquete**: 50%
- **Cobertura mínima por clase**: 50%

Los siguientes paquetes están excluidos de la verificación de cobertura:
- DTOs
- Entidades
- Configuraciones
- Clase principal de la aplicación

## 📊 Monitoreo y Logging

### Sentry

El proyecto está configurado para enviar errores a Sentry cuando está configurado. Para habilitarlo:

1. Configura la variable de entorno `SENTRY_DSN`
2. O edita `application.properties` con tu DSN

### Logging

El proyecto utiliza Logback para el logging. La configuración se encuentra en `src/main/resources/logback-spring.xml`.

## 🔧 Comandos Útiles

```bash
# Compilar el proyecto
mvn clean compile

# Ejecutar tests
mvn test

# Generar reporte de cobertura
mvn test jacoco:report

# Ejecutar la aplicación
mvn spring-boot:run

# Empaquetar la aplicación
mvn clean package

# Ejecutar JAR compilado
java -jar target/intuit-0.0.1-SNAPSHOT.jar
```

## 📝 Notas Adicionales

- La aplicación utiliza **CORS** configurado para permitir acceso desde cualquier origen (`*`)
- Los timestamps (`fecha_creacion` y `fecha_modificacion`) se gestionan automáticamente mediante JPA callbacks
- La búsqueda mediante stored procedure es case-insensitive y busca coincidencias parciales
- El CUIT y email deben ser únicos en el sistema
- La fecha de nacimiento debe ser una fecha en el pasado

## 🤝 Contribución

Este es un proyecto de demostración para el Challenge Intuit. Para contribuir:

1. Fork el proyecto
2. Crea una rama para tu feature (`git checkout -b feature/AmazingFeature`)
3. Commit tus cambios (`git commit -m 'Add some AmazingFeature'`)
4. Push a la rama (`git push origin feature/AmazingFeature`)
5. Abre un Pull Request

## 📄 Licencia

Este proyecto es parte del Challenge Intuit.

---

**Desarrollado con ❤️ usando Spring Boot**

