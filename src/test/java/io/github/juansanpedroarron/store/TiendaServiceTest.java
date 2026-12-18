package io.github.juansanpedroarron.store;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TiendaServiceTest {

    // Una carpeta temporal para los tickets: JUnit la crea y la borra sola
    @TempDir
    Path carpeta;

    private Pedido pedidoConTarjeta(int productoId, int cantidad) {
        return new Pedido(List.of(new Pedido.Item(productoId, cantidad)), FormaPago.TARJETA, null);
    }

    @Test
    @DisplayName("Catálogo: la tienda tiene 12 productos")
    void catalogo() {
        TiendaService tienda = new TiendaService(carpeta);

        assertEquals(12, tienda.getProductos().size());
    }

    @Test
    @DisplayName("Compra: arma el ticket N.º 1 y lo guarda en un archivo")
    void compraGuardaTicket() {
        TiendaService tienda = new TiendaService(carpeta);

        Ticket ticket = tienda.comprar(pedidoConTarjeta(1, 2));

        assertEquals(1, ticket.getNumero());
        assertEquals(new BigDecimal("500.00"), ticket.total());
        assertTrue(Files.exists(carpeta.resolve("ticket-0001.txt")));
    }

    @Test
    @DisplayName("Numeración: la segunda compra es el ticket N.º 2")
    void numeracion() {
        TiendaService tienda = new TiendaService(carpeta);

        tienda.comprar(pedidoConTarjeta(1, 1));
        Ticket segundo = tienda.comprar(pedidoConTarjeta(2, 1));

        assertEquals(2, segundo.getNumero());
    }

    @Test
    @DisplayName("Numeración: al reiniciar sigue desde el último ticket guardado")
    void numeracionAlReiniciar() {
        new TiendaService(carpeta).comprar(pedidoConTarjeta(1, 1));

        TiendaService reiniciada = new TiendaService(carpeta);
        Ticket ticket = reiniciada.comprar(pedidoConTarjeta(1, 1));

        assertEquals(2, ticket.getNumero());
    }

    @Test
    @DisplayName("Producto inexistente: no se acepta")
    void productoInexistente() {
        TiendaService tienda = new TiendaService(carpeta);

        IllegalArgumentException error = assertThrows(IllegalArgumentException.class,
                () -> tienda.comprar(pedidoConTarjeta(99, 1)));

        assertEquals("No existe el producto con código 99", error.getMessage());
    }

    @Test
    @DisplayName("Carrito vacío: no se puede comprar")
    void carritoVacio() {
        TiendaService tienda = new TiendaService(carpeta);

        IllegalArgumentException error = assertThrows(IllegalArgumentException.class,
                () -> tienda.comprar(new Pedido(List.of(), FormaPago.TARJETA, null)));

        assertEquals("El carrito está vacío", error.getMessage());
    }
}
