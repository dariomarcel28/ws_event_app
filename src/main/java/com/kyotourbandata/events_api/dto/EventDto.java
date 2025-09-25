package com.kyotourbandata.events_api.dto;

import java.time.LocalDate;

public record EventDto(Long id, String nombre, LocalDate fechaInicio, LocalDate fechaFin) {
}
