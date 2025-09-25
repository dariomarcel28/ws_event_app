package com.kyotourbandata.events_api.dto;

public record InvitadoHitoView(
        Long linkId,
        Long hitoId,
        Long idInvitado,
        String nombreApellidos,
        String telefono,
        String correo,
        Integer cantAcompanantes,
        Integer estadoInvitacion
) {}
