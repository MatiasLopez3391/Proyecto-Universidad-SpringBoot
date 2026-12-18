package com.example.demo.config;

import org.springframework.core.convert.converter.Converter;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;

import java.util.Collection;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Decide los permisos de un usuario a partir de su token: si el correo está en
 * la lista de administradores recibe {@link #ADMINISTRADOR}; si no, ninguno, y
 * solo puede leer.
 *
 * <p>Los correos se comparan sin distinguir mayúsculas ni espacios, así que
 * {@code APP_ADMINS=" Ana@Gmail.com "} funciona igual que {@code ana@gmail.com}.</p>
 *
 * @author Matías López
 * @since 2026
 */
public class RolesDesdeToken implements Converter<Jwt, Collection<GrantedAuthority>> {

    /** Nombre del rol en las reglas de acceso ({@code hasRole("ADMIN")}). */
    public static final String ROL_ADMINISTRADOR = "ADMIN";

    /** Permiso que reciben los administradores. */
    public static final GrantedAuthority ADMINISTRADOR = new SimpleGrantedAuthority("ROLE_" + ROL_ADMINISTRADOR);

    private final Set<String> administradores;

    public RolesDesdeToken(Collection<String> administradores) {
        this.administradores = administradores.stream()
                .map(RolesDesdeToken::normalizar)
                .filter(correo -> !correo.isEmpty())
                .collect(Collectors.toUnmodifiableSet());
    }

    @Override
    public Collection<GrantedAuthority> convert(Jwt token) {
        String correo = token.getClaimAsString("email");
        return correo != null && administradores.contains(normalizar(correo))
                ? List.of(ADMINISTRADOR)
                : List.of();
    }

    /** {@code true} si no hay ningún administrador configurado. */
    public boolean sinAdministradores() {
        return administradores.isEmpty();
    }

    private static String normalizar(String correo) {
        return correo.strip().toLowerCase(Locale.ROOT);
    }
}
