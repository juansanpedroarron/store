package io.github.juansanpedroarron.store;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

/**
 * La API: las direcciones que usa la página para hablar con Java.
 * GET  /api/productos -> devuelve la lista de productos
 * POST /api/compras   -> recibe el carrito y devuelve el ticket
 */
@RestController
@RequestMapping("/api")
public class TiendaController {

    private final TiendaService tienda;

    // Spring nos pasa el TiendaService que creó
    public TiendaController(TiendaService tienda) {
        this.tienda = tienda;
    }

    @GetMapping("/productos")
    public List<Producto> productos() {
        return tienda.getProductos();
    }

    @PostMapping("/compras")
    public Map<String, String> comprar(@RequestBody Pedido pedido) {
        Ticket ticket = tienda.comprar(pedido);
        return Map.of("ticket", ticket.texto());
    }

    // Si algún dato está mal, responde "400 Bad Request" con el mensaje del error
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, String>> error(IllegalArgumentException e) {
        return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
    }
}
