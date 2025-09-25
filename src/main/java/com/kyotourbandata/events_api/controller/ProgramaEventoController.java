package com.kyotourbandata.events_api.controller;

import com.kyotourbandata.events_api.core.ApiResponse;
import com.kyotourbandata.events_api.dto.CreateHitoRequest;
import com.kyotourbandata.events_api.dto.HitoView;
import com.kyotourbandata.events_api.dto.UpdateHitoRequest;
import com.kyotourbandata.events_api.security.JwtUser;
import com.kyotourbandata.events_api.service.ProgramaEventoService;
import com.kyotourbandata.events_api.utils.SecurityUtils;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/events")
@PreAuthorize("hasAnyAuthority('ROLE_4','ROLE_3')")
public class ProgramaEventoController {

    private final ProgramaEventoService programaEventoService;

    public ProgramaEventoController(ProgramaEventoService programaEventoService) {
        this.programaEventoService = programaEventoService;
    }

    @GetMapping("/{eventId}/hitos")
    public ResponseEntity<ApiResponse<List<HitoView>>> listByEvent(@PathVariable Long eventId, Authentication auth) {
        var me = (JwtUser) auth.getPrincipal();
        return ResponseEntity.ok(ApiResponse.ok(programaEventoService.listByEvent(eventId, me.id()), "OK"));
    }

    @PostMapping("/{eventId}/hitos")
    public ResponseEntity<ApiResponse<HitoView>> create(@PathVariable Long eventId,
                                                        @Valid @RequestBody CreateHitoRequest req) {
        var me = SecurityUtils.getCurrentUserId();
        var r = programaEventoService.create(eventId, req, me);
        return ResponseEntity.status(201).body(ApiResponse.ok(r, "Created"));
    }

    @PatchMapping("/{eventId}/hitos/{hitoId}")
    public ResponseEntity<ApiResponse<HitoView>> update(@PathVariable Long eventId, @PathVariable Long hitoId,
                                                        @RequestBody UpdateHitoRequest req,
                                                        Authentication auth) {
        var me = (JwtUser) auth.getPrincipal();
        var r = programaEventoService.update(eventId, hitoId, req, me.id());
        return ResponseEntity.ok(ApiResponse.ok(r, "Updated"));
    }

    @DeleteMapping("/{eventId}/hitos/{hitoId}")
    public ResponseEntity<ApiResponse<Object>> archive(@PathVariable Long eventId, @PathVariable Long hitoId,
                                                       Authentication auth) {
        var me = (JwtUser) auth.getPrincipal();
        programaEventoService.archive(eventId, hitoId, me.id());
        return ResponseEntity.ok(ApiResponse.ok(null, "Archived"));
    }

}
