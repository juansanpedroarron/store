package io.github.juansanpedroarron.store;

import java.math.BigDecimal;
import java.math.RoundingMode;

/** Una línea del ticket: un producto y cuántas unidades se compraron. */
public record Linea(Producto producto, int cantidad) {

    // Se ejecuta cada vez que se crea una línea: controla que los datos estén bien
    public Linea {
        if (producto == null) {
            throw new IllegalArgumentException("El producto es obligatorio");
        }
        if (cantidad <= 0) {
            throw new IllegalArgumentException("La cantidad tiene que ser mayor que 0");
        }
    }

    /** Precio x cantidad, con 2 decimales. */
    public BigDecimal subtotal() {
        return producto.precio()
                .multiply(BigDecimal.valueOf(cantidad))
                .setScale(2, RoundingMode.HALF_UP);
    }
}
