package com.kyotourbandata.events_api.controller;

import com.kyotourbandata.events_api.core.ApiResponse;
import com.kyotourbandata.events_api.data.entity.InvitadoEvento;
import com.kyotourbandata.events_api.data.repository.InvitadoEventoRepository;
import com.kyotourbandata.events_api.utils.common.TokenGenerator;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.*;

@RestController
@RequestMapping("/events/{eventId}/invites")
@PreAuthorize("hasRole('HOST') or hasAuthority('ROLE_HOST') or hasAuthority('ROLE_4')")
public class InviteIssueController {

    private final InvitadoEventoRepository invitadoEventoRepository;

    public InviteIssueController(InvitadoEventoRepository invitadoEventoRepository) {
        this.invitadoEventoRepository = invitadoEventoRepository;
    }

    public record IssueRequest(List<Long> idInvitado, LocalDateTime deadline) {}
    public record IssueResult(Long idInvitado, String codigo) {}

    @PostMapping("/issue")
    public ResponseEntity<ApiResponse<List<IssueResult>>> issue(@PathVariable Long eventId,
                                                                @RequestBody IssueRequest body) {
        List<IssueResult> out = new ArrayList<>();
        for (Long idInvitado : body.idInvitado()) {
            // buscar o crear
            InvitadoEvento invitadoEvento = invitadoEventoRepository.findAll().stream()
                    .filter(x -> Objects.equals(x .getIdEvento(), eventId) && Objects.equals(x.getIdInvitado(), idInvitado))
                    .findFirst()
                    .orElse(null);
            if (invitadoEvento == null) {
                invitadoEvento = new InvitadoEvento();
                invitadoEvento.setIdEvento(eventId);
                invitadoEvento.setIdInvitado(idInvitado);
            }
            if (invitadoEvento.getCodigo() == null || invitadoEvento.getCodigo().isBlank()) {
                invitadoEvento.setCodigo(TokenGenerator.newCode(20));
            }
            invitadoEvento.setFechaExpiracion(body.deadline());
            invitadoEventoRepository.save(invitadoEvento);
            out.add(new IssueResult(idInvitado, invitadoEvento.getCodigo()));
        }
        return ResponseEntity.ok(ApiResponse.ok(out, "Tokens emitidos"));
    }
}
