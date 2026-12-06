package com.anmol.spring_pratice.ioc;

import jakarta.annotation.PostConstruct;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@ConfigurationPropertiesScan
@SpringBootApplication
public class SpringPraticeApplication {

	@PostConstruct
	public void init() {
		System.out.println(">>> FormalGreetingService created and ready");
	}

	public static void main(String[] args) {
		SpringApplication.run(SpringPraticeApplication.class, args);
	}

}
