package com.kyotourbandata.events_api.dto;

import java.time.LocalDateTime;

public record InviteDtos(
        Long idInvitado,
        String invitadoNombre,
        Long hitoId,
        String hitoNombre,
        int acompanantesPermitidos,
        LocalDateTime checkinAt
) {
}
