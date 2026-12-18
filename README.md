# Store

Tienda online simple hecha con **Java y Spring Boot**. El cliente elige alimentos, los agrega al carrito, paga en efectivo o con tarjeta y recibe el ticket de la compra.

## Qué hace

- Muestra una lista de **12 alimentos** con su imagen y su precio (con IVA incluido).
- **Carrito:** agregar productos, sumar o restar unidades y quitar productos.
- **Pago en efectivo:** calcula el vuelto y no deja pagar menos que el total.
- **Pago con tarjeta:** se cobra justo el total.
- **Ticket:** con número, fecha y hora, detalle de la compra, total, pago y vuelto. Se muestra en la página y se guarda como archivo `.txt` en la carpeta `tickets`.
- **Avisa los errores** con un mensaje claro: carrito vacío, pago insuficiente o producto inexistente.

## Ejemplo de ticket

```
==========================================
                  STORE
==========================================
Ticket N.º 0001           16/12/2026 10:30
------------------------------------------
Yerba 1 kg         2 x   250,00     500,00
Leche entera 1 L   3 x    42,00     126,00
Pan flauta         1 x    35,00      35,00
------------------------------------------
Cantidad de productos: 6
TOTAL                             $ 661,00
(IVA incluido)
------------------------------------------
Pago en efectivo:               $ 1.000,00
Vuelto:                           $ 339,00
==========================================
         ¡Gracias por su compra!
```

## Cómo funciona

El proyecto tiene dos partes que se ejecutan juntas:

- **Backend (Java + Spring Boot):** tiene los productos, controla los datos, calcula los totales, arma el ticket y lo guarda.
- **Frontend (HTML, CSS y JavaScript):** la página que ve el cliente. Le pide los datos al backend a través de una API REST.

### API REST

| Método | Dirección | Qué hace |
|---|---|---|
| `GET` | `/api/productos` | Devuelve la lista de productos |
| `POST` | `/api/compras` | Recibe el carrito y la forma de pago, y devuelve el ticket |

Ejemplo de compra (`POST /api/compras`):

```json
{
  "items": [
    { "productoId": 1, "cantidad": 2 },
    { "productoId": 2, "cantidad": 3 }
  ],
  "formaPago": "EFECTIVO",
  "pagado": 1000
}
```

Si algún dato está mal, responde `400 Bad Request` con el mensaje del error:

```json
{ "error": "El pago no alcanza: faltan $ 161,00" }
```

## Cómo ejecutarlo

**En IntelliJ IDEA:**
1. Abrir la carpeta del proyecto con **File → Open** y esperar a que Maven descargue todo.
2. Ejecutar la clase `StoreApplication`.
3. Abrir **http://localhost:8080** en el navegador.

**Con Maven:**

```
mvn spring-boot:run
```

Si el puerto 8080 está ocupado, se puede cambiar creando el archivo `src/main/resources/application.properties` con la línea `server.port=8081`.

## Tests

16 tests con JUnit, que cubren:

- **Cálculos:** subtotales, total, cantidad de productos y vuelto.
- **Valores límite:** cantidad 1 válida y 0 inválida; pago exacto (vuelto 0) y pago con 0,01 de menos.
- **Validaciones:** carrito vacío y producto inexistente.
- **Tickets:** el texto, que se guarde el archivo y que la numeración siga al reiniciar el programa.

Para ejecutarlos: clic derecho en `src/test/java` → **Run 'All Tests'**, o `mvn test`.

## Decisiones técnicas

- **`BigDecimal` para el dinero**, porque `double` guarda los decimales de forma aproximada.
- **Los cálculos oficiales los hace Java.** La página muestra un total de referencia, pero el ticket siempre se calcula en el backend.
- **Sin base de datos:** los productos están en el código para que el proyecto sea simple. Los tickets se guardan como archivos de texto.
- **Validaciones con `IllegalArgumentException`**, que el controlador convierte en respuestas `400` con un mensaje claro.

## Imágenes

Las imágenes de los productos usan íconos de [Twemoji](https://github.com/jdecked/twemoji) ([licencia CC-BY 4.0](https://creativecommons.org/licenses/by/4.0/)), con un fondo agregado. Para usar fotos propias, alcanza con reemplazar los archivos de `src/main/resources/static/img/` manteniendo los mismos nombres.

## Tecnologías

Java 21 · Spring Boot 4.2 · Maven · JUnit · HTML · CSS · JavaScript

## Estructura

```
src/main/java/io/github/juansanpedroarron/store/
├── StoreApplication.java   Arranca el programa
├── TiendaController.java   La API REST (las direcciones /api/...)
├── TiendaService.java      Los productos y el armado del ticket
├── Producto.java           Código, nombre, precio e imagen
├── Linea.java              Producto + cantidad
├── Ticket.java             La compra completa y su texto
├── Pedido.java             Lo que manda la página al pagar
└── FormaPago.java          Efectivo o tarjeta

src/main/resources/static/
├── index.html              La estructura de la página
├── estilos.css             Cómo se ve (diseño oscuro)
├── app.js                  Qué hace (carrito y pago)
└── img/                    Las imágenes de los productos

src/test/java/io/github/juansanpedroarron/store/
├── LineaTest.java
├── TicketTest.java
└── TiendaServiceTest.java
```
