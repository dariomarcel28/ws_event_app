package com.kyotourbandata.events_api.dto;

public record BulkInvitadoItem(
        String nombreApellidos,
        String telefono,
        String correo,
        Long hitoId,            // opcional: si viene, además se vincula al hito
        Integer cantAcompanantes
) {}
