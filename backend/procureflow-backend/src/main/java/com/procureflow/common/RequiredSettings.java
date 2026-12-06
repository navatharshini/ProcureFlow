package com.procureflow.common;

import java.util.List;
import org.springframework.beans.factory.config.BeanFactoryPostProcessor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.env.Environment;

/** Stops the app at startup, before any database work, when a required setting is missing. */
@Configuration
public class RequiredSettings {

    private static final List<String> REQUIRED = List.of("spring.datasource.password", "app.jwt.secret");

    // static: this runs before normal beans are created
    @Bean
    static BeanFactoryPostProcessor requiredSettingsCheck(Environment environment) {
        return beanFactory -> {
            for (String key : REQUIRED) {
                try {
                    environment.getRequiredProperty(key);
                } catch (RuntimeException e) {
                    throw new IllegalStateException("Required setting '" + key + "' is missing. "
                            + "Set DB_PASSWORD and JWT_SECRET, or start with SPRING_PROFILES_ACTIVE=dev.", e);
                }
            }
        };
    }
}