package com.kyotourbandata.events_api.controller;

import com.kyotourbandata.events_api.core.ApiResponse;
import com.kyotourbandata.events_api.dto.*;
import com.kyotourbandata.events_api.security.JwtUser;
import com.kyotourbandata.events_api.service.InvitadoService;
import jakarta.validation.Valid;
import org.springframework.data.domain.*;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping
@PreAuthorize("hasAnyAuthority('ROLE_4','ROLE_3')")
public class InvitadoController {

    private final InvitadoService service;

    public InvitadoController(InvitadoService service) {
        this.service = service;
    }

    // Agenda del anfitrión
    @GetMapping("/guests")
    public ResponseEntity<ApiResponse<Page<InvitadoView>>> agenda(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) String q,
            Authentication auth
    ) {
        JwtUser me = (JwtUser) auth.getPrincipal();
        Pageable pageable = PageRequest.of(page, Math.min(size, 100), Sort.by("fechaCreacion").descending());
        Page<InvitadoView> result = service.listAgenda(pageable, me.id(), q);
        return ResponseEntity.ok(new ApiResponse<>(true, "OK", result, null));
    }

    @PostMapping("/guests")
    public ResponseEntity<ApiResponse<InvitadoView>> upsert(@Valid @RequestBody CreateInvitadoRequest req, Authentication auth) {
        JwtUser me = (JwtUser) auth.getPrincipal();
        InvitadoView r = service.upsertInAgenda(req, me.id());
        return ResponseEntity.status(201).body(ApiResponse.ok(r, "Created"));
    }

    @PatchMapping("/guests/{id}")
    public ResponseEntity<ApiResponse<InvitadoView>> update(@PathVariable Long id,
                                                            @RequestBody UpdateInvitadoRequest req,
                                                            Authentication auth) {
        JwtUser me = (JwtUser) auth.getPrincipal();
        InvitadoView r = service.updateInvitado(id, req, me.id());
        return ResponseEntity.ok(ApiResponse.ok(r, "Updated"));
    }

    @DeleteMapping("/guests/{id}")
    public ResponseEntity<ApiResponse<Object>> delete(@PathVariable Long id, Authentication auth) {
        JwtUser me = (JwtUser) auth.getPrincipal();
        service.deleteSoft(id, me.id());
        return ResponseEntity.ok(ApiResponse.ok(null, "Deleted"));
    }

    @GetMapping("/{hitoId}/guests")
    public ResponseEntity<ApiResponse<Page<GuestInHitoRow>>> listByHito(
            @PathVariable Long hitoId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) String q,
            Authentication auth
    ) {
        var me = (JwtUser) auth.getPrincipal();
        var pageable = PageRequest.of(page, Math.min(size, 100), Sort.by("nombreApellidos").ascending());
        var result = service.listGuestsByHito(hitoId, pageable, me.id(), q);
        return ResponseEntity.ok(ApiResponse.ok(result, "OK"));
    }

    @PostMapping("/hitos/{hitoId}/guests")
    public ResponseEntity<ApiResponse<InvitadoHitoView>> addToHito(@PathVariable Long hitoId,
                                                                   @Valid @RequestBody AddToHitoRequest req,
                                                                   Authentication auth) {
        JwtUser me = (JwtUser) auth.getPrincipal();
        var r = service.addToHito(hitoId, req, me.id());
        return ResponseEntity.status(201).body(ApiResponse.ok(r, "Linked"));
    }

    @PatchMapping("/hitos/{hitoId}/guests/{idInvitado}")
    public ResponseEntity<ApiResponse<InvitadoHitoView>> updateInHito(@PathVariable Long hitoId,
                                                                      @PathVariable Long idInvitado,
                                                                      @RequestBody UpdateInvitacionRequest req,
                                                                      Authentication auth) {
        JwtUser me = (JwtUser) auth.getPrincipal();
        var r = service.updateInHito(hitoId, idInvitado, req, me.id());
        return ResponseEntity.ok(ApiResponse.ok(r, "Updated"));
    }

    @DeleteMapping("/hitos/{hitoId}/guests/{idInvitado}")
    public ResponseEntity<ApiResponse<Object>> removeFromHito(@PathVariable Long hitoId,
                                                              @PathVariable Long idInvitado,
                                                              Authentication auth) {
        JwtUser me = (JwtUser) auth.getPrincipal();
        service.removeFromHito(hitoId, idInvitado, me.id());
        return ResponseEntity.ok(ApiResponse.ok(null, "Unlinked"));
    }

    // Bulk
    @PostMapping("/guests/bulk")
    public ResponseEntity<ApiResponse<BulkResponse>> bulk(@RequestBody java.util.List<BulkInvitadoItem> items,
                                                          Authentication auth) {
        JwtUser me = (JwtUser) auth.getPrincipal();
        var r = service.bulkUpsert(items, me.id());
        Map<String, Object> meta = Map.of("requested", items.size());
        return ResponseEntity.ok(new ApiResponse<>(true, "OK", r, null));
    }

    @GetMapping("/hitos/{hitoId}/guests/summary")
    public ResponseEntity<ApiResponse<HitoGuestSummary>> summary(@PathVariable Long hitoId, Authentication auth) {
        var me = (JwtUser) auth.getPrincipal();
        var s = service.summaryByHito(hitoId, me.id());
        return ResponseEntity.ok(ApiResponse.ok(s, "OK"));
    }

}
