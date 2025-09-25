package com.kyotourbandata.events_api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record EventoCreateRequest(
        @NotNull Integer tipoEvento,
        @NotBlank @Size(max = 150) String nombreEvento,
        @Size(max = 250) String descripcionEvento,
        @NotNull LocalDate fechaInicio,
        @NotNull LocalDate fechaFin
) {}
