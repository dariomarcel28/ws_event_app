package com.kyotourbandata.events_api.dto;

import java.time.LocalDateTime;

public record HitoDto(
        Long id,
        String nombre,
        LocalDateTime fechaHora,
        int estadoInvitacion,
        int cantAcompanantes,
        LocalDateTime checkinAt
) {
}
