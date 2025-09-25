package com.kyotourbandata.events_api.data.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;

@Entity
@Data
@Table(name = "invitado")
public class Invitado {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name="nombre_apellidos", nullable=false, length=250)
    private String nombreApellidos;

    @Column(name="telefono", nullable=false, length=45)
    private String telefono; // guardamos normalizado (E.164) o tal cual si no se pudo

    @Column(name="correo", length=150)
    private String correo;

    @Column(name="estado_invitado", nullable=false)
    private Integer estadoInvitado = 1; // 1=activo, 0=baja

    @Column(name="fecha_creacion", nullable=false)
    private LocalDateTime fechaCreacion;

    @Column(name="fecha_modificacion")
    private LocalDateTime fechaModificacion;

    @Column(name="usuario_creacion", nullable=false)
    private Long usuarioCreacion;

    @Column(name="usuario_modificacion")
    private Long usuarioModificacion;

}
