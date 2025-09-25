package com.kyotourbandata.events_api.data.entity;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Table(name = "usuario")
@Data
public class Usuario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String username;

    @Column(name = "full_name")
    private String fullName;

    @Column(nullable = false)
    private String password; // bcrypt PHP ($2y$...)

    @Column(name = "rol")
    private Integer rol;

    private String foto;
    private String email;
    private String phone;
}
