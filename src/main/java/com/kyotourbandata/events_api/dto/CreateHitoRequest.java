package com.kyotourbandata.events_api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;

public record CreateHitoRequest(
        @NotBlank String nombreHito,
        @NotNull LocalDateTime fechaHora, // ISO: "2025-09-01T18:00:00"
        @NotBlank String lugar,
        @NotBlank String direccion,
        String referencias,
        @NotBlank String coordLat,
        @NotBlank String coordLon
) {}
