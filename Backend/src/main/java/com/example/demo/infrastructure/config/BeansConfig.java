package com.example.demo.infrastructure.config;

import java.util.Random;

import org.modelmapper.AbstractConverter;
import org.modelmapper.ModelMapper;
import org.modelmapper.config.Configuration.AccessLevel;
import org.modelmapper.convention.MatchingStrategies;
import org.springframework.context.annotation.Bean;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.example.demo.domain.model.Cara;
import com.example.demo.domain.service.GeneradorPartida;
import com.example.demo.domain.service.MonolitoFactory;
import com.example.demo.domain.service.ValidadorMovimiento;
import com.example.demo.infrastructure.persistence.entity.CaraEmbeddable;

/**
 * Beans de infraestructura. Los servicios de dominio (validador, generador,
 * fábrica) son POJOs puros que aquí se publican como beans (patrón Singleton
 * gestionado por Spring), manteniendo el dominio libre de anotaciones de framework.
 */
@org.springframework.context.annotation.Configuration
public class BeansConfig {

    /** ModelMapper: se usa EXCLUSIVAMENTE para el mapeo de persistencia (Dominio -> Entity). */
    @Bean
    public ModelMapper modelMapper() {
        ModelMapper mapper = new ModelMapper();
        mapper.getConfiguration()
            .setMatchingStrategy(MatchingStrategies.STRICT)
            .setFieldMatchingEnabled(true)
            .setFieldAccessLevel(AccessLevel.PRIVATE);
        // El VO de dominio Cara es un record: se mapea con un Converter explícito.
        mapper.addConverter(new AbstractConverter<Cara, CaraEmbeddable>() {
            @Override
            protected CaraEmbeddable convert(Cara cara) {
                return CaraEmbeddable.builder()
                    .figura(cara.figura())
                    .color(cara.color())
                    .build();
            }
        });
        return mapper;
    }

    @Bean
    public MonolitoFactory monolitoFactory() {
        return new MonolitoFactory();
    }

    @Bean
    public ValidadorMovimiento validadorMovimiento() {
        return new ValidadorMovimiento();
    }

    @Bean
    public Random random() {
        return new Random();
    }

    @Bean
    public GeneradorPartida generadorPartida(ValidadorMovimiento validador,
                                             MonolitoFactory factory,
                                             Random random) {
        return new GeneradorPartida(validador, factory, random);
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
