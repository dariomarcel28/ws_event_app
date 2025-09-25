package com.kyotourbandata.events_api.dto;

public record BulkResultItem(
        String telefono,
        String correo,
        String status,  // CREATED | UPDATED | LINKED | SKIPPED | ERROR
        String reason,
        Long idInvitado,
        Long linkId
) {}
