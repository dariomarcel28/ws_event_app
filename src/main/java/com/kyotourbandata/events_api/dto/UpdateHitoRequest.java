package com.kyotourbandata.events_api.dto;

import java.time.LocalDateTime;

public record UpdateHitoRequest(
        String nombreHito,
        LocalDateTime fechaHora,
        String lugar,
        String direccion,
        String referencias,
        String coordLat,
        String coordLon,
        Integer estadoHito // 1/0
) {}
