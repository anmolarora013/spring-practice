package com.anmol.spring_pratice.ioc;

import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

@Service
@Profile("casual")
public class CasualGreetingService implements GreetingService {
    @Override
    public String greet(String name) {
        return "Hello "+name;
    }
}
