# Producto API

API REST y GraphQL para la gestion de productos, construida con **Clean Architecture**, **Spring Boot 4** y **Java 21**.

---

## Arquitectura

El proyecto implementa **Clean Architecture**, garantizando la separacion de responsabilidades y la independencia de la logica de negocio frente a los detalles de infraestructura.

```
+---------------------------------------------------------+
|                     app-service                         |  <- Ensambla todo, main
+---------------------------------------------------------+
|                   infrastructure                        |
|   +----------------------+   +------------------------+ |
|   |      api-rest        |   |    jpa-repository      | |  <- Entry Points / Driven Adapters
|   |  (REST + GraphQL)    |   |    (H2 Database)       | |
|   +----------------------+   +------------------------+ |
+---------------------------------------------------------+
|                     domain                              |
|   +----------------------+   +------------------------+ |
|   |       usecase        |   |         model          | |  <- Logica de negocio pura
|   | (ProductoUseCase)    |   | (Producto, Repository) | |
|   +----------------------+   +------------------------+ |
+---------------------------------------------------------+
```

### Modulos

| Modulo | Capa | Responsabilidad |
|---|---|---|
| `model` | Dominio | Entidad `Producto`, interfaz `ProductoRepository`, excepciones de negocio |
| `usecase` | Dominio | `ProductoUseCase` - logica de negocio: crear, consultar, actualizar, eliminar |
| `jpa-repository` | Infraestructura | Implementacion JPA con base de datos H2 |
| `api-rest` | Infraestructura | `ProductoController` (REST) + `ProductoGraphQLController` (GraphQL) |
| `app-service` | Aplicacion | Punto de entrada, ensamblado de beans, configuracion |

---

## Stack Tecnologico

| Tecnologia | Version |
|---|---|
| Java | 21 |
| Spring Boot | 4.0.5 |
| Spring for GraphQL | 2.0.x (incluido en Boot) |
| Gradle | 9.4.1 |
| Base de datos | H2 (en memoria) |
| Lombok | 1.18.44 |
| JUnit 5 | Incluido en Spring Boot |

---

## Pre-requisitos

- **Java 21** instalado y configurado en `JAVA_HOME`
- **Gradle** incluido via wrapper `./gradlew` (no requiere instalacion separada)
- Puerto **8080** disponible

Verificar Java:
```bash
java -version
# Debe mostrar: openjdk 21...
```

---

## Como Levantar el Proyecto

### Opcion 1 - Gradle Wrapper (recomendado)

```bash
# 1. Posicionarse en el directorio del proyecto
cd arquitectura-web-api

# 2. Compilar todos los modulos
./gradlew build

# 3. Levantar la aplicacion
./gradlew :app-service:bootRun
```

### Opcion 2 - JAR ejecutable

```bash
# 1. Generar el JAR
./gradlew :app-service:bootJar

# 2. Ejecutar el JAR
java -jar applications/app-service/build/libs/arquitectura-web-api.jar
```

### Verificar que levanto correctamente

Cuando la aplicacion este lista veras en consola:
```
Started MainApplication in X.XXX seconds
```

Prueba rapida:
```bash
curl http://localhost:8080/api/v1/productos
# Respuesta esperada: []
```

---

## Base de Datos H2 - Consola Web

La aplicacion usa una base de datos **H2 en memoria**. Los datos se pierden al reiniciar la aplicacion.

### Acceder a la consola web

1. Con la aplicacion corriendo, abre en el navegador:

   **http://localhost:8080/h2-console**

2. Completa los campos con estos valores:

   | Campo | Valor |
   |---|---|
   | **Driver Class** | `org.h2.Driver` |
   | **JDBC URL** | `jdbc:h2:mem:productosdb` |
   | **User Name** | `sa` |
   | **Password** | *(dejar vacio)* |

3. Haz clic en **Connect**

### Consultas SQL utiles

```sql
-- Ver todos los productos
SELECT * FROM PRODUCTOS;

-- Ver estructura de la tabla
SHOW COLUMNS FROM PRODUCTOS;

-- Contar registros
SELECT COUNT(*) FROM PRODUCTOS;

-- Insertar un producto de prueba
INSERT INTO PRODUCTOS (NOMBRE, DESCRIPCION, PRECIO)
VALUES ('Teclado', 'Teclado mecanico RGB', 350000);
```

