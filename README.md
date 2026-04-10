# ECI SportLife

## Parte teorica


### Parte 1
#### Matriz de trazabilidad 

| # | ID | Funcionalidad | Modulo | Descripcion                                                                                  |
|---|----|---------------|--------|----------------------------------------------------------------------------------------------|
| 1 | LS-001 | Registro de usuario | Usuarios | Permite a los diferentes usuarios registrarse en la API                                      |
| 2 | LS-002 | Autenticacion (login) | Usuarios | Permite que los usuarios puedan iniciar sesion y utilizar todas las funcionalidaes ofrecidas |
| 3 | LS-003 | Listar productos por filtro | Producto | Permite a los usuarios buscar productos utilizando o no filtros para facilitar la busqueda   |
| 4 | LS-004 | Ver detalle del producto | Producto | Permite que los usuarios puedan ver la informacion del producto que seleccionen o deseen ver |
| 5 | LS-005 | Agregar producto al carrito de compras | Carrito | Permite a los usuarios agregar productos que quieren comprar en el carrito de compras        |
| 6 | LS-006 | Ver historial del carrito | Carrito | Permite a los usuarios observar a detalle los productos agregados en el carrito              |
| 7 | LS-007 | Modificar cantidad del producto | Carrito | Permite al usuario actualizar la cantidad de un producto que fue añadido en el carrito       |
| 8 | LS-008 | Eliminar producto del carrito | Carrito | Permite al usuario eliminar un producto del carrito                                          |
| 9 | LS-009 | Iniciar proceso de compra/ generar orden de pago | Orden | Permite al usuarios empezar el proceso de compra con los productos que estan en el carrito   |
| 10 | LS-010 | Agregar medio de pago | Pago | Permite al usuario escoger el medio de pago que desee como "PSE, Paypal, MasterCard" |
| 11 | LS-011 | Pago aprobado | Pago | Permite al usuario actualizar el stock y confirmar la orden |
| 12 | LS-012 | Pago Rechazado | Pago | Permite al usuario reintentar el pago y conocer cuando el pago es rechazado |

### Parte 2

- **LS-001 Registro de Usuarios**

a. El tipo de verbo HTTP que maneja es POST 

b. No es indempotente

c. Porque no solo se registrara un solo usuario, se pueden registrar muchos por ende esta en constante cambio asi cuente con los mismos parametros.

d. 

| Datos de entrada | Tipo   | Obligacion |
|------------------|--------|------------|
| nombre           | String | Si |
| apellido         | String | Si |
| correo           | String | Si |
| contraseña       | String | Si |

| Datos de salida | Tipo   |
|-----------------|--------|
| id              | UUID   |
| nombre          | String |
| correo          | String |

e. 

Datos de entrada

{
    nombre = "Laura",
    apellido = "Santiago",
    correo = "lauSan@gmail.com",
    contraseña = "Lau1234"
}

Datos de salida 

{
    id = "a1b2c3...",
    nombre = "Laura",
    correo = "lauSan@gmail.com"
}

f. 

- nombre: no puede estar vacio, maximo 100 caracteres.
- apellido: no puede estar vacio, maximo 100 caracteres.
- correo: debe tener formato valido, no puede estar registrado.
- contraseña: minimo 8 caracteres, 1 mayuscula, 1 numero.

g. 

- 201 Created Happy path "Usuario registrado exitosamente"
- 400 Bad request Input invalido "El campo es invalido o requerido"
- 409 Conflict Correo duplicado "El correo ya ha sido registrado"
- 500 Internal Error Servidor "Error interno del servidor"

- LS-002 Autenticacion(login)

a. El tipo de verbo HTTP que maneja es POST

b. No es idempotente

c. Esto pasa porque al tener los mismos parametros para que diferentes usuarios puedan iniciar sesion deben de ingresar sus datos y no son iguales todos

d. 

| Datos de entrada | Tipo   | Obligacion |
|------------|--------|------------|
| Correo | String | Si |
| Contraseña | String | Si |

| Datos de salida | Tipo   |
|-----------------|--------|
|Token | String (Jwt) |
| Correo          | String |
| Contraseña      | String |

e. 

Datos de entrada 

