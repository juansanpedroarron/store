// ===== Datos =====
let productos = [];   // la lista de productos que manda Java
const carrito = {};   // lo que eligió el cliente: { códigoProducto: cantidad }, por ejemplo { 1: 2, 3: 1 }

// ===== Al abrir la página =====
cargarProductos();

// Le pide a Java la lista de productos (GET /api/productos)
async function cargarProductos() {
    try {
        const respuesta = await fetch('/api/productos');
        productos = await respuesta.json();
        mostrarProductos();
        mostrarCarrito();
    } catch (e) {
        mostrarError('No se pudo conectar con la tienda. ¿Está funcionando el programa?');
    }
}

// ===== Productos =====

// Dibuja una tarjeta por cada producto
function mostrarProductos() {
    let html = '';
    for (const producto of productos) {
        html += `
            <div class="producto">
                <div class="foto">
                    <img src="img/${producto.imagen}" alt="${producto.nombre}" onerror="this.hidden = true">
                </div>
                <div class="info">
                    <p class="nombre">${producto.nombre}</p>
                    <p class="precio">$ ${plata(producto.precio)}</p>
                    <button onclick="agregar(${producto.id})">Agregar</button>
                </div>
            </div>`;
    }
    document.getElementById('lista-productos').innerHTML = html;
    document.getElementById('cantidad-productos').textContent = productos.length + ' productos';
}

// ===== Carrito =====

// Suma 1 unidad del producto (si no estaba, lo agrega)
function agregar(id) {
    if (carrito[id]) {
        carrito[id] = carrito[id] + 1;
    } else {
        carrito[id] = 1;
    }
    mostrarCarrito();
}

// Suma o resta unidades; si llega a 0, lo saca del carrito
function cambiarCantidad(id, cambio) {
    carrito[id] = carrito[id] + cambio;
    if (carrito[id] <= 0) {
        delete carrito[id];
    }
    mostrarCarrito();
}

// Saca el producto del carrito
function quitar(id) {
    delete carrito[id];
    mostrarCarrito();
}

// Dibuja el carrito y calcula el total que se ve en pantalla
// (el total oficial lo calcula Java en el ticket)
function mostrarCarrito() {
    let html = '';
    let total = 0;
    let unidades = 0;

    for (const id in carrito) {
        const producto = buscarProducto(id);
        const cantidad = carrito[id];
        const subtotal = producto.precio * cantidad;
        total = total + subtotal;
        unidades = unidades + cantidad;

        html += `
            <div class="linea">
                <span>${producto.nombre}</span>
                <span class="cantidad">
                    <button onclick="cambiarCantidad(${id}, -1)">−</button>
                    ${cantidad}
                    <button onclick="cambiarCantidad(${id}, 1)">+</button>
                </span>
                <span class="subtotal">$ ${plata(subtotal)}</span>
                <button class="quitar" onclick="quitar(${id})" title="Quitar">✕</button>
            </div>`;
    }

    if (html === '') {
        html = '<p class="vacio">Todavía no agregaste productos.</p>';
    }
    document.getElementById('carrito').innerHTML = html;
    document.getElementById('total').textContent = '$ ' + plata(total);
    document.getElementById('contador').textContent = unidades;
    mostrarError('');   // si el carrito cambió, borramos el error anterior
}

function buscarProducto(id) {
    for (const producto of productos) {
        if (producto.id === Number(id)) {
            return producto;
        }
    }
}

// ===== Pago =====

// Muestra el campo "¿Con cuánto pagás?" solo si es en efectivo
function cambiarFormaPago() {
    document.getElementById('campo-efectivo').hidden = (formaPagoElegida() !== 'EFECTIVO');
}

function formaPagoElegida() {
    return document.querySelector('input[name="pago"]:checked').value;
}

// Le manda la compra a Java (POST /api/compras) y muestra el ticket
async function pagar() {
    // 1. Armamos el pedido como lo espera Java
    const items = [];
    for (const id in carrito) {
        items.push({ productoId: Number(id), cantidad: carrito[id] });
    }

    let pagado = null;
    const textoPagado = document.getElementById('pagado').value;
    if (formaPagoElegida() === 'EFECTIVO' && textoPagado !== '') {
        pagado = Number(textoPagado);
    }

    const pedido = { items: items, formaPago: formaPagoElegida(), pagado: pagado };

    // 2. Se lo mandamos a Java
    try {
        const respuesta = await fetch('/api/compras', {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify(pedido)
        });
        const datos = await respuesta.json();

        // 3. Si Java encontró un error, lo mostramos; si no, mostramos el ticket
        if (!respuesta.ok) {
            mostrarError(datos.error);
            return;
        }
        mostrarError('');
        document.getElementById('texto-ticket').textContent = datos.ticket;
        document.getElementById('ticket').hidden = false;
    } catch (e) {
        mostrarError('No se pudo conectar con la tienda. ¿Está funcionando el programa?');
    }
}

// Cierra el ticket y vacía todo para empezar otra compra
function nuevaCompra() {
    for (const id in carrito) {
        delete carrito[id];
    }
    document.getElementById('pagado').value = '';
    document.getElementById('ticket').hidden = true;
    mostrarCarrito();
}

// ===== Ayudas =====

function mostrarError(mensaje) {
    document.getElementById('error').textContent = mensaje;
}

// Formato de plata de Uruguay: 1000 -> 1.000,00
function plata(numero) {
    return Number(numero).toLocaleString('es-UY', { minimumFractionDigits: 2, maximumFractionDigits: 2 });
}
