package com.kyotourbandata.events_api.service;

import com.kyotourbandata.events_api.data.entity.*;
import com.kyotourbandata.events_api.data.repository.*;
import com.kyotourbandata.events_api.dto.*;
import com.kyotourbandata.events_api.utils.common.RSVP;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class InviteService {

    private final InvitadoEventoRepository invitadoEventoRepo;
    private final InvitadoProgramaRepository invitadoProgramaRepo;
    private final ProgramaEventoRepository programaEventoRepo;
    private final SubeventoRepository subeventoRepo;
    private final EventoRepository eventoRepo;
    private final InvitadoRepository invitadoRepo;

    @Value("${app.checkin.requireConfirmed:true}")
    private boolean requireConfirmed;

    public InviteService(InvitadoEventoRepository invitadoEventoRepo,
                         InvitadoProgramaRepository invitadoProgramaRepo,
                         ProgramaEventoRepository programaEventoRepo,
                         SubeventoRepository subeventoRepo,
                         EventoRepository eventoRepo,
                         InvitadoRepository invitadoRepo) {
        this.invitadoEventoRepo = invitadoEventoRepo;
        this.invitadoProgramaRepo = invitadoProgramaRepo;
        this.programaEventoRepo = programaEventoRepo;
        this.subeventoRepo = subeventoRepo;
        this.eventoRepo = eventoRepo;
        this.invitadoRepo = invitadoRepo;
    }

    // ========= PUBLIC: obtener datos por token =========
    @Transactional(readOnly = true)
    public InviteView loadByCode(String code) {
        InvitadoEvento ie = invitadoEventoRepo.findByCodigo(code)
                .orElseThrow(() -> new IllegalArgumentException("Invitación inválida"));

        if (ie.getFechaExpiracion() != null && ie.getFechaExpiracion().isBefore(LocalDateTime.now())) {
            throw new IllegalStateException("Invitación expirada");
        }

        Invitado invitado = invitadoRepo.findById(ie.getIdInvitado())
                .orElseThrow(() -> new IllegalStateException("Invitado inexistente"));
        Evento evento = eventoRepo.findById(ie.getIdEvento())
                .orElseThrow(() -> new IllegalStateException("Evento inexistente"));

        // Hitos a los que este invitado está asignado dentro del evento
        List<Long> hitoIds = invitadoProgramaRepo.findHitoIdsByInvitadoAndEvento(ie.getIdInvitado(), ie.getIdEvento());

        if (hitoIds.isEmpty()) {
            // No tiene hitos asignados: devolver estructura básica
            return new InviteView(
                    new GuestDto(invitado.getId(), invitado.getNombreApellidos(), invitado.getTelefono(), invitado.getCorreo()),
                    new EventDto(evento.getId(), evento.getNombreEvento(), evento.getFechaInicio(), evento.getFechaFin()),
                    List.of(),
                    ie.getFechaExpiracion(),
                    ie.getEstadoInvitacion() == null ? RSVP.PENDIENTE : ie.getEstadoInvitacion()
            );
        }

        // Mapa invitado_programa por hito
        List<InvitadoPrograma> links = invitadoProgramaRepo.findByHitoIdInAndIdInvitado(hitoIds, ie.getIdInvitado());
        Map<Long, InvitadoPrograma> ipByHito = links.stream()
                .collect(Collectors.toMap(InvitadoPrograma::getHitoId, Function.identity()));

        // Hitos y subeventos
        List<ProgramaEvento> hitos = programaEventoRepo.findByIdIn(hitoIds);
        Set<Long> subIds = hitos.stream().map(ProgramaEvento::getIdSubevento).collect(Collectors.toSet());
        Map<Long, Subevento> subById = subeventoRepo.findAllById(subIds).stream()
                .collect(Collectors.toMap(Subevento::getId, Function.identity()));

        // Armar DTOs agrupando por subevento
        Map<Long, List<HitoDto>> hitosPorSub = new LinkedHashMap<>();
        for (ProgramaEvento hito : hitos) {
            InvitadoPrograma invitadoPrograma = ipByHito.get(hito.getId());
            int estado = invitadoPrograma != null && invitadoPrograma.getEstadoInvitacion() != null ? invitadoPrograma.getEstadoInvitacion() : RSVP.PENDIENTE;
            int acomp = invitadoPrograma != null && invitadoPrograma.getCantAcompanantes() != null ? invitadoPrograma.getCantAcompanantes() : 0;

            HitoDto hitoDto = new HitoDto(
                    hito.getId(),
                    hito.getNombreHito(),
                    hito.getFechaHora(),                 // recuerda mapear @Column(name="feha_hora") en la entidad
                    estado,
                    acomp,
                    invitadoPrograma != null ? invitadoPrograma.getCheckinAt() : null
            );
            hitosPorSub.computeIfAbsent(hito.getIdSubevento(), k -> new ArrayList<>()).add(hitoDto);
        }

        List<SubEventoDto> subDtos = new ArrayList<>();
        for (var entry : hitosPorSub.entrySet()) {
            Subevento s = subById.get(entry.getKey());
            // Usamos "lugar" como “nombre” visible del subevento
            String nombreSub = (s.getLugar() != null && !s.getLugar().isBlank())
                    ? s.getLugar()
                    : ("Subevento #" + s.getId());

            List<HitoDto> ordenados = entry.getValue().stream()
                    .sorted(Comparator.comparing(HitoDto::fechaHora))
                    .toList();

            subDtos.add(new SubEventoDto(
                    s.getId(),
                    nombreSub,
                    s.getLugar(),
                    s.getDireccion(),
                    ordenados
            ));
        }
        subDtos.sort(Comparator.comparing(SubEventoDto::id));

        int estadoEvento = recomputeEventoState(ie.getIdInvitado(), ie.getIdEvento());

        return new InviteView(
                new GuestDto(invitado.getId(), invitado.getNombreApellidos(), invitado.getTelefono(), invitado.getCorreo()),
                new EventDto(evento.getId(), evento.getNombreEvento(), evento.getFechaInicio(), evento.getFechaFin()),
                subDtos,
                ie.getFechaExpiracion(),
                estadoEvento
        );
    }

    // ========= PUBLIC: RSVP =========
    @Transactional
    public void rsvp(String code, RsvpRequest req) {
        InvitadoEvento ie = invitadoEventoRepo.findByCodigo(code)
                .orElseThrow(() -> new IllegalArgumentException("Invitación inválida"));

        if (ie.getFechaExpiracion() != null && ie.getFechaExpiracion().isBefore(LocalDateTime.now())) {
            throw new IllegalStateException("Invitación expirada");
        }

        // Hitos válidos para este invitado en el evento
        Set<Long> validHitos = new HashSet<>(invitadoProgramaRepo
                .findHitoIdsByInvitadoAndEvento(ie.getIdInvitado(), ie.getIdEvento()));

        if (req != null && req.respuestas() != null) {
            for (RsvpItem it : req.respuestas()) {
                if (it == null) continue;
                if (!validHitos.contains(it.hitoId())) continue; // ignorar hito ajeno

                InvitadoPrograma ip = invitadoProgramaRepo
                        .findByHitoIdAndIdInvitado(it.hitoId(), ie.getIdInvitado())
                        .orElseThrow(() -> new IllegalArgumentException("Asignación no encontrada"));

                int estado = sane(it.estado());
                ip.setEstadoInvitacion(estado);
                ip.setCantAcompanantes(Math.max(0, it.acomp()));
                ip.setFechaModificacion(LocalDateTime.now());
                // ip.setUsuarioModificacion(null); // opcional, al ser público
            }
        }

        // Sincronizar estado a nivel evento según los hitos
        int newState = recomputeEventoState(ie.getIdInvitado(), ie.getIdEvento());
        ie.setEstadoInvitacion(newState);
        // NOTA: tu tabla no tiene responded_at → no seteamos nada más
    }

    // ========= HOST: CHECK-IN =========
    @Transactional
    public CheckinResult checkin(String code, Long hitoId, Long hostUserId) {
        InvitadoEvento ie = invitadoEventoRepo.findByCodigo(code)
                .orElseThrow(() -> new IllegalArgumentException("Invitación inválida"));

        InvitadoPrograma invitadoPrograma = invitadoProgramaRepo
                .findByHitoIdAndIdInvitado(hitoId, ie.getIdInvitado())
                .orElseThrow(() -> new IllegalArgumentException("El invitado no está asignado a este hito"));

        if (Objects.equals(invitadoPrograma.getEstadoInvitacion(), RSVP.DECLINADO)) {
            throw new IllegalStateException("Invitado declinado para este hito");
        }
        if (requireConfirmed && !Objects.equals(invitadoPrograma.getEstadoInvitacion(), RSVP.CONFIRMADO)) {
            throw new IllegalStateException("Requiere confirmación previa para check-in");
        }

        invitadoPrograma.setCheckinAt(LocalDateTime.now());
        invitadoPrograma.setCheckinBy(hostUserId);

        Invitado invitado = invitadoRepo.findById(ie.getIdInvitado()).orElseThrow();
        ProgramaEvento hito = programaEventoRepo.findById(hitoId).orElseThrow();

        return new CheckinResult(
                invitado.getId(),
                invitado.getNombreApellidos(),
                hito.getId(),
                hito.getNombreHito(),
                invitadoPrograma.getCantAcompanantes() != null ? invitadoPrograma.getCantAcompanantes() : 0,
                invitadoPrograma.getCheckinAt()
        );
    }

    // ========= Helpers =========
    @Transactional(readOnly = true)
    public int recomputeEventoState(Long idInvitado, Long eventoId) {
        List<Integer> estados = invitadoProgramaRepo.estadosPorInvitadoEvento(idInvitado, eventoId);
        if (estados == null || estados.isEmpty()) return RSVP.PENDIENTE;
        if (estados.stream().anyMatch(s -> Objects.equals(s, RSVP.CONFIRMADO))) return RSVP.CONFIRMADO;
        if (estados.stream().allMatch(s -> Objects.equals(s, RSVP.DECLINADO))) return RSVP.DECLINADO;
        return RSVP.PENDIENTE;
    }

    private int sane(int s) {
        return (s == RSVP.PENDIENTE || s == RSVP.CONFIRMADO || s == RSVP.DECLINADO) ? s : RSVP.PENDIENTE;
    }
}
