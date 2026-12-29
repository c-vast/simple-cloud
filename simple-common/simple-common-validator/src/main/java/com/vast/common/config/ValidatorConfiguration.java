package com.vast.common.config;

import org.hibernate.validator.messageinterpolation.ResourceBundleMessageInterpolator;
import org.springframework.context.MessageSource;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.validation.beanvalidation.LocaleContextMessageInterpolator;
import org.springframework.validation.beanvalidation.LocalValidatorFactoryBean;
import org.springframework.validation.beanvalidation.MessageSourceResourceBundleLocator;

/**
 * 校验配置：使用 Spring MessageSource 解析校验注解中的 {@code {validation.xxx}} 占位符，
 * 并跟随 {@code LocaleContextHolder} 中的当前请求语言，同时保持 fail-fast 行为。
 */
@Configuration
public class ValidatorConfiguration {

    @Bean
    public LocalValidatorFactoryBean validator(MessageSource messageSource) {
        LocalValidatorFactoryBean factory = new LocalValidatorFactoryBean();
        factory.setValidationMessageSource(messageSource);
        factory.setMessageInterpolator(new LocaleContextMessageInterpolator(
                new ResourceBundleMessageInterpolator(new MessageSourceResourceBundleLocator(messageSource))));
        factory.getValidationPropertyMap().put("hibernate.validator.fail_fast", "true");
        return factory;
    }
}
