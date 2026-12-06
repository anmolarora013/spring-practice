package com.anmol.spring_pratice.rest;

import java.math.BigDecimal;

public record AccountResponse(Long id, String holderName, BigDecimal balance, AccountStatus status) {}
