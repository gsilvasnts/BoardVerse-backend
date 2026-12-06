package br.com.boardverse.boardverse_backend.config;

import org.hibernate.cfg.AvailableSettings;
import org.springframework.boot.hibernate.autoconfigure.HibernatePropertiesCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class HibernateConfig {

    private static final int BATCH_FETCH_SIZE = 50;

    @Bean
    public HibernatePropertiesCustomizer batchFetchCustomizer() {
        return props -> props.put(AvailableSettings.DEFAULT_BATCH_FETCH_SIZE, BATCH_FETCH_SIZE);
    }
}
