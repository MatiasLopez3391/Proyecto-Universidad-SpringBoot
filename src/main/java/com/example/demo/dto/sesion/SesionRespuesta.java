package com.example.demo.dto.sesion;

/**
 * Quién inició sesión y qué puede hacer, según el token que envió.
 * El frontend lo usa para mostrar el nombre y decidir qué botones mostrar;
 * los permisos los vuelve a comprobar el backend en cada pedido.
 *
 * @param correo         correo de la cuenta de Google
 * @param nombre         nombre de la cuenta de Google (puede faltar)
 * @param administrador  {@code true} si puede crear, editar y borrar
 *
 * @author Matías López
 * @since 2026
 */
public record SesionRespuesta(String correo, String nombre, boolean administrador) {
}
