package com.kyotourbandata.events_api.dto;

public record UpdateInvitadoRequest(
        String nombreApellidos,
        String telefono,
        String correo,
        Integer estadoInvitado // 1/0
) {}
