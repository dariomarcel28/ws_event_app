package com.kyotourbandata.events_api.dto;

import jakarta.validation.constraints.NotBlank;

public record CreateInvitadoRequest(
        @NotBlank String nombreApellidos,
        String telefono, // al menos uno de telefono/correo (validaremos en service)
        String correo
) {}
