package com.anmol.spring_pratice.rest;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

import java.util.TimeZone;

@ConfigurationPropertiesScan
@SpringBootApplication
public class AccountApplication {
    public static void main(String[] args) {
        System.out.println(TimeZone.getDefault());
        System.out.println(System.getProperty("user.timezone"));
        SpringApplication.run(AccountApplication.class, args);
    }
}
