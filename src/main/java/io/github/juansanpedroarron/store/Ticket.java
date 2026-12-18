package io.github.juansanpedroarron.store;

import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;

/** El ticket de una compra: qué se compró, cuánto salió y cómo se pagó. */
public final class Ticket {

    private static final int ANCHO = 42;

    private final int numero;
    private final LocalDateTime fechaHora;
    private final List<Linea> lineas;
    private final FormaPago formaPago;
    private final BigDecimal pagado;

    public Ticket(int numero, LocalDateTime fechaHora, List<Linea> lineas,
                  FormaPago formaPago, BigDecimal pagado) {
        if (lineas == null || lineas.isEmpty()) {
            throw new IllegalArgumentException("El carrito está vacío");
        }
        if (formaPago == null) {
            throw new IllegalArgumentException("Elegí una forma de pago");
        }
        this.numero = numero;
        this.fechaHora = fechaHora;
        this.lineas = List.copyOf(lineas);
        this.formaPago = formaPago;

        if (formaPago == FormaPago.TARJETA) {
            // Con tarjeta se paga justo el total
            this.pagado = total();
        } else {
            // En efectivo hay que pagar el total o más
            if (pagado == null) {
                throw new IllegalArgumentException("Indicá con cuánto pagás");
            }
            if (pagado.compareTo(total()) < 0) {
                throw new IllegalArgumentException(
                        "El pago no alcanza: faltan $ " + plata(total().subtract(pagado)));
            }
            this.pagado = pagado;
        }
    }

    /** Suma de todas las líneas. */
    public BigDecimal total() {
        BigDecimal suma = new BigDecimal("0.00");
        for (Linea linea : lineas) {
            suma = suma.add(linea.subtotal());
        }
        return suma;
    }

    /** Cuántas unidades se compraron en total (2 yerbas + 3 leches = 5). */
    public int cantidadProductos() {
        int cantidad = 0;
        for (Linea linea : lineas) {
            cantidad = cantidad + linea.cantidad();
        }
        return cantidad;
    }

    /** Lo que se devuelve al cliente. Con tarjeta siempre es 0. */
    public BigDecimal vuelto() {
        return pagado.subtract(total());
    }

    public int getNumero() {
        return numero;
    }

    /** Arma el ticket como texto, listo para mostrar o guardar. */
    public String texto() {
        String doble = "=".repeat(ANCHO) + "\n";
        String simple = "-".repeat(ANCHO) + "\n";
        String fecha = fechaHora.format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"));

        StringBuilder t = new StringBuilder();
        t.append(doble);
        t.append(centrar("STORE"));
        t.append(doble);
        t.append(fila("Ticket N.º " + String.format("%04d", numero), fecha));
        t.append(simple);
        for (Linea linea : lineas) {
            t.append(String.format("%-16s %3d x %8s %10s\n",
                    linea.producto().nombre(), linea.cantidad(),
                    plata(linea.producto().precio()), plata(linea.subtotal())));
        }
        t.append(simple);
        t.append("Cantidad de productos: ").append(cantidadProductos()).append("\n");
        t.append(fila("TOTAL", "$ " + plata(total())));
        t.append("(IVA incluido)\n");
        t.append(simple);
        if (formaPago == FormaPago.EFECTIVO) {
            t.append(fila("Pago en efectivo:", "$ " + plata(pagado)));
            t.append(fila("Vuelto:", "$ " + plata(vuelto())));
        } else {
            t.append(fila("Pago con tarjeta:", "$ " + plata(pagado)));
        }
        t.append(doble);
        t.append(centrar("¡Gracias por su compra!"));
        return t.toString();
    }

    // ---------- Ayudas para el formato ----------

    /** Texto a la izquierda y valor a la derecha, en una línea de 42 caracteres. */
    private static String fila(String izquierda, String derecha) {
        return String.format("%-26s%16s\n", izquierda, derecha);
    }

    /** Centra un texto en la línea. */
    private static String centrar(String texto) {
        int espacios = (ANCHO - texto.length()) / 2;
        return " ".repeat(espacios) + texto + "\n";
    }

    /** Formato de plata de Uruguay: 1000 -> 1.000,00 */
    private static String plata(BigDecimal monto) {
        DecimalFormat formato = new DecimalFormat("#,##0.00",
                DecimalFormatSymbols.getInstance(Locale.forLanguageTag("es-UY")));
        return formato.format(monto);
    }
}
