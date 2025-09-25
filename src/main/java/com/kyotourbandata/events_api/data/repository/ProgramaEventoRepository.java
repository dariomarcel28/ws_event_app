package com.kyotourbandata.events_api.data.repository;

import com.kyotourbandata.events_api.data.entity.ProgramaEvento;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface ProgramaEventoRepository extends JpaRepository<ProgramaEvento, Long> {

    Optional<ProgramaEvento> findByIdAndUsuarioCreacion(Long id, Long usuarioId);

    List<ProgramaEvento> findByIdSubeventoAndUsuarioCreacionOrderByFechaHoraAsc(Long eventId, Long ownerId);

    List<ProgramaEvento> findByIdIn(Collection<Long> ids);

}