---

## API REST - Endpoints

**Base URL:** `http://localhost:8080/api/v1`

**Content-Type:** `application/json`

### Resumen de endpoints

| Metodo | Endpoint | Descripcion |
|---|---|---|
| `GET` | `/api/v1/productos` | Listar todos los productos |
| `GET` | `/api/v1/productos/{id}` | Buscar producto por ID |
| `POST` | `/api/v1/productos` | Crear un nuevo producto |
| `PUT` | `/api/v1/productos/{id}` | Actualizar un producto |
| `DELETE` | `/api/v1/productos/{id}` | Eliminar un producto |

---

### GET - Listar todos los productos

```http
GET /api/v1/productos
```

```bash
curl -X GET http://localhost:8080/api/v1/productos
```

**Respuesta `200 OK`:**
```json
[
  {
    "id": 1,
    "nombre": "Laptop Lenovo",
    "descripcion": "Laptop para desarrollo",
    "precio": 3500000.00
  },
  {
    "id": 2,
    "nombre": "Mouse Logitech",
    "descripcion": "Mouse inalambrico",
    "precio": 150000.00
  }
]
```

---

### GET - Buscar producto por ID

```http
GET /api/v1/productos/{id}
```

```bash
curl -X GET http://localhost:8080/api/v1/productos/1
```

**Respuesta `200 OK`:**
```json
{
  "id": 1,
  "nombre": "Laptop Lenovo",
  "descripcion": "Laptop para desarrollo",
  "precio": 3500000.00
}
```

**Respuesta `404 Not Found` - producto no existe:**
```json
{
  "codigo": "PRODUCTO_NO_ENCONTRADO",
  "mensajeUsuario": "El producto solicitado no existe.",
  "mensajeTecnico": "No se encontro producto con id: 99",
  "codigoHttp": 404
}
```

---

### POST - Crear un producto

```http
POST /api/v1/productos
Content-Type: application/json
```

```bash
curl -X POST http://localhost:8080/api/v1/productos \
  -H "Content-Type: application/json" \
  -d '{
    "nombre": "Laptop Lenovo",
    "descripcion": "Laptop para desarrollo",
    "precio": 3500000
  }'
```

**Respuesta `201 Created`:**
```json
{
  "id": 1,
  "nombre": "Laptop Lenovo",
  "descripcion": "Laptop para desarrollo",
  "precio": 3500000.00
}
```

**Respuesta `400 Bad Request` - datos invalidos:**
```json
{
  "codigo": "DATOS_INVALIDOS",
  "mensajeUsuario": "Los datos enviados no son validos.",
  "mensajeTecnico": "nombre: nombre no puede ser nulo ni vacio; precio: precio debe ser mayor que cero",
  "codigoHttp": 400
}
```

> **Validaciones del body:**
> - `nombre` - obligatorio, no puede estar vacio
> - `descripcion` - obligatoria, no puede estar vacia
> - `precio` - obligatorio, debe ser mayor que cero

---

### PUT - Actualizar un producto

```http
PUT /api/v1/productos/{id}
Content-Type: application/json
```

```bash
curl -X PUT http://localhost:8080/api/v1/productos/1 \
  -H "Content-Type: application/json" \
  -d '{
    "nombre": "Laptop Dell XPS",
    "descripcion": "Laptop empresarial actualizada",
    "precio": 4200000
  }'
```

**Respuesta `200 OK`:**
```json
{
  "id": 1,
  "nombre": "Laptop Dell XPS",
  "descripcion": "Laptop empresarial actualizada",
  "precio": 4200000.00
}
```

---

### DELETE - Eliminar un producto

```http
DELETE /api/v1/productos/{id}
```

```bash
curl -X DELETE http://localhost:8080/api/v1/productos/1
```

**Respuesta `204 No Content`** - sin cuerpo en la respuesta

---

## GraphQL

GraphQL esta disponible como **segundo punto de entrada** junto al REST.
Reutiliza exactamente el mismo `ProductoUseCase` del dominio, demostrando la independencia de la capa de negocio.

### Endpoints GraphQL

