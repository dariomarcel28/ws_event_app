package com.kyotourbandata.events_api.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;

public record EventoView(
        Long id,
        Integer tipoEvento,
        String nombreEvento,
        String descripcionEvento,
        LocalDate fechaInicio,
        LocalDate fechaFin,
        Integer estadoEvento,
        LocalDateTime fechaCreacion,
        LocalDateTime fechaModificacion,
        Long usuarioCreacion,
        Long usuarioModificacion
) {}