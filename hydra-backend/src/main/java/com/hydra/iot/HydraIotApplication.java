package com.hydra.iot;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

// Exclude DataSourceAutoConfiguration until database connection is configured
@SpringBootApplication
public class HydraIotApplication {

    public static void main(String[] args) {
        SpringApplication.run(HydraIotApplication.class, args);
    }

}
