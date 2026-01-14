package com.voyageconnect.config;

import org.springframework.context.MessageSource;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.support.ReloadableResourceBundleMessageSource;
import org.springframework.validation.beanvalidation.LocalValidatorFactoryBean;

/**
 * Configuration de la validation pour l'application.
 * 
 * Configure les validateurs et les messages de validation
 * pour une gestion cohérente des contraintes.
 * 
 * @author VoyageConnect Team
 * @version 1.0.0
 */
@Configuration
public class ValidationConfig {

    /**
     * Configure la source des messages de validation.
     * 
     * @return la source de messages configurée
     */
    @Bean
    public MessageSource messageSource() {
        ReloadableResourceBundleMessageSource messageSource = new ReloadableResourceBundleMessageSource();
        messageSource.setBasename("classpath:messages");
        messageSource.setDefaultEncoding("UTF-8");
        messageSource.setCacheSeconds(10);
        return messageSource;
    }

    /**
     * Configure le validateur avec la source de messages personnalisée.
     * 
     * @return le validateur configuré
     */
    @Bean
    public LocalValidatorFactoryBean validator() {
        LocalValidatorFactoryBean bean = new LocalValidatorFactoryBean();
        bean.setValidationMessageSource(messageSource());
        return bean;
    }
}
