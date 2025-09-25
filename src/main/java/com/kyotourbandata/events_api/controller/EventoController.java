package com.kyotourbandata.events_api.controller;

import com.kyotourbandata.events_api.core.ApiResponse;
import com.kyotourbandata.events_api.dto.EventoCreateRequest;
import com.kyotourbandata.events_api.dto.EventoUpdateRequest;
import com.kyotourbandata.events_api.dto.EventoView;
import com.kyotourbandata.events_api.service.EventoService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.SortDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/events")
@PreAuthorize("hasAnyAuthority('ROLE_4','ROLE_3')")
public class EventoController {

    private final EventoService eventoService;

    public EventoController(EventoService eventoService) {
        this.eventoService = eventoService;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<Page<EventoView>>> getEventsList(
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "10") int size,
            @SortDefault.SortDefaults({@SortDefault(sort = "fechaCreacion", direction = Sort.Direction.DESC)}) Sort sort) {

        return ResponseEntity.ok(eventoService.getEventsList(page, size, sort));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<EventoView>> get(@PathVariable Long id) {
        var view = eventoService.get(id);
        return ResponseEntity.ok(ApiResponse.ok(view));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<EventoView>> create(@Valid @RequestBody EventoCreateRequest eventoBody) {
        var view = eventoService.create(eventoBody);
        return ResponseEntity.status(201).body(ApiResponse.ok(view, "Created"));
    }

    @PatchMapping("/{id}")
    public ResponseEntity<ApiResponse<EventoView>> update(@PathVariable Long id,
                                                          @RequestBody EventoUpdateRequest req,
                                                          @RequestParam(required = false) Long userId) {
        var view = eventoService.update(id, req, userId);
        return ResponseEntity.ok(ApiResponse.ok(view, "Updated"));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Object>> delete(@PathVariable Long id,
                                                      @RequestParam(required = false) Long userId) {
        eventoService.deleteSoft(id, userId);
        return ResponseEntity.ok(ApiResponse.ok(null, "Deleted"));
    }
}
