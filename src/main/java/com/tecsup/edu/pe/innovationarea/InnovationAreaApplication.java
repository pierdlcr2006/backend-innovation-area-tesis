package com.tecsup.edu.pe.innovationarea;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@SpringBootApplication
@ConfigurationPropertiesScan
public class InnovationAreaApplication {

    public static void main(String[] args) {
        SpringApplication.run(InnovationAreaApplication.class, args);
    }

}
