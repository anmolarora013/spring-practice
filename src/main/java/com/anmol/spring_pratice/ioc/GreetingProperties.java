package com.anmol.spring_pratice.ioc;

import jakarta.validation.constraints.NotBlank;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

@ConfigurationProperties(prefix = "greeting")
@Validated
public record GreetingProperties(@NotBlank String suffix,@NotBlank String prefix) {
}
