package com.kyotourbandata.events_api.dto;

import java.time.LocalDateTime;

public interface GuestInHitoRow {
    Long getAsignacionId();       // ip.id
    Long getIdInvitado();         // invitado.id
    String getNombreApellidos();  // invitado.nombreApellidos
    String getTelefono();         // invitado.telefono
    String getCorreo();           // invitado.correo
    Integer getEstadoInvitacion();// ip.estadoInvitacion (0/1/2)
    Integer getCantAcompanantes();// ip.cantAcompanantes
    LocalDateTime getCheckinAt(); // ip.checkinAt
}
