# Biblioteca (Autor 1→N Libro)

Sistema distribuido en Java 17 / Spring Boot 3.2 compuesto por tres módulos:
- `principal/`: API REST con MySQL, JPA, Basic Auth y cliente WebClient hacia `auxiliar/`.
- `auxiliar/`: Servicio sin base de datos para cálculo de multas por sección.
- `bot/`: Bot de Telegram (long polling) que consume la API de `principal/`.

## Bot de Telegram y URLs Públicas
- **Bot Username**: `@BibliotecaBot` (configurar en `BOT_USERNAME`)
- **URL Principal (Railway)**: `https://principal-production.up.railway.app`
- **URL Auxiliar (Railway)**: `https://auxiliar-production.up.railway.app`

## Ejecución Local
```bash
# 1. Servicio auxiliar (puerto 8081)
cd auxiliar && mvn spring-boot:run

# 2. Servicio principal (puerto 8080, requiere MySQL en localhost:3306/biblioteca)
cd principal && mvn spring-boot:run

# 3. Bot de Telegram
cd bot && mvn spring-boot:run
```

## Variables de Entorno

### `principal/`
- `PORT` (default `8080`)
- `DB_URL` (default `jdbc:mysql://localhost:3306/biblioteca`)
- `DB_USER` (default `root`)
- `DB_PASS` (default `root`)
- `AUXILIAR_URL` (default `http://localhost:8081`)
- `BASIC_USER` (default `admin`)
- `BASIC_PASS` (default `admin123`)

### `auxiliar/`
- `PORT` (default `8081`)

### `bot/`
- `BOT_TOKEN` (o archivo `token.txt` en `bot/`)
- `BOT_USERNAME` (default `BibliotecaBot`)
- `PRINCIPAL_URL` (default `http://localhost:8080`)
- `BASIC_USER` (default `admin`)
- `BASIC_PASS` (default `admin123`)

## Credenciales de Prueba (Basic Auth)
- **Usuario**: `admin`
- **Contraseña**: `admin123`

## Tarifas de Multas por Sección
| Sección | Multa por día |
|---|---|
| Infantil | $3 |
| Referencia | $5 |
| General | $4 |
| Ciencias | $6 |
| Literatura | $4 |

## Archivos Locales Secretos (`token.txt` y `credenciales.txt`)
Ambos archivos están ignorados en `.gitignore`:
```bash
# En bot/token.txt coloca únicamente el token de BotFather:
echo "123456:ABC-DEF..." > bot/token.txt

# En credenciales.txt (opcional para referencia local):
echo "admin:admin123" > credenciales.txt
```

## Ejemplos de Endpoints

### `GET /multas?seccion=CIENCIAS&dias=3` (Auxiliar)
```json
{
  "seccion": "CIENCIAS",
  "multaPorDia": 6,
  "multaTotal": 18
}
```

### `GET /api/libros` (Principal)
```json
[
  {
    "id": 1,
    "titulo": "Cien años de soledad",
    "seccion": "LITERATURA",
    "diasAtraso": 2,
    "autorNombre": "Gabriel García Márquez",
    "multaPorDia": 4
  }
]
```

### `GET /api/libros/1` (Principal)
```json
{
  "id": 1,
  "titulo": "Cien años de soledad",
  "seccion": "LITERATURA",
  "diasAtraso": 2,
  "autorNombre": "Gabriel García Márquez",
  "multaPorDia": 4
}
```

### `GET /api/autores` y `GET /api/autores/1/libros` (Principal)
```json
{
  "id": 1,
  "nombre": "Gabriel García Márquez",
  "libros": [
    {
      "id": 1,
      "titulo": "Cien años de soledad",
      "seccion": "LITERATURA",
      "diasAtraso": 2,
      "autorNombre": "Gabriel García Márquez",
      "multaPorDia": 4
    }
  ]
}
```

### `POST /api/libros` (Principal - Requiere Basic Auth)
Request:
```json
{
  "titulo": "El Principito",
  "seccion": "INFANTIL",
  "diasAtraso": 1,
  "autorId": 1
}
```
Response (`201 Created`):
```json
{
  "id": 6,
  "titulo": "El Principito",
  "seccion": "INFANTIL",
  "diasAtraso": 1,
  "autorNombre": "Gabriel García Márquez",
  "multaPorDia": 3
}
```
