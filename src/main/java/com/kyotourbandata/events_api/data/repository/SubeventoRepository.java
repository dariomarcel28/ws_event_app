package com.kyotourbandata.events_api.data.repository;

import com.kyotourbandata.events_api.data.entity.Subevento;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SubeventoRepository extends JpaRepository<Subevento, Long> {
}
