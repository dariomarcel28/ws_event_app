package com.kyotourbandata.events_api.dto;

import java.util.List;

public record RsvpRequest(List<RsvpItem> respuestas) {
}
