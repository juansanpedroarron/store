package io.github.juansanpedroarron.store;

import java.math.BigDecimal;

/** Un producto de la tienda. El precio ya incluye IVA. La imagen es el nombre del archivo en static/img. */
public record Producto(int id, String nombre, BigDecimal precio, String imagen) {
}
