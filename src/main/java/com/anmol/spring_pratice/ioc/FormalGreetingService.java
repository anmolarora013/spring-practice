package com.anmol.spring_pratice.ioc;

import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

@Service
@Profile("formal")
public class FormalGreetingService implements GreetingService{
    public final String suffix;
    public final String prefix;
    public FormalGreetingService( GreetingProperties props) {
        this.suffix = props.suffix();
        this.prefix = props.prefix();
    }

    @Override
    public String greet(String name) {
        return prefix +name+"?"
                + suffix;
    }
}
