package com.kyotourbandata.events_api.dto;

import jakarta.validation.constraints.NotNull;

public record AddToHitoRequest(
        @NotNull Long idInvitado,
        Integer cantAcompanantes, // default 4
        Integer estadoInvitacion  // default 1
) {}
