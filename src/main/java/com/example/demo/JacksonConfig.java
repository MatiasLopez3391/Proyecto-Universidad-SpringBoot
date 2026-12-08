package com.example.demo;

import com.example.demo.config.ReferenciasModule;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.hibernate6.Hibernate6Module;
import org.springframework.context.annotation.Bean;
import org.springframework.http.ProblemDetail;
import org.springframework.http.converter.json.ProblemDetailJacksonMixin;
import org.springframework.context.annotation.Configuration;

/**
 * Configuración global del serializador JSON (Jackson).
 *
 * <p>Resuelve dos problemas comunes al serializar entidades JPA:</p>
 * <ol>
 *   <li><b>Proxies de Hibernate:</b> las relaciones {@code LAZY} generan
 *       objetos proxy que Jackson no sabe serializar. El
 *       {@link Hibernate6Module} le enseña a manejarlos.</li>
 *   <li><b>Recursión infinita:</b> las relaciones bidireccionales
 *       provocarían un {@code StackOverflowError}. El módulo lo corta
 *       al encontrar proxies no inicializados.</li>
 * </ol>
 *
 * @author Matías López
 * @version 1.0
 * @since 2026
 */
@Configuration
public class JacksonConfig {

    /**
     * Registra el {@link Hibernate6Module} en el {@link ObjectMapper} global.
     *
     * <p>{@code USE_TRANSIENT_ANNOTATION} se deshabilita para permitir
     * la serialización de campos {@code @Transient} cuando sea necesario.</p>
     *
     * @return el {@link ObjectMapper} configurado con soporte Hibernate 6
     */
    @Bean
    public ObjectMapper objectMapper() {
        ObjectMapper mapper = new ObjectMapper();
        Hibernate6Module hibernate6Module = new Hibernate6Module();
        hibernate6Module.disable(Hibernate6Module.Feature.USE_TRANSIENT_ANNOTATION);
        mapper.registerModule(hibernate6Module);
        mapper.registerModule(new ReferenciasModule());
        // Spring agrega este mixin a su ObjectMapper para que ProblemDetail (RFC 9457)
        // no escriba "properties": null. Como acá se reemplaza ese ObjectMapper,
        // hay que agregarlo a mano.
        mapper.addMixIn(ProblemDetail.class, ProblemDetailJacksonMixin.class);
        return mapper;
    }
}
