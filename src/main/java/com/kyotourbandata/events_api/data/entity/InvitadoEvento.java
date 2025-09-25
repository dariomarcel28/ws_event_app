package com.kyotourbandata.events_api.data.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;

@Entity
@Data
@Table(name = "invitado_evento")
public class InvitadoEvento {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "id_invitado", nullable = false)
    private Long idInvitado;

    @Column(name = "id_evento", nullable = false)
    private Long idEvento;

    // Token único (puede ser null hasta emitir)
    @Column(name = "codigo", unique = true)
    private String codigo;

    @Column(name = "fecha_expiracion")
    private LocalDateTime fechaExpiracion;

    // Nomenclador de alimentación (vegano/vegetariano/celíaco)
    @Column(name = "id_limitante", nullable = false)
    private Integer idLimitante;

    // 0=PENDIENTE, 1=CONFIRMADO, 2=DECLINADO
    @Column(name = "estado_invitacion", nullable = false)
    private Integer estadoInvitacion;

}
