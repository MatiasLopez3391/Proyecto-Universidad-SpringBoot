package com.example.demo.integracion;

import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.metamodel.EntityType;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.lang.annotation.Annotation;
import java.lang.reflect.AccessibleObject;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Separación entre el modelo y la API: las entidades solo describen cómo se
 * guardan los datos. El formato JSON y las reglas de validación de la API
 * están en los DTOs (paquete {@code dto}).
 */
class ModeloTest extends PruebaDeIntegracion {

    @Autowired
    private EntityManagerFactory emf;

    @Test
    @DisplayName("Las entidades no tienen anotaciones de Jackson ni de Bean Validation")
    void entidadesSinAnotacionesDeLaApi() {
        List<String> encontradas = new ArrayList<>();
        for (EntityType<?> entidad : emf.getMetamodel().getEntities()) {
            for (Class<?> clase = entidad.getJavaType(); clase != Object.class; clase = clase.getSuperclass()) {
                Stream.of(clase.getDeclaredFields(), clase.getDeclaredMethods())
                        .flatMap(Stream::of)
                        .map(AccessibleObject.class::cast)
                        .forEach(elemento -> {
                            for (Annotation anotacion : elemento.getAnnotations()) {
                                String paquete = anotacion.annotationType().getPackageName();
                                if (paquete.startsWith("com.fasterxml.jackson") || paquete.startsWith("jakarta.validation")) {
                                    encontradas.add(elemento + ": @" + anotacion.annotationType().getSimpleName());
                                }
                            }
                        });
            }
        }
        assertThat(encontradas).isEmpty();
    }
}
