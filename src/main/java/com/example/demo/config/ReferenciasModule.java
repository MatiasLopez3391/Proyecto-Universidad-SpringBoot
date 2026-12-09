package com.example.demo.config;

import com.example.demo.model.Base;
import org.hibernate.Hibernate;
import tools.jackson.core.JsonGenerator;
import tools.jackson.databind.BeanDescription;
import tools.jackson.databind.JavaType;
import tools.jackson.databind.SerializationConfig;
import tools.jackson.databind.SerializationContext;
import tools.jackson.databind.ValueSerializer;
import tools.jackson.databind.module.SimpleModule;
import tools.jackson.databind.ser.BeanPropertyWriter;
import tools.jackson.databind.ser.ValueSerializerModifier;

import java.util.Collection;
import java.util.List;

/**
 * Módulo de Jackson que devuelve las relaciones como referencias cortas.
 *
 * <p>Cuando una entidad tiene un campo que apunta a otra entidad (por ejemplo,
 * {@code Estudiante.universidad}), la API no devuelve la entidad completa sino
 * {@code {"id": 1, "etiqueta": "UNCuyo"}}. Las listas de entidades se devuelven
 * como listas de referencias.</p>
 *
 * <p>Así el frontend puede mostrar con quién está relacionado cada registro,
 * y se evitan las respuestas infinitas que aparecían cuando dos entidades se
 * referencian entre sí (proyecto → soluciones → proyecto → ...).</p>
 *
 * <p>Las relaciones {@code LAZY} llegan como proxies de Hibernate: se
 * desenvuelven con {@link Hibernate#unproxy(Object)} antes de leer el id y la
 * etiqueta, así que no hace falta un módulo de Jackson específico para
 * Hibernate.</p>
 *
 * @author Matías López
 * @since 2026
 */
public class ReferenciasModule extends SimpleModule {

    public ReferenciasModule() {
        super("ReferenciasModule");
        setSerializerModifier(new ValueSerializerModifier() {
            @Override
            public List<BeanPropertyWriter> changeProperties(SerializationConfig config,
                                                             BeanDescription.Supplier beanDesc,
                                                             List<BeanPropertyWriter> propiedades) {
                for (BeanPropertyWriter propiedad : propiedades) {
                    JavaType tipo = propiedad.getType();
                    if (esEntidad(tipo)) {
                        propiedad.assignSerializer(new ReferenciaSerializer());
                    } else if (tipo.isCollectionLikeType() && esEntidad(tipo.getContentType())) {
                        propiedad.assignSerializer(new ListaDeReferenciasSerializer());
                    }
                }
                return propiedades;
            }
        });
    }

    private static boolean esEntidad(JavaType tipo) {
        return tipo != null && Base.class.isAssignableFrom(tipo.getRawClass());
    }

    private static void escribirReferencia(Object valor, JsonGenerator gen) {
        Base entidad = (Base) Hibernate.unproxy(valor);
        gen.writeStartObject();
        gen.writeNumberProperty("id", entidad.getId());
        gen.writeStringProperty("etiqueta", entidad.getEtiqueta());
        gen.writeEndObject();
    }

    /** Escribe una entidad relacionada como {@code {id, etiqueta}}. */
    static class ReferenciaSerializer extends ValueSerializer<Object> {
        @Override
        public void serialize(Object valor, JsonGenerator gen, SerializationContext contexto) {
            escribirReferencia(valor, gen);
        }
    }

    /** Escribe una lista de entidades relacionadas como lista de {@code {id, etiqueta}}. */
    static class ListaDeReferenciasSerializer extends ValueSerializer<Object> {
        @Override
        public void serialize(Object valor, JsonGenerator gen, SerializationContext contexto) {
            gen.writeStartArray();
            for (Object elemento : (Collection<?>) valor) {
                escribirReferencia(elemento, gen);
            }
            gen.writeEndArray();
        }
    }
}
