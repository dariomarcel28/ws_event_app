package com.kyotourbandata.events_api.service;

import com.kyotourbandata.events_api.dto.CreateHitoRequest;
import com.kyotourbandata.events_api.dto.HitoView;
import com.kyotourbandata.events_api.dto.UpdateHitoRequest;

import java.util.List;

public interface ProgramaEventoService {
    List<HitoView> listByEvent(Long eventId, Long ownerId);
    HitoView create(Long eventId, CreateHitoRequest req, Long ownerId);
    HitoView update(Long eventId, Long hitoId, UpdateHitoRequest req, Long ownerId);
    void archive(Long eventId, Long hitoId, Long ownerId); // soft delete

}
