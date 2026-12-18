package com.example.demo.config;

import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.webmvc.test.autoconfigure.MockMvcBuilderCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.TestPropertySource;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;

/**
 * Configura las pruebas para que cada pedido de MockMvc llegue, por defecto,
 * con el token de un administrador. Así las pruebas que no tratan sobre
 * seguridad no cambian. Una prueba puede pedir otro usuario con
 * {@code .with(UsuariosDePrueba.lector())}, que reemplaza al de por defecto.
 *
 * <p>También define el proyecto de Firebase y la lista de administradores,
 * que la aplicación exige para arrancar.</p>
 *
 * @author Matías López
 * @since 2026
 */
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
@Import(ComoAdministrador.PedidosDeAdministrador.class)
@TestPropertySource(properties = {
        "app.seguridad.firebase-project-id=" + UsuariosDePrueba.PROYECTO,
        "app.seguridad.administradores=" + UsuariosDePrueba.ADMINISTRADOR
})
public @interface ComoAdministrador {

    @TestConfiguration(proxyBeanMethods = false)
    class PedidosDeAdministrador {

        @Bean
        MockMvcBuilderCustomizer pedidosDeAdministrador() {
            return mvc -> mvc.defaultRequest(get("/").with(UsuariosDePrueba.administrador()));
        }
    }
}
