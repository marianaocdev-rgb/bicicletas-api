## Bicicletas API

API REST para la gestión de alquiler de bicicletas urbanas. Permite registrar bicicletas, iniciar y finalizar alquileres, calcular costos automáticamente y aplicar multas por devolución tardía.

---

## Cómo ejecutar el proyecto localmente

### Requisitos
- Java 21
- Maven (incluido con el proyecto via `mvnw`)
- IntelliJ IDEA (recomendado) o cualquier IDE Java

### Pasos

1. Clona el repositorio:
```bash
git clone https://github.com/TU_USUARIO/bicicletas-api.git
cd bicicletas-api
```

2. Ejecuta la aplicación:
```bash
./mvnw spring-boot:run
```

3. La API estará disponible en: `http://localhost:8080`

> La base de datos H2 en memoria se inicializa automáticamente con 5 bicicletas de ejemplo al arrancar.

---

## Arquitectura

Se eligió una Arquitectura en Capas:

```
controller/   → Recibe las peticiones HTTP y delega al service
service/      → Contiene toda la lógica de negocio
repository/   → Acceso a la base de datos via Spring Data JPA
model/        → Entidades JPA (Bicicleta, Alquiler)
dto/          → Objetos de transferencia de datos (request/response)
exception/    → Excepciones personalizadas y manejo global de errores
```

Se escogio esta arquitectura ya que separa claramente las responsabilidades de cada capa (principio de responsabilidad única - SOLID), facilita las pruebas unitarias al poder mockear cada capa de forma independiente, y es el estándar de la industria para APIs REST con Spring Boot.

---

## Tecnologías y dependencias

| Tecnología | Uso |
|---|---|
| Java 21 | Lenguaje principal |
| Spring Boot 3.x | Framework base |
| Spring Web | Endpoints REST |
| Spring Data JPA | Acceso a base de datos |
| H2 Database | Base de datos en memoria |
| Lombok | Reducción de código boilerplate |
| Spring Validation | Validación de requests |
| JUnit 5 + Mockito | Pruebas unitarias |

---

## Endpoints

### Bicicletas

#### Registrar una bicicleta
```bash
curl -X POST http://localhost:8080/api/bicicletas \
  -H "Content-Type: application/json" \
  -d '{
    "codigo": "BIC-006",
    "tipo": "URBANA"
  }'
```

#### Obtener todas las bicicletas
```bash
curl http://localhost:8080/api/bicicletas
```

#### Obtener bicicletas disponibles (con filtro opcional por tipo)
```bash
curl http://localhost:8080/api/bicicletas/disponibles
curl http://localhost:8080/api/bicicletas/disponibles?tipo=MONTANA
```

---

### Alquileres

#### Iniciar un alquiler
```bash
curl -X POST http://localhost:8080/api/alquileres \
  -H "Content-Type: application/json" \
  -d '{
    "codigoBicicleta": "BIC-001",
    "nombreCliente": "Maria Garcia",
    "duracionEstimadaHoras": 2
  }'
```

#### Finalizar un alquiler
```bash
curl -X PUT http://localhost:8080/api/alquileres/1/finalizar
```

#### Consultar historial de una bicicleta
```bash
curl http://localhost:8080/api/alquileres/bicicleta/BIC-001
```

---

## Reglas de negocio

| Regla | Descripción |
|---|---|
| RN-01 | Tarifas: URBANA $3.500/h, MONTAÑA $5.000/h, ELÉCTRICA $7.500/h |
| RN-02 | El tiempo se redondea al alza a la hora completa más cercana |
| RN-03 | Multa del 50% de la tarifa/hora por cada hora de retraso |
| RN-04 | Solo se pueden alquilar bicicletas en estado DISPONIBLE |
| RN-05 | No se puede finalizar un alquiler inexistente o ya finalizado |

---

## Pruebas

Para ejecutar los tests:
```bash
./mvnw test
```

Se incluyen 16 pruebas unitarias que cubren todas las reglas de negocio: cálculo de tarifas, redondeo al alza, multas por retraso, validaciones de estado y manejo de errores.

---

## Datos de ejemplo

Al iniciar la aplicación se cargan automáticamente estas bicicletas:

| Código | Tipo | Estado |
|---|---|---|
| BIC-001 | URBANA | DISPONIBLE |
| BIC-002 | MONTAÑA | DISPONIBLE |
| BIC-003 | ELÉCTRICA | DISPONIBLE |
| BIC-004 | MONTAÑA | EN_MANTENIMIENTO |
| BIC-005 | URBANA | DISPONIBLE |

---

## Supuestos tomados

- Se cobra mínimo 1 hora aunque el alquiler dure segundos, ya que el sistema está orientado a alquileres reales donde el mínimo facturable es 1 hora.
- Al registrar una bicicleta via API, el estado inicial siempre es DISPONIBLE independientemente de lo que envíe el cliente, para evitar manipulación del estado.
- La consola H2 está habilitada en `http://localhost:8080/h2-console` para facilitar la revisión de datos durante el desarrollo.
