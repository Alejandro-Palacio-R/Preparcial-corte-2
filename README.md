# FinLink - Open Banking y Agregacion Financiera

FinLink es una empresa ficticia FinTech que centraliza cuentas bancarias, movimientos e insights financieros mediante una API de Open Banking.

## Alcance del pre-parcial

- Backend en Spring Boot 3.5 con Java 21.
- Registro y login con JWT.
- Dos servicios de negocio:
  - Agregacion financiera: bancos conectados, cuentas, balance consolidado y movimientos.
  - Insights financieros: riesgo, tasa de ahorro, recomendaciones y gasto por categoria.
- Cada usuario recibe automaticamente un portafolio demo propio al registrarse.
- Frontend en Angular 21 que consume el backend.
- Backend y frontend dockerizados con `Dockerfile` y `docker-compose.yml`.
- Variables de entorno listas para despliegue cloud.

## Estructura

```text
backend/      API Spring Boot + JWT + H2 + JPA
frontend/     Aplicacion Angular 21 standalone + Nginx
docker-compose.yml
.env.example
```

## Ejecutar backend local

Requisitos: Java 21 y Maven.

```bash
cd backend
mvn spring-boot:run
```

La API queda en `http://localhost:8080`.

Endpoints publicos:

- `GET /api/health`
- `POST /api/auth/register`
- `POST /api/auth/login`

Endpoints protegidos con `Authorization: Bearer <token>`:

- `GET /api/aggregation/summary`
- `GET /api/aggregation/connections`
- `GET /api/insights`

## Ejecutar frontend local

Requisitos: Node.js y Angular CLI 21.

```bash
cd frontend
npm install
npm start
```

La aplicacion queda en `http://localhost:4200` y redirige `/api` al backend local con `proxy.conf.json`.

## Ejecutar app completa con Docker

```bash
docker compose up --build
```

Esto publica:

- Frontend: `http://localhost:4200`
- Backend: `http://localhost:8080`

En Docker, Nginx sirve Angular y reenvia `/api` al contenedor `backend`.

## Variables de entorno

```text
PORT=8080
JWT_SECRET=finlink-development-secret-key-change-in-production-256
CORS_ALLOWED_ORIGINS=http://localhost:4200,http://localhost:8081
DATABASE_URL=jdbc:h2:mem:finlink;DB_CLOSE_DELAY=-1;DB_CLOSE_ON_EXIT=FALSE
DATABASE_USERNAME=sa
DATABASE_PASSWORD=
```

## Datos demo por usuario

Al crear una cuenta, el backend asigna un portafolio financiero predefinido segun el correo del usuario. Hay tres perfiles posibles:

- Asalariado: Bancolombia + Nequi, cuenta nomina, bolsillo de ahorro y gastos personales.
- Emprendedor: Davivienda + RappiPay, cuenta de negocio, wallet operativa y movimientos de ventas/proveedores.
- Estudiante: Nequi + Banco de Bogota, cuenta digital, ahorro flexible y movimientos de educacion/transporte.

Los endpoints protegidos filtran bancos, cuentas, transacciones e insights por el usuario autenticado en el JWT.

## Despliegue cloud sugerido

Para cumplir la consigna, puedes desplegar el backend dockerizado en una capa gratuita de Google Cloud, AWS, Oracle o Azure. El frontend no necesita despliegue cloud segun la consigna, pero tambien queda dockerizado.

Opcion simple en Google Cloud Run:

```bash
gcloud builds submit ./backend --tag gcr.io/PROJECT_ID/finlink-api
gcloud run deploy finlink-api --image gcr.io/PROJECT_ID/finlink-api --platform managed --allow-unauthenticated --port 8080
```

Configura `JWT_SECRET` y `CORS_ALLOWED_ORIGINS` con el origen donde abras Angular. Para la demostracion local, deja `CORS_ALLOWED_ORIGINS=http://localhost:4200`.

## Flujo de demostracion

1. Levanta el backend.
2. Levanta Angular.
3. Crea una cuenta desde la pestana Registro.
4. Entra al dashboard.
5. Muestra balance consolidado, cuentas conectadas, movimientos e insights.