{
    correo = "lauSan@gmail.com",
    contraseña = "Lau1234"
}

Datos de salida 

{
    token = "eyJhbGci...",
    correo = "lauSan@gmail.com",
    contraseña = "Lau1234"
}

f. 

- correo = Debe de estar en un formato valido. Debe de estar registrado antes. No puede estar vacio.
- contraseña = La contraseña debe conincidir con la registrada junto al correo. No puede estar vacio.
- El usuario debe de aparecer en la base de datos.

g. 

- 200 Ok Happy Path "Inicio de sesion exitoso"
- 400 Bad request Campo vacio "El correo y contraseña son obligatorios"
- 401 Unauthorized Credenciales invalida "Credenciales incorrectas"
- 500 Internal Error Servidor "Erro interno del servidor"

- **LS-003 Listar productos por filtro**

a. El verbo HTTP es GET

b. Si es idempotente

c. GET no modifica estado del servidor. La misma petición con los mismos parámetros siempre retorna el mismo resultado (dado el mismo estado del catálogo). 
Idempotente por definición HTTP.

d. 

| Datos de entrada | Tipo    | Obligacion |
|------------------|---------|------------|
| id               | String  | No         |
| Nombre           | String  | No         |
| Categoria | String  | No |
| Precio  | Integer | No | 

| Datos de salida  | Tipo                   |
|------------------|------------------------|
| Content[]        | Array<Producto>        |
| Content[].id     | String                 |
| Content[].nombre | String                 |
| Content[].descripcion | String                 |
| Content[].categoria | String                 |
|Content[].precio | Integer                |
|Content[].stock | Integer                |
| Content[].imagenes | Array<String (URL)>    |
| Content[].estado | Enum(ACTIVO, INACTIVO) |
| totalElementos | Integer                |
| totalPaginas | Integer                |

e. 

Datos de entrada

{
    categoria = "running"
}

Datos de salida

