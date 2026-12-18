package io.github.juansanpedroarron.store;

import org.springframework.stereotype.Service;

import java.io.File;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * La lógica de la tienda: la lista de productos y el armado del ticket.
 * Con @Service, Spring crea un solo objeto de esta clase y se lo pasa a quien lo necesite.
 */
@Service
public class TiendaService {

    // Los productos de la tienda (precios con IVA incluido)
    private final List<Producto> productos = List.of(
            new Producto(1, "Yerba 1 kg", new BigDecimal("250"), "yerba.jpg"),
            new Producto(2, "Leche entera 1 L", new BigDecimal("42"), "leche.jpg"),
            new Producto(3, "Pan flauta", new BigDecimal("35"), "pan.jpg"),
            new Producto(4, "Arroz 1 kg", new BigDecimal("75"), "arroz.jpg"),
            new Producto(5, "Fideos 500 g", new BigDecimal("60"), "fideos.jpg"),
            new Producto(6, "Azúcar 1 kg", new BigDecimal("65"), "azucar.jpg"),
            new Producto(7, "Aceite 900 ml", new BigDecimal("120"), "aceite.jpg"),
            new Producto(8, "Café 250 g", new BigDecimal("210"), "cafe.jpg"),
            new Producto(9, "Huevos x 12", new BigDecimal("150"), "huevos.jpg"),
            new Producto(10, "Manteca 200 g", new BigDecimal("95"), "manteca.jpg"),
            new Producto(11, "Queso 500 g", new BigDecimal("280"), "queso.jpg"),
            new Producto(12, "Agua mineral 2 L", new BigDecimal("70"), "agua.jpg")
    );

    private final Path carpetaTickets;
    private int ultimoNumero;

    /** El que usa Spring: guarda los tickets en la carpeta "tickets" del proyecto. */
    public TiendaService() {
        this(Path.of("tickets"));
    }

    /** El que usan los tests: guarda los tickets en otra carpeta. */
    TiendaService(Path carpetaTickets) {
        this.carpetaTickets = carpetaTickets;
        this.ultimoNumero = contarTicketsGuardados();
    }

    public List<Producto> getProductos() {
        return productos;
    }

    /** Arma el ticket de la compra, lo guarda en un archivo y lo devuelve. */
    public synchronized Ticket comprar(Pedido pedido) {
        if (pedido == null || pedido.items() == null || pedido.items().isEmpty()) {
            throw new IllegalArgumentException("El carrito está vacío");
        }

        List<Linea> lineas = new ArrayList<>();
        for (Pedido.Item item : pedido.items()) {
            Producto producto = buscarProducto(item.productoId());
            lineas.add(new Linea(producto, item.cantidad()));
        }

        Ticket ticket = new Ticket(ultimoNumero + 1, LocalDateTime.now(), lineas,
                pedido.formaPago(), pedido.pagado());
        guardar(ticket);
        ultimoNumero = ultimoNumero + 1;
        return ticket;
    }

    private Producto buscarProducto(int id) {
        for (Producto producto : productos) {
            if (producto.id() == id) {
                return producto;
            }
        }
        throw new IllegalArgumentException("No existe el producto con código " + id);
    }

    /** Guarda el ticket como archivo de texto: tickets/ticket-0001.txt */
    private void guardar(Ticket ticket) {
        try {
            Files.createDirectories(carpetaTickets);
            String nombre = String.format("ticket-%04d.txt", ticket.getNumero());
            Files.writeString(carpetaTickets.resolve(nombre), ticket.texto());
        } catch (IOException e) {
            throw new UncheckedIOException("No se pudo guardar el ticket", e);
        }
    }

    /** Cuenta los tickets que ya hay, para seguir la numeración al reiniciar. */
    private int contarTicketsGuardados() {
        File[] archivos = carpetaTickets.toFile().listFiles();
        if (archivos == null) {
            return 0;
        }
        return archivos.length;
    }
}
