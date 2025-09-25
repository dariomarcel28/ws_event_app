package com.kyotourbandata.events_api.data.repository;

import com.kyotourbandata.events_api.data.entity.InvitadoEvento;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface InvitadoEventoRepository extends JpaRepository<InvitadoEvento, Long> {
    Optional<InvitadoEvento> findByCodigo(String codigo);
}
