package com.kyotourbandata.events_api.dto;

public record UserView(
        Long id,
        String username,
        String fullName,
        Integer rol,
        String email,
        String foto,
        String phone) {
}
