package com.kyotourbandata.events_api.data.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;

@Entity
@Data
@Table(name = "subevento")
public class Subevento {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "id_evento", nullable = false)
    private Long idEvento;

    @Column(name = "direccion", nullable = false)
    private String direccion;

    @Column(name = "lugar", nullable = false)
    private String lugar;

    @Column(name = "coord_lat", nullable = false)
    private String coordLat;

    @Column(name = "coord_lon", nullable = false)
    private String coordLon;

    @Column(name = "referencia")
    private String referencia;

    @Column(name = "fechahora_ini", nullable = false)
    private LocalDateTime fechaHoraIni;

    @Column(name = "fechahora_fin", nullable = false)
    private LocalDateTime fechaHoraFin;

    @Column(name = "fecha_creacion", nullable = false)
    private LocalDateTime fechaCreacion;

    @Column(name = "fecha_modificacion")
    private LocalDateTime fechaModificacion;

    @Column(name = "usuario_creacion", nullable = false)
    private Long usuarioCreacion;

    @Column(name = "usuario_modificacion")
    private Long usuarioModificacion;

    // 1=activo (ajusta según tu catálogo)
    @Column(name = "estado_subevento", nullable = false)
    private Integer estadoSubevento;

}
