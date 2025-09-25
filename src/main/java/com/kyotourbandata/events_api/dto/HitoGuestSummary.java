package com.kyotourbandata.events_api.dto;

public record HitoGuestSummary(
        long total,
        long pendientes,
        long confirmados,
        long declinados,
        long acompanantesConfirmados
) {}