package com.anmol.spring_pratice;

import jakarta.annotation.PostConstruct;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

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
