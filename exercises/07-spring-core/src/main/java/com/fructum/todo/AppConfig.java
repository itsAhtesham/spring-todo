package com.fructum.todo;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;

@Configuration(proxyBeanMethods = false)
@ComponentScan
public class AppConfig {
    @Bean
    TaskOutput console() {
        return title -> System.out.println("Task: " + title);
    }

    @Bean
    TaskOutput file() {
        return title -> System.out.println("Simulated file: " + title);
    }
}