| URL | Descripcion |
|---|---|
| `POST http://localhost:8080/graphql` | Endpoint principal para queries y mutations |
| `GET  http://localhost:8080/graphiql` | IDE interactivo en el navegador |
| `GET  http://localhost:8080/graphql/schema` | Ver el schema completo |

---

### GraphiQL - IDE Interactivo en el Navegador

La forma mas comoda de explorar y probar GraphQL.

1. Con la aplicacion corriendo, abre:

   **http://localhost:8080/graphiql**

2. Caracteristicas:
   - Autocompletado inteligente con **Ctrl+Space**
   - Documentacion automatica del schema en el panel **Docs**
   - Historial de queries
   - Ejecucion con **Ctrl+Enter**

---

### Schema GraphQL

```graphql
type Query {
  "Retorna la lista completa de productos"
  productos: [Producto!]!

  "Retorna un producto por su ID"
  producto(id: ID!): Producto
}

type Mutation {
  "Crea un nuevo producto"
  crearProducto(input: ProductoInput!): Producto!

  "Actualiza un producto existente"
  actualizarProducto(id: ID!, input: ProductoInput!): Producto!

  "Elimina un producto por ID. Retorna true si fue exitoso"
  eliminarProducto(id: ID!): Boolean!
}

type Producto {
  id: ID!
  nombre: String!
  descripcion: String!
  precio: Float!
}

input ProductoInput {
  nombre: String!
  descripcion: String!
  precio: Float!
}
```

---

### Queries - Lectura de datos

#### Listar todos los productos

Con GraphQL el **cliente elige exactamente que campos quiere recibir**.

```graphql
# Solo nombre y precio - descripcion e id NO viajan en la respuesta
query {
  productos {
    nombre
    precio
  }
}
```

```graphql
# Todos los campos
query {
  productos {
    id
    nombre
    descripcion
    precio
  }
}
```

**Con curl:**
```bash
curl -X POST http://localhost:8080/graphql \
  -H "Content-Type: application/json" \
  -d '{"query":"{ productos { id nombre precio } "}'
```

**Respuesta:**
```json
{
  "data": {
    "productos": [
      { "id": "1", "nombre": "Laptop Lenovo", "precio": 3500000.0 },
      { "id": "2", "nombre": "Mouse Logitech", "precio": 150000.0 }
    ]
  }
}
```

---

#### Buscar producto por ID

```graphql
query {
  producto(id: 1) {
    id
    nombre
    descripcion
    precio
  }
}
```

**Con curl:**
```bash
curl -X POST http://localhost:8080/graphql \
  -H "Content-Type: application/json" \
  -d '{"query":"{ producto(id: 1) { id nombre descripcion precio } }"}'
```

**Respuesta exitosa:**
```json
{
  "data": {
    "producto": {
      "id": "1",
      "nombre": "Laptop Lenovo",
      "descripcion": "Laptop para desarrollo",
      "precio": 3500000.0
    }
  }
}
```

**Cuando el producto no existe:**
```json
{
  "errors": [
    {
      "message": "INTERNAL_ERROR for ...",
      "path": ["producto"],
      "extensions": { "classification": "INTERNAL_ERROR" }
    }
  ],
  "data": { "producto": null }
}
```

---

### Mutations - Escritura de datos

#### Crear un producto

```graphql
mutation {
  crearProducto(input: {
    nombre: "Laptop Lenovo",
    descripcion: "Laptop para desarrollo",
    precio: 3500000
  }) {
    id
    nombre
    precio
  }
}
```

**Con curl:**
```bash
curl -X POST http://localhost:8080/graphql \
  -H "Content-Type: application/json" \
  -d '{"query":"mutation { crearProducto(input: { nombre: \"Laptop Lenovo\", descripcion: \"Laptop para desarrollo\", precio: 3500000 }) { id nombre precio } }"}'
```

**Respuesta:**
```json
{
  "data": {
    "crearProducto": {
      "id": "1",
      "nombre": "Laptop Lenovo",
      "precio": 3500000.0
    }
  }
}
```

---

#### Actualizar un producto

```graphql
mutation {
  actualizarProducto(
    id: 1,
    input: {
      nombre: "Laptop Dell XPS",
      descripcion: "Laptop empresarial",
      precio: 4200000
    }
  ) {
    id
    nombre
    precio
  }
}
```

