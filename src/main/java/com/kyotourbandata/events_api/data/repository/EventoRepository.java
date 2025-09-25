package com.kyotourbandata.events_api.data.repository;

import com.kyotourbandata.events_api.data.entity.Evento;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface EventoRepository extends JpaRepository<Evento, Long> {
    Page<Evento> findByEstadoEvento(Integer estado, Pageable pageable);
    Page<Evento> findByEstadoEventoAndUsuarioCreacion(Integer estado, Long usuarioId, Pageable pageable);
    Optional<Evento> findByIdAndUsuarioCreacion(Long id, Long ownerId);

}

