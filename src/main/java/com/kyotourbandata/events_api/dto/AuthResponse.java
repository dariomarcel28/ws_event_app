package com.kyotourbandata.events_api.dto;

public record AuthResponse(
        String accessToken,
        UserView user) {
}

