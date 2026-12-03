package com.mdmtracker.api;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@SpringBootApplication
@ConfigurationPropertiesScan
public class MdmApiApplication {

    public static void main(String[] args) {
        SpringApplication.run(MdmApiApplication.class, args);
    }
}
