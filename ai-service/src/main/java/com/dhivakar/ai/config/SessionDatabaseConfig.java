
package com.dhivakar.ai.config;

import javax.sql.DataSource;

import org.springframework.ai.session.SessionRepository;
import org.springframework.ai.session.jdbc.JdbcSessionRepository;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class SessionDatabaseConfig {

    @Bean
    public SessionRepository sessionRepository(
            @Qualifier("dataSource") DataSource dataSource) {

        return JdbcSessionRepository.builder().dataSource(dataSource).build();
    }
}
