package com.kyotourbandata.events_api.dto;

import java.time.LocalDateTime;

public record HitoView(
        Long id,
        Long eventoId,
        String nombreHito,
        LocalDateTime fechaHora
) {}