{
{
    "content": [
    {
    "id": "p1b2c3-...",
    "nombre": "Zapatilla Runner X",
    "descripcion" = "Zapatillas especiales para deportistas de la talla 33 a la 40. Colores verde, rojo, negro. Tela."
    "categoria": "running",
    "precio": 189900,
    "stock": 15,
    "imagenes" : ["https://cdn.sportlife.com/img1.jpg"]
    "estado": "ACTIVE"
    }
    ],
    "totalElements": 1,
    "totalPages": 1
    }

f. 

- Solo retornar productos con estado "ACTIVO"
- Si la categoria no existe se lanzara un error.
- Precio debe ser positivo y tipo integer sin puntos.
- id debe de existir.

g. 

- 200 OK	Happy path	"Productos obtenidos exitosamente"
- 400 Bad Request	Parámetros inválidos	"Parámetro inválido"
- 401 Unauthorized	Sin token / token inválido	"Token de acceso requerido"
- 500 Internal	Error servidor	"Error interno del servidor"

- **LS-004 Ver detalle del producto**

a. El tipo de verdo HTTP es GET

b. La funcionalidas es idempotente

c. GET sobre un recurso específico. Múltiples llamadas con el mismo ID producen el mismo resultado 
sin alterar nada en el servidor.

d. 

| Datos de entrada | Tipo    | Obligacion |
|------------------|---------|------------|
| id               | String  | Si         |


| Datos de salida | Tipo                   |
|-------|------------------------|
| id    | String                 |
| nombre | String                 |
| descripcion | String                 |
| categoria | String                 |
| precio | Integer                |
| stock | Integer                |
| imagenes | Array<String (URL)>    |
| estado | Enum(ACTIVO, INACTIVO) |

e. 

Datos de entrada

{
    "id" = "b1a2c3..."
}

Datos de salida

{
    "id": "p1b2c3-...",
    "name": "Zapatilla Runner X",
    "description": "Zapatilla ligera para...",
    "category": "running",
    "price": 189900.00,
    "stock": 15,
    "images": ["https://cdn.sportlife.com/img1.jpg"],
    "status": "ACTIVE"
}

f.

- id debe ser String
- Si el producto no existe sale un error 404
- Si el producto esta inactivo error 404, no se exponen inactivos
- Requiere token valido

g.

- 200 OK	Happy path	"Producto obtenido exitosamente"
- 401 Unauthorized	Sin token	"Token de acceso requerido"
- 404 Not Found	No existe / inactivo	"Producto no encontrado"
- 500 Internal	Error servidor	"Error interno del servidor"

- **LS-005 Agregar producto al carrito**

a. El verbo HTTP es POST

b. No es idempotente

c. Cada llamada puede acumular cantidades o crear un nuevo ítem. Dos peticiones iguales suman stock al carrito (resultado distinto), por lo tanto no es idempotente.

d.

| Datos de entrada | Tipo    | Obligacion |
|------------------|---------|------------|
| id               | String  | Si         |
| cantidad | Integer | Si |

| Datos de salida   | Tipo                   |
|-------------------|------------------------|
| cartId            | UUID                   |
| Items[]           | Array<CardItem>        |
| Items[].id        | String                 |
| Items[].nombre    | String                 |
| Items[].categoria | String                 |
| Items[].precio    | Integer                |
| Items[].stock     | Integer                |
| Items[].subtotal  | Integer|

e.

Datos de entrada

POST /api/v1/cart/items
Authorization: Bearer eyJhbGci...

{
    "id": "p1b2c3-...",
    "cantidad": 2
}

Datos de salida

{
    "cartId": "c1d2e3-...",
    "items": [
    {
    "id": "p1b2c3-...",
    "nombre": "Zapatilla Runner X",
    "categoria": "running",
    "precio": 189900,
    "cantidad": 2,
    "subtotal": 379800
}

f.

- El id del producto debe de existir y ser un UUID valido
- El cantidad debe ser un entero positivo mayor a 1
- Validar que la cantidad sea menor al stock disponible y sino error 422 
- Si el producto ya estaba en carrito sumar la cantidad
- Requiere token valido

g. 

- 201 Created	Happy path	"Producto agregado al carrito"
- 400 Bad Request	Input inválido	"El campo {campo} es inválido"
- 401 Unauthorized	Sin token	"Token de acceso requerido"
- 404 Not Found	Producto no existe	"Producto no encontrado"
- 422 Unprocessable	Stock insuficiente	"Stock insuficiente para la cantidad solicitada"
- 500 Internal	Error servidor	"Error interno del servidor"

- **LS-006 Ver resumen del carrito**

a. El verbo HTTP que corresponde es GET

b. Si es idempotente

c. GET de solo lectura. Múltiples llamadas devuelven el mismo resumen sin modificar nada. Idempotente por definición.

d. 

| Datos de entrada     | Tipo       | Obligacion |
|----------------------|------------|------------|
| Authorizacion header | Bearer Jwt | Si         |


| Datos de salida   | Tipo                   |
|-------------------|------------------------|
| cartId            | UUID                   |
| Items[]           | Array<CardItem>        |
| Items[].id        | String                 |
| Items[].nombre    | String                 |
| Items[].categoria | String                 |
| Items[].precio    | Integer                |
| Items[].stock     | Integer                |
| Items[].subtotal  | Integer|
| total | Integer |

e.

Datos de entrada

GET /api/v1/cart
Authorization: Bearer eyJhbGci...

Datos de salida

{
    "cartId": "c1d2e3-...",
    "items": [
    {
    "id": "p1b2c3-...",
    "nombre": "Zapatilla Runner X",
    "categoria": "running",
    "cantidad": 2,
    "precio": 189900,
    "subtotal": 379800
    }
    ],
    "total": 379800
}

f.
- El carrito se obtiene automaticamente del usuario en el JWT
- Si el carrito esta vacio saldra un 200 con 0 items y 0 en total.
- Requiere token JWT valido

g. 

- 200 OK	Happy path	"Carrito obtenido exitosamente"
- 401 Unauthorized	Sin token	"Token de acceso requerido"
- 500 Internal	Error servidor	"Error interno del servidor"

- **LS-007 Modificar cantidad del producto en el carrito"

a. El verbo HTTP es PATCH

b. Si es idempotente

c. PATCH reemplaza la cantidad por el valor enviado (no la acumula). Llamar N veces con quantity:3 siempre deja quantity:3. 
Es idempotente porque el resultado final es siempre el mismo.

d. 

| Datos de entrada | Tipo | Obligacion |
|------------------|------|------------|
| productId(PATH)  | UUID | Si         |
| cantidad | Integer | Si |


| Datos de salida   | Tipo                   |
|-------------------|------------------------|
| cartId            | UUID                   |
| Items[]           | Array<CardItem>        |
| Items[].id        | String                 |
| Items[].nombre    | String                 |
| Items[].categoria | String                 |
| Items[].precio    | Integer                |
| Items[].stock     | Integer                |
| Items[].subtotal  | Integer|
| total | Integer |

e.

Datos de salida

PATCH /api/v1/cart/items/p1b2c3-...
Authorization: Bearer eyJhbGci...

{ "cantidad": 3 }

Datos de salida

{
    "cartId": "c1d2e3-...",
    "items": [
    {
    "productId": "p1b2c3-...",
    "nombre": "Zapatilla Runner X",
    "categoria": "running",
    "cantidad": 3,
    "precio": 189900,
    "subtotal": 569700
    }
    ],
    "total": 569700
}

f.

- La cantidad debe ser mayor a 1
- Validar stock disponible con la nueva cantidad
- El item debe existir en el carrito del usuario

g.

- 200 OK	Happy path	"Cantidad actualizada"
- 400 Bad Request	quantity inválida	"La cantidad debe ser un entero positivo"
- 401 Unauthorized	Sin token	"Token de acceso requerido"
- 404 Not Found	Ítem no en carrito	"El producto no está en el carrito"
- 422 Unprocessable	Sin stock	"Stock insuficiente"

- **LS-008 Eliminar producto del carrito**

a. El verbo HTTP es DELETE

b. Si es idempotente

c. DELETE es idempotente: eliminar algo que ya no existe produce el mismo estado final (ausencia del ítem). La primera llamada lo elimina, 
las siguientes no cambian nada.

d.

| Datos de entrada | Tipo | Obligacion |
|------------------|------|------------|
| productId(PATH)  | UUID | Si         |


| Datos de salida   | Tipo                   |
|-------------------|------------------------|
| mensaje | String |
| cartId            | UUID                   |
| total | Integer |

e. 

Datos de entrada

DELETE /api/v1/cart/items/p1b2c3-...
Authorization: Bearer eyJhbGci...

Datos de salida

{
    "mensaje": "Producto eliminado del carrito",
    "cartId": "c1d2e3-...",
    "total": 0.00
}

f. 

- productId debe ser UUID valido
- Si el item no existe en el carrito un error 404 sale
- Requiere token JWT valido

g.

- 200 OK	Happy path	"Producto eliminado del carrito"
- 401 Unauthorized	Sin token	"Token de acceso requerido"
- 404 Not Found	Ítem no existe	"El producto no está en el carrito"
- 500 Internal	Error servidor	"Error interno del servidor"

- **LS-009 Iniciar proceso de pago/Generar orden**

a. El verbo HTTP que se utiliza es POST

b. No es idempotente

c. Crea un nuevo recurso (orden) cada vez. Dos llamadas generarían dos órdenes distintas con IDs diferentes. No idempotente.

d.

| Datos de entrada | Tipo               | Obligacion |
|------------------|--------------------|------------|
| metodoPago       | Enum(TARJETA, PSE) | Si         |
| numeroTarjeta | String | No |
| ExpiracionTarjeta | String | No |
| cvvTarjeta   | String | No |


| Datos de salida | Tipo                 |
|-----------------|----------------------|
| ordenId         | UUID                 |
| transaccionId   | String               |
| estado          | Enum(PAGO, RECHAZADO |
| items[]         | Array<OrdenItem> |
| total           | Integer |
| fecha           | DateTime |

e.

Datos de entrada 

POST /api/v1/orders
Authorization: Bearer eyJhbGci...

{
    "metodoPago": "CARD",
    "numeroTarjeta": "4111111111111111",
    "expiracionTarjeta": "12/27",
    "cvvTarjeta": "123"
}

Datos de salida

{
    "ordenId": "o1r2d3-...",
    "transaccionId": "TXN-20260409-001",
    "eatado": "PAID",
    "items": [
    {
    "productId": "p1b2c3-...",
    "productName": "Zapatilla Runner X",
    "cantidad": 2,
    "subtotal": 379800.00
    }
    ],
    "total": 379800.00,
    "fecha": "2026-04-09T12:00:00Z"
}

f.

- El carrito no puede estar vacio al iniciar el pago
- Validar el stock en todos los productos del carrito justo antes de crear la orden 
- Si metodoPago es CARD: numeroTarjeta,  expiracionTarjeta y cvvTarjeta son obligatorios.
- numeroTarjeta 13-19 digitos numericos
- expiracionTarjeta formato MM/YY no puede ser fecha pasada
- cvvTarjeta 3-4 digitos numericos
- Si pago aprobado se actualiza el stock, cambiar estado a PAID, vaciar le carrito, generar transaccionId unico
- Si pago rechazado estado REJECTED, no tocar el stock, permite reintento

g.

- 201 Created	Pago aprobado	"Orden creada y pago aprobado exitosamente"
- 200 OK	Pago rechazado	"El pago fue rechazado, puede reintentar"
- 400 Bad Request	Input inválido	"El campo {campo} es inválido"
- 401 Unauthorized	Sin token	"Token de acceso requerido"
- 422 Unprocessable	Carrito vacío / sin stock	"No se puede procesar la orden: {razón}"
- 500 Internal	Error servidor	"Error interno del servidor"

- **LS-010 Consultar estado de orden**

a. El verbo HTTP es GET

b. Es idempotente

c. GET de solo lectura sobre la orden generada. Permite al usuario ver la confirmación (PAID) o el detalle del rechazo (REJECTED) para reintentar. Idempotente.

d.

| Datos de entrada | Tipo | Obligacion |
|------------------|------|------------|
| ordenId          | UUID | Si         |


| Datos de salida | Tipo                 |
|-----------------|----------------------|
| ordenId         | UUID                 |
| transaccionId   | String               |
| estado          | Enum(PAGO, RECHAZADO |
| items[]         | Array<OrdenItem> |
| total           | Integer |
| fecha           | DateTime |

e. 

Datos de entrada

GET /api/v1/orders/o1r2d3-...
Authorization: Bearer eyJhbGci...

Datos de salida

// PAID
{
    "orderId": "o1r2d3-...",
    "transaccionId": "TXN-20260409-001",
    "estado": "PAID",
    "total": 379800.00,
    "fecha"": "2026-04-09T12:00:00Z"
}

// REJECTED
{
    "orderId": "o1r2d3-...",
    "estado": "REJECTED",
    "razon": "Fondos insuficientes",
    "reintento": true
}

f.

- ordenId debe ser UUID valido y pertenecer al usuario autenticado sino sale un 403
- Si la orden no existe sale este error 404

g.

- 200 OK	Happy path	"Orden obtenida exitosamente"
- 401 Unauthorized	Sin token	"Token de acceso requerido"
- 404 Not Found	No existe	"Orden no encontrada"
- 500 Internal	Error servidor	"Error interno del servidor"


### Parte 3

#### Diagrama de componentes general

Este diagrama muestra las 4 capas del sistema, el cliente consume la API, el Gateway centraliza seguridad y routing,
los 4 modulos REST ejecutan la logica y la persistencia dual (SQL + MongoBD)

[Diagrama de componentes general](docs/images/compogeneral.png)

#### Diagrama de componentes especifico

Aqui se ve el detalle de cada modulo con stack Controller, Service y Repository, mas las dependencias cruzadas
(el carrito valida stock en Products, la orden lee el carrito, etc) y los componetes transversales de seguridad y pagos.

[Diagrama de componentes especifico](docs/images/compoespecifico.png)

#### Diagrama de clases

Strategy (PaymentGateway): permite cambiar la pasarela de pago sin modificar la lógica de negocio
Factory Method (UserFactory): centraliza la creación de usuarios, aplica hash de contraseña y asigna rol
Builder (OrderBuilder): construye la orden ítem por ítem, calcula el total y evita constructores largos
Repository Pattern (Spring Data): abstrae el acceso a datos SQL y MongoDB con interfaces genéricas

Este diagram tiene los 4 modelos principales cons sus atributos y tipod, las relaciones entre ellos, y los 4 parametros de diseño que debes justificar
en el parcial

[Diagrama de clases](docs/images/diagramclases.png)

#### Modelos relacional y no relacional

Cart: se modela como documento embebido porque el carrito es una unidad atómica leída y escrita junta
product_catalog: copia desnormalizada para búsqueda full-text rápida y filtros por categoría sin JOINs
Los datos maestros (stock, precio) persisten también en SQL y se sincronizan en cada operación de compra

[Modelo relacional](docs/images/relacional.png)

[Modelo no relacional](docs/images/modelonorelacional.png)

### Parte 7

La respuesta correcta es JWT (JSON Web Tokens) + Spring Security, complementado con HTTPS/TLS.
El flujo es el usuario hace login, el servidor valida credenciales, emite un JWT firmado, el cliente lo envía en cada request como Authorization: Bearer <token>, un filtro (JwtAuthFilter) lo valida antes de llegar al controller.

Es stateless (no guarda sesión en el servidor), escala horizontalmente, el token tiene expiración configurable, y el payload puede contener el rol del usuario para autorización

[Seguridad](docs/images/parte7seguridad.png)

### Parte 8

Los roles que logro identificar son Cliente y el administrador como tal.
El usuario registrado solo accede a sus propios recursos(carrito, ordenes) y el administrador gestiona catalogo de los productos, consulta ordenes y administra a los usuarios.

- Ambos usuarios pueden registrarse e iniciar sesion
- Ambos puden obtener o buscar los productos
- Agregar, actualizar y eliminar productos solo lo puede hacer el administrador
- Agregar, eliminar y demas cosas al carrito lo puede hacer el cliente
- Validar la orden, obtenerla y demas las pueden hacer ambas personas
- Reintentar el pago al ser rechazado solo lo puede hacer el cliente
- Obtener usuarios y eliminarlos solo lo puede hacer el administrador

### Parte 9

En Spring Boot se configura en application.properties de la siguiente manera

server.ssl.enabled=true
server.ssl.key-store=classpath:keystore.p12
server.ssl.key-store-password=mipassword
server.ssl.key-store-type=PKCS12
server.port=8443

Azure se delega al balanceador de carga o al API Gateway, que termina TLS antes de llegar a la app.

Ventajas de TLS/SSL es la confidencialidad porque cifra los datos en transito (contraseñas, tokens JWT, datos de pago), integridad porque garantiza que los datos no fueron
alterados en transito (MITM) y la autenticidad porque el certificado digital acredita que el servidor es legitimo.

### Parte 10

Los CORS (Cross-Origin Resource Sharing) es el mecanismo que controla que dominios externos pueden consumir tu API desde el navegador

El problema sin CORS es que si mi fronted esta en https://sportlife.com y la API en https://api.sportlife.com, el navegador bloquea la peticion por politica de mismo origen. Con CORS
configuras excatamente que origenes, metodos y headers estan permitidos

En Spring Boot se configura asi:

@Configuration
public class CorsConfig {
@Bean
public CorsConfigurationSource corsConfigurationSource() {
CorsConfiguration config = new CorsConfiguration();
config.setAllowedOrigins(List.of("https://sportlife.com"));
config.setAllowedMethods(List.of("GET","POST","PUT","DELETE"));
config.setAllowedHeaders(List.of("Authorization","Content-Type"));
config.setAllowCredentials(true);
UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
source.registerCorsConfiguration("/**", config);
return source;
}
}

Por qué CORS es importante en SportLife
Seguridad: evita que sitios maliciosos (evil.com) hagan peticiones autenticadas a la API en nombre del usuario
Control: defines exactamente qué frontends, métodos y headers están autorizados
Obligatorio: sin CORS el navegador bloquea todas las peticiones cross-origin aunque la API sea pública

Todo el parcial teorico me todo al menos 3 horas

#### Secretos que se deben configurar en github para ci-cd

SONAR_HOST_URL  URL de tu servidor SonarQube
SONAR_TOKEN   Token generado en SonarQube
AZURE_CREDENTIALS    JSON de credenciales de Azure (ver abajo)
 
Para poder disparar pipeline correctamente se tiene que crear una rama por cada funcionalidad e irla subiendo para que sea procesada





