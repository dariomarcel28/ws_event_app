package com.kyotourbandata.events_api.dto;

public record InvitadoView(
        Long id,
        String nombreApellidos,
        String telefono,
        String correo,
        Integer estadoInvitado
) {}
