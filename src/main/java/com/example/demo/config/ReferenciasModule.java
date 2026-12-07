package com.example.demo.config;

import com.example.demo.model.Base;
import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.databind.BeanDescription;
import com.fasterxml.jackson.databind.JavaType;
import com.fasterxml.jackson.databind.JsonSerializer;
import com.fasterxml.jackson.databind.SerializationConfig;
import com.fasterxml.jackson.databind.SerializerProvider;
import com.fasterxml.jackson.databind.module.SimpleModule;
import com.fasterxml.jackson.databind.ser.BeanPropertyWriter;
import com.fasterxml.jackson.databind.ser.BeanSerializerModifier;
import org.hibernate.Hibernate;

import java.io.IOException;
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
 * @author Matías López
 * @since 2026
 */
public class ReferenciasModule extends SimpleModule {

    public ReferenciasModule() {
        super("ReferenciasModule");
        setSerializerModifier(new BeanSerializerModifier() {
            @Override
            public List<BeanPropertyWriter> changeProperties(SerializationConfig config,
                                                             BeanDescription beanDesc,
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

    private static void escribirReferencia(Object valor, JsonGenerator gen) throws IOException {
        Base entidad = (Base) Hibernate.unproxy(valor);
        gen.writeStartObject();
        gen.writeNumberField("id", entidad.getId());
        gen.writeStringField("etiqueta", entidad.getEtiqueta());
        gen.writeEndObject();
    }

    /** Escribe una entidad relacionada como {@code {id, etiqueta}}. */
    static class ReferenciaSerializer extends JsonSerializer<Object> {
        @Override
        public void serialize(Object valor, JsonGenerator gen, SerializerProvider proveedor) throws IOException {
            escribirReferencia(valor, gen);
        }
    }

    /** Escribe una lista de entidades relacionadas como lista de {@code {id, etiqueta}}. */
    static class ListaDeReferenciasSerializer extends JsonSerializer<Object> {
        @Override
        public void serialize(Object valor, JsonGenerator gen, SerializerProvider proveedor) throws IOException {
            gen.writeStartArray();
            for (Object elemento : (Collection<?>) valor) {
                escribirReferencia(elemento, gen);
            }
            gen.writeEndArray();
        }
    }
}
