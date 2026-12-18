package io.github.juansanpedroarron.store;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TicketTest {

    private final LocalDateTime fecha = LocalDateTime.of(2026, 12, 16, 10, 30);

    // La compra del ejemplo: 2 yerbas, 3 leches y 1 pan = 661,00
    private final List<Linea> compra = List.of(
            new Linea(new Producto(1, "Yerba 1 kg", new BigDecimal("250"), "yerba.jpg"), 2),
            new Linea(new Producto(2, "Leche entera 1 L", new BigDecimal("42"), "leche.jpg"), 3),
            new Linea(new Producto(3, "Pan flauta", new BigDecimal("35"), "pan.jpg"), 1)
    );

    @Test
    @DisplayName("Total y cantidad: 2 yerbas + 3 leches + 1 pan = 661,00 y 6 productos")
    void totalYCantidad() {
        Ticket ticket = new Ticket(1, fecha, compra, FormaPago.TARJETA, null);

        assertEquals(new BigDecimal("661.00"), ticket.total());
        assertEquals(6, ticket.cantidadProductos());
    }

    @Test
    @DisplayName("Efectivo: pagando 1000 el vuelto es 339,00")
    void vueltoEfectivo() {
        Ticket ticket = new Ticket(1, fecha, compra, FormaPago.EFECTIVO, new BigDecimal("1000"));

        assertEquals(new BigDecimal("339.00"), ticket.vuelto());
    }

    @Test
    @DisplayName("Efectivo: pagando justo 661 el vuelto es 0 (límite)")
    void pagoExacto() {
        Ticket ticket = new Ticket(1, fecha, compra, FormaPago.EFECTIVO, new BigDecimal("661"));

        assertEquals(0, ticket.vuelto().signum());
    }

    @Test
    @DisplayName("Efectivo: pagando 660,99 no alcanza (falta 0,01)")
    void pagoInsuficiente() {
        IllegalArgumentException error = assertThrows(IllegalArgumentException.class,
                () -> new Ticket(1, fecha, compra, FormaPago.EFECTIVO, new BigDecimal("660.99")));

        assertEquals("El pago no alcanza: faltan $ 0,01", error.getMessage());
    }

    @Test
    @DisplayName("Tarjeta: se paga justo el total y no hay vuelto")
    void tarjeta() {
        Ticket ticket = new Ticket(1, fecha, compra, FormaPago.TARJETA, null);

        assertEquals(0, ticket.vuelto().signum());
    }

    @Test
    @DisplayName("Carrito vacío: no se puede hacer el ticket")
    void carritoVacio() {
        IllegalArgumentException error = assertThrows(IllegalArgumentException.class,
                () -> new Ticket(1, fecha, List.of(), FormaPago.TARJETA, null));

        assertEquals("El carrito está vacío", error.getMessage());
    }

    @Test
    @DisplayName("Texto: el ticket tiene número, fecha, total, pago y vuelto")
    void textoDelTicket() {
        Ticket ticket = new Ticket(1, fecha, compra, FormaPago.EFECTIVO, new BigDecimal("1000"));
        String texto = ticket.texto();

        assertTrue(texto.contains("Ticket N.º 0001"));
        assertTrue(texto.contains("16/12/2026 10:30"));
        assertTrue(texto.contains("$ 661,00"));
        assertTrue(texto.contains("$ 1.000,00"));
        assertTrue(texto.contains("$ 339,00"));
    }
}
