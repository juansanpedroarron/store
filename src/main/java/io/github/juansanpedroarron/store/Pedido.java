package io.github.juansanpedroarron.store;

import java.math.BigDecimal;
import java.util.List;

/**
 * Lo que manda la página cuando el cliente paga.
 * Ejemplo en JSON:
 * { "items": [ { "productoId": 1, "cantidad": 2 } ], "formaPago": "EFECTIVO", "pagado": 1000 }
 */
public record Pedido(List<Item> items, FormaPago formaPago, BigDecimal pagado) {

    /** Un producto del carrito: su código y la cantidad. */
    public record Item(int productoId, int cantidad) {
    }
}
