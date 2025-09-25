package com.kyotourbandata.events_api.data.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;

@Entity
@Data
@Table(name = "invitado_programa")
public class InvitadoPrograma {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name="id_invitado", nullable=false)
    private Long idInvitado;

    @Column(name="id_hito", nullable=false)
    private Long hitoId;

    @Column(name="estado_invitacion", nullable=false)
    private Integer estadoInvitacion = 1; // 1=pendiente, 2=confirmado, 3=declinado, 4=tentativo

    @Column(name="cant_acompanantes", nullable=false)
    private Integer cantAcompanantes = 4; // default acordado

    @Column(name="fecha_creacion", nullable=false)
    private LocalDateTime fechaCreacion;

    @Column(name="checkin_at")
    private LocalDateTime checkinAt;

    @Column(name="checkin_by")
    private Long checkinBy;

    @Column(name="fecha_modificacion")
    private LocalDateTime fechaModificacion;

    @Column(name="usuario_creacion", nullable=false)
    private Long usuarioCreacion;

    @Column(name="usuario_modificacion")
    private Long usuarioModificacion;

}
