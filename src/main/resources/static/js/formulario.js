console.log("formulario.js cargado");

const formulario = document.querySelector(".formulario");

// null = pedido nuevo | objeto = editando un pedido existente
const editando = JSON.parse(sessionStorage.getItem("pedidoEditando"));

if (editando) {
    document.querySelector("#nombreCliente").value = editando.nombreCliente || "";
    document.querySelector("#telefono").value = editando.telefono || "";

    // el botón avisa que se están guardando cambios, no creando un pedido
    const botonGuardar = formulario.querySelector('button[type="submit"], input[type="submit"]');
    if (botonGuardar) {
        if (botonGuardar.tagName === "INPUT") botonGuardar.value = "Guardar cambios";
        else botonGuardar.textContent = "Guardar cambios";
    }
}

formulario.addEventListener("submit", async function(evento) {

    evento.preventDefault();

    const carrito = JSON.parse(sessionStorage.getItem("carrito")) || [];

    const esEdicion = editando !== null;
    const url = esEdicion ? "/api/pedidos/" + editando.id : "/api/pedidos";
    const metodo = esEdicion ? "PUT" : "POST";

    const respuesta = await fetch(url, {
        method: metodo,
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({
            nombreCliente: document.querySelector("#nombreCliente").value,
            telefonoCliente: document.querySelector("#telefono").value,
            productos: carrito
        })
    });

    if (!respuesta.ok) {
        const error = await respuesta.json().catch(() => ({}));
        const accion = esEdicion ? "guardar los cambios" : "crear el pedido";
        alert("No se pudo " + accion + (error.message ? ": " + error.message : "."));
        return;
    }

    const pedidoGuardado = await respuesta.json();

    // solo se limpia cuando el guardado salió bien
    sessionStorage.removeItem("carrito");
    sessionStorage.removeItem("pedidoEditando");

    console.log(esEdicion ? "Pedido modificado:" : "Pedido creado:", pedidoGuardado);

    window.location.href = "llegantes.html";
});