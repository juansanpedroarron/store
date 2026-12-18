package io.github.juansanpedroarron.store;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class LineaTest {

    private final Producto yerba = new Producto(1, "Yerba 1 kg", new BigDecimal("250"), "yerba.jpg");

    @Test
    @DisplayName("Subtotal: 2 yerbas de 250 dan 500,00")
    void subtotal() {
        Linea linea = new Linea(yerba, 2);

        assertEquals(new BigDecimal("500.00"), linea.subtotal());
    }

    @Test
    @DisplayName("Cantidad 1: es válida (límite de abajo)")
    void cantidadUnoValida() {
        assertDoesNotThrow(() -> new Linea(yerba, 1));
    }

    @Test
    @DisplayName("Cantidad 0: no se acepta")
    void cantidadCeroInvalida() {
        IllegalArgumentException error = assertThrows(IllegalArgumentException.class,
                () -> new Linea(yerba, 0));

        assertEquals("La cantidad tiene que ser mayor que 0", error.getMessage());
    }
}
