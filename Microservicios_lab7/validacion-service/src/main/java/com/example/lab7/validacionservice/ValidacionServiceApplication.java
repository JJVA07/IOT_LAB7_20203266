package com.example.lab7.validacionservice;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

@SpringBootApplication
@EnableDiscoveryClient
public class ValidacionServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(ValidacionServiceApplication.class, args);
    }
}
