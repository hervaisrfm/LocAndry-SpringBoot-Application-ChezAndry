package com.locandry;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class LocandryBackendApplication {

    public static void main(String[] args) {
        SpringApplication.run(LocandryBackendApplication.class, args);
    }
}