package com.kyotourbandata.events_api.dto;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.time.LocalDate;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record EventoUpdateRequest(
        Integer tipoEvento,
        String nombreEvento,
        String descripcionEvento,
        LocalDate fechaInicio,
        LocalDate fechaFin,
        Integer estadoEvento // opcional: permitir cerrar/cancelar
) {}
