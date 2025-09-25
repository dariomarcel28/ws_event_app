package com.kyotourbandata.events_api.service;

import com.kyotourbandata.events_api.core.ApiResponse;
import com.kyotourbandata.events_api.dto.EventoCreateRequest;
import com.kyotourbandata.events_api.dto.EventoUpdateRequest;
import com.kyotourbandata.events_api.dto.EventoView;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Sort;

public interface EventoService {

    ApiResponse<Page<EventoView>> getEventsList(int page, int size, Sort sort);

    EventoView get(Long id);
    EventoView create(EventoCreateRequest req);
    EventoView update(Long id, EventoUpdateRequest req, Long userId);
    void deleteSoft(Long id, Long userId);

}
