package com.kyotourbandata.events_api.dto;

import java.time.LocalDateTime;
import java.util.List;

public record InviteView(
        GuestDto invitado,
        EventDto evento,
        List<SubEventoDto> subeventos,
        LocalDateTime deadline,
        int estadoEvento
) {
}
