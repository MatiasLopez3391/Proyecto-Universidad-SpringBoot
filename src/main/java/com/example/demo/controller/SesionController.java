package com.example.demo.controller;

import com.example.demo.config.RolesDesdeToken;
import com.example.demo.dto.sesion.SesionRespuesta;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * {@code GET /api/v1/sesion}: datos del usuario que hizo el pedido.
 *
 * @author Matías López
 * @since 2026
 */
@RestController
@RequestMapping("/api/v1/sesion")
public class SesionController {

    @GetMapping
    public SesionRespuesta sesion(@AuthenticationPrincipal Jwt token, JwtAuthenticationToken autenticacion) {
        boolean administrador = autenticacion.getAuthorities().contains(RolesDesdeToken.ADMINISTRADOR);
        return new SesionRespuesta(token.getClaimAsString("email"), token.getClaimAsString("name"), administrador);
    }
}
