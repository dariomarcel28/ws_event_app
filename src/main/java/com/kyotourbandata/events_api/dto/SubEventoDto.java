package com.kyotourbandata.events_api.dto;

import java.util.List;

public record SubEventoDto(
        Long id,
        String nombre,       // si no hay nombre en la tabla, podés armar "Subevento #id" o usar 'lugar'
        String lugar,
        String direccion,
        List<HitoDto> hitos
) {
}
