package com.anmol.spring_pratice;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

@Service
@Profile("formal")
public class FormalGreetingService implements GreetingService{
    public final String suffix;
    public FormalGreetingService(@Value("${greeting.suffix}") String suffix) {
        this.suffix = suffix;
    }

    @Override
    public String greet(String name) {
        return "How are you doing "+name+"?"
                + suffix;
    }
}
