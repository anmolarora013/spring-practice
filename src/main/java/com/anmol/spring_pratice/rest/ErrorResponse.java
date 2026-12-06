package com.anmol.spring_pratice.rest;

import java.time.Instant;

public record ErrorResponse(int status, String message, Instant timeStamp) {
}
