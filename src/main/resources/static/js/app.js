/*
 * DevAula · app.js
 * Semana 03: menú móvil, detalle del curso, contador del mensaje de contacto.
 */
(function () {
    'use strict';

    /* ---------- Menú de navegación móvil ---------- */
    var botonMenu = document.getElementById('botonMenu');
    var menuPrincipal = document.getElementById('menuPrincipal');

    if (botonMenu && menuPrincipal) {
        var cerrarMenu = function () {
            botonMenu.setAttribute('aria-expanded', 'false');
            botonMenu.setAttribute('aria-label', 'Abrir menú de navegación');
            menuPrincipal.classList.remove('abierto');
        };

        botonMenu.addEventListener('click', function () {
            var abierto = botonMenu.getAttribute('aria-expanded') === 'true';
            botonMenu.setAttribute('aria-expanded', String(!abierto));
            botonMenu.setAttribute('aria-label', abierto ? 'Abrir menú de navegación' : 'Cerrar menú de navegación');
            menuPrincipal.classList.toggle('abierto', !abierto);
        });

        document.addEventListener('keydown', function (evento) {
            if (evento.key === 'Escape' && menuPrincipal.classList.contains('abierto')) {
                cerrarMenu();
                botonMenu.focus();
            }
        });

        window.addEventListener('resize', function () {
            if (window.innerWidth > 900 && menuPrincipal.classList.contains('abierto')) {
                cerrarMenu();
            }
        });
    }

    /* ---------- Inscripción simulada ---------- */
    var btnInscribir = document.getElementById('btnInscribir');
    var estadoInscripcion = document.getElementById('estadoInscripcion');

    if (btnInscribir && estadoInscripcion) {
        btnInscribir.addEventListener('click', function () {
            estadoInscripcion.textContent = '¡Listo! Tu inscripción simulada fue registrada. Te escribiremos con los siguientes pasos.';
            estadoInscripcion.hidden = false;
            btnInscribir.textContent = 'Inscripción registrada';
            btnInscribir.disabled = true;
        });
    }

    /* ---------- Compartir curso ---------- */
    var btnCompartir = document.getElementById('btnCompartir');
    var estadoCompartir = document.getElementById('estadoCompartir');

    if (btnCompartir && estadoCompartir) {
        btnCompartir.addEventListener('click', function () {
            var url = window.location.origin + btnCompartir.getAttribute('data-url');
            var titulo = btnCompartir.getAttribute('data-titulo') || document.title;

            function confirmar() {
                estadoCompartir.textContent = 'Enlace copiado al portapapeles.';
            }

            function copiarConRespaldo() {
                var campo = document.createElement('textarea');
                campo.value = url;
                campo.setAttribute('readonly', '');
                campo.style.position = 'fixed';
                campo.style.opacity = '0';
                document.body.appendChild(campo);
                campo.select();
                try {
                    document.execCommand('copy');
                    confirmar();
                } catch (error) {
                    estadoCompartir.textContent = 'No se pudo copiar el enlace. Copia esta dirección: ' + url;
                }
                document.body.removeChild(campo);
            }

            if (navigator.share) {
                navigator.share({ title: titulo, url: url }).then(confirmar).catch(function () { /* usuario canceló */ });
            } else if (navigator.clipboard && navigator.clipboard.writeText) {
                navigator.clipboard.writeText(url).then(confirmar).catch(copiarConRespaldo);
            } else {
                copiarConRespaldo();
            }
        });
    }

    /* ---------- Contador de caracteres del mensaje de contacto ---------- */
    var mensaje = document.getElementById('mensaje');
    var contadorMensaje = document.getElementById('contadorMensaje');

    if (mensaje && contadorMensaje) {
        var actualizarContador = function () {
            var largo = mensaje.value.trim().length;
            contadorMensaje.textContent = largo + ' / 1000 caracteres · mínimo 10';
            contadorMensaje.classList.toggle('contador--ok', largo >= 10);
        };

        mensaje.addEventListener('input', actualizarContador);
        actualizarContador();
    }
})();

/* ---------- Semana 09: foco accesible en la alerta de errores ---------- */
(function () {
    'use strict';
    var alerta = document.getElementById('alertaErrores');
    if (alerta) {
        alerta.focus();
    }
})();

/* ---------- Semana 11: espera visual al enviar formularios ---------- */
(function () {
    'use strict';
    var formularios = document.querySelectorAll('form.formulario, form.tarea-form, form.buscador');
    Array.prototype.forEach.call(formularios, function (formulario) {
        formulario.addEventListener('submit', function () {
            var boton = formulario.querySelector('button[type="submit"]');
            if (boton && !boton.disabled) {
                boton.setAttribute('aria-busy', 'true');
                boton.textContent = 'Procesando…';
            }
        });
    });
})();
