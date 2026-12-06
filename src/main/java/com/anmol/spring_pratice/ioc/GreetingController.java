package com.anmol.spring_pratice.ioc;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class GreetingController {
    final GreetingService greetingService;
    public GreetingController(GreetingService greetingService){
        this.greetingService = greetingService;
    }
    @GetMapping("/greet")
    public String greet(@RequestParam String name){
        return greetingService.greet(name);
    }
}
