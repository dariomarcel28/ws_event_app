package com.kyotourbandata.events_api.dto;

public record UpdateInvitacionRequest(
        Integer cantAcompanantes,
        Integer estadoInvitacion
) {}