**Con curl:**
```bash
curl -X POST http://localhost:8080/graphql \
  -H "Content-Type: application/json" \
  -d '{"query":"mutation { actualizarProducto(id: 1, input: { nombre: \"Laptop Dell XPS\", descripcion: \"Laptop empresarial\", precio: 4200000 }) { id nombre precio } }"}'
```

**Respuesta:**
```json
{
  "data": {
    "actualizarProducto": {
      "id": "1",
      "nombre": "Laptop Dell XPS",
      "precio": 4200000.0
    }
  }
}
```

---

#### Eliminar un producto

```graphql
mutation {
  eliminarProducto(id: 1)
}
```

**Con curl:**
```bash
curl -X POST http://localhost:8080/graphql \
  -H "Content-Type: application/json" \
  -d '{"query":"mutation { eliminarProducto(id: 1) }"}'
```

**Respuesta:**
```json
{
  "data": {
    "eliminarProducto": true
  }
}
```

---

### REST vs GraphQL - Diferencia clave en la practica

| Escenario | REST | GraphQL |
|---|---|---|
| Solo necesito nombre y precio | Recibo los 4 campos (over-fetching) | Solo recibo los 2 campos pedidos |
| Quiero solo el ID al crear | Siempre recibo todos los campos | `mutation { crearProducto(...) { id } }` |
| Numero de endpoints | 5 URLs distintas | 1 unico endpoint `/graphql` |
| Exploracion de la API | Documentacion externa | GraphiQL con docs y autocompletado integrados |

---

## Ejecutar Tests

```bash
# Todos los tests
./gradlew test

# Tests de un modulo especifico
./gradlew :api-rest:test
./gradlew :usecase:test
./gradlew :jpa-repository:test

# Test de una clase especifica
./gradlew :api-rest:test --tests "co.com.maestria.api.ProductoControllerTest"
./gradlew :api-rest:test --tests "co.com.maestria.api.graphql.ProductoGraphQLControllerTest"
./gradlew :usecase:test --tests "co.com.maestria.usecase.producto.ProductoUseCaseTest"
```

---

## Estructura del Proyecto

```
arquitectura-web-api/
├── applications/
│   └── app-service/                          <- Main, ensamblado, configuracion
│       └── src/main/
│           ├── java/.../
│           │   ├── MainApplication.java
│           │   └── config/UseCasesConfig.java
│           └── resources/
│               └── application.yaml
├── domain/
│   ├── model/                                <- Entidades y contratos del dominio
│   │   └── src/main/java/.../
│   │       ├── producto/Producto.java
│   │       ├── producto/gateways/ProductoRepository.java
│   │       └── exceptions/BusinessException.java
│   └── usecase/                              <- Casos de uso
│       └── src/main/java/.../
│           └── ProductoUseCase.java
├── infrastructure/
│   ├── driven-adapters/
│   │   └── jpa-repository/                  <- Persistencia con JPA + H2
│   │       └── src/main/java/.../
│   │           ├── ProductoData.java
│   │           ├── ProductoDataMapper.java
│   │           ├── ProductoDataRepository.java
│   │           └── ProductoRepositoryAdapter.java
│   └── entry-points/
│       └── api-rest/
│           └── src/main/
│               ├── java/.../api/
│               │   ├── ProductoController.java          <- REST Controller
│               │   ├── dto/ProductoRequest.java
│               │   ├── dto/ProductoResponse.java
│               │   ├── dto/ErrorResponse.java
│               │   ├── handler/ApiExceptionHandler.java
│               │   ├── mapper/ProductoApiMapper.java
│               │   └── graphql/
│               │       ├── ProductoGraphQLController.java  <- GraphQL Resolvers
│               │       └── dto/ProductoInput.java
│               └── resources/
│                   └── graphql/
│                       └── producto.graphqls               <- Schema GraphQL
└── deployment/
    └── Dockerfile
```

---

## Referencias

- [Clean Architecture - Aislando los detalles](https://medium.com/bancolombia-tech/clean-architecture-aislando-los-detalles-4f9530f35d7a)
- [Spring for GraphQL - Documentacion oficial](https://docs.spring.io/spring-graphql/reference/)
- [GraphQL - Sitio oficial](https://graphql.org/)
- [Spring Boot 4 Reference](https://docs.spring.io/spring-boot/index.html)
