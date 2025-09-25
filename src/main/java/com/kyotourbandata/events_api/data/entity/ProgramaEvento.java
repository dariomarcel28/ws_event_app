package com.kyotourbandata.events_api.data.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;

@Entity
@Data
@Table(name = "programa_evento")
public class ProgramaEvento {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "fecha_hora", nullable = false)
    private LocalDateTime fechaHora;

    @Column(name = "id_subevento")
    private Long idSubevento;

    @Column(name = "referencias", length = 4250)
    private String referencias;

    @Column(name = "nombre_hito", nullable = false, length = 100)
    private String nombreHito;

    @Column(name = "estado_hito")
    private Integer estadoHito = 1; // 1=activo, 0=archivado

    @Column(name = "fecha_creacion", nullable = false)
    private LocalDateTime fechaCreacion;

    @Column(name = "fecha_modificacion")
    private LocalDateTime fechaModificacion;

    @Column(name = "usuario_creacion", nullable = false)
    private Long usuarioCreacion;

    @Column(name = "usuario_modificacion")
    private Long usuarioModificacion;

}


