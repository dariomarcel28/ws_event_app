package com.kyotourbandata.events_api.service;

import com.kyotourbandata.events_api.data.entity.ProgramaEvento;
import com.kyotourbandata.events_api.data.repository.EventoRepository;
import com.kyotourbandata.events_api.data.repository.ProgramaEventoRepository;
import com.kyotourbandata.events_api.dto.CreateHitoRequest;
import com.kyotourbandata.events_api.dto.HitoView;
import com.kyotourbandata.events_api.dto.UpdateHitoRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class ProgramaEventoServiceImpl implements ProgramaEventoService {

    private final ProgramaEventoRepository programaEventoRepository;
    private final EventoRepository eventoRepo;

    public ProgramaEventoServiceImpl(ProgramaEventoRepository programaEventoRepository, EventoRepository eventoRepo) {
        this.programaEventoRepository = programaEventoRepository;
        this.eventoRepo = eventoRepo;
    }

    @Override @Transactional(readOnly = true)
    public List<HitoView> listByEvent(Long eventId, Long ownerId) {
        // validar propiedad del evento
        eventoRepo.findByIdAndUsuarioCreacion(eventId, ownerId)
                .orElseThrow(() -> new IllegalArgumentException("Evento no encontrado o no pertenece al usuario"));
        var list = programaEventoRepository.findByIdSubeventoAndUsuarioCreacionOrderByFechaHoraAsc(eventId, ownerId);
        return list.stream().filter(h -> h.getEstadoHito() == null || h.getEstadoHito() == 1)
                .map(h -> new HitoView(h.getId(), h.getIdSubevento(), h.getNombreHito(), h.getFechaHora()))
                .toList();
    }

    @Override
    public HitoView create(Long eventId, CreateHitoRequest req, Long ownerId) {
        eventoRepo.findByIdAndUsuarioCreacion(eventId, ownerId)
                .orElseThrow(() -> new IllegalArgumentException("Evento no encontrado o no pertenece al usuario"));

        var now = LocalDateTime.now();
        var hito = new ProgramaEvento();
        hito.setIdSubevento(eventId);
        hito.setNombreHito(req.nombreHito().trim());
        hito.setFechaHora(req.fechaHora());
        hito.setReferencias(req.referencias());
        hito.setEstadoHito(1);
        hito.setFechaCreacion(now);
        hito.setUsuarioCreacion(ownerId);
        programaEventoRepository.save(hito);

        return new HitoView(hito.getId(), hito.getIdSubevento(), hito.getNombreHito(), hito.getFechaHora());
    }

    @Override
    public HitoView update(Long eventId, Long hitoId, UpdateHitoRequest req, Long ownerId) {
        // validar propiedad (evento y hito)
        eventoRepo.findByIdAndUsuarioCreacion(eventId, ownerId)
                .orElseThrow(() -> new IllegalArgumentException("Evento no encontrado o no pertenece al usuario"));
        var hito = programaEventoRepository.findByIdAndUsuarioCreacion(hitoId, ownerId)
                .orElseThrow(() -> new IllegalArgumentException("Hito no encontrado"));

        if (req.nombreHito() != null && !req.nombreHito().isBlank()) hito.setNombreHito(req.nombreHito().trim());
        if (req.fechaHora() != null) hito.setFechaHora(req.fechaHora());
        if (req.referencias() != null) hito.setReferencias(req.referencias());
        if (req.estadoHito() != null) hito.setEstadoHito(req.estadoHito());

        hito.setFechaModificacion(LocalDateTime.now());
        hito.setUsuarioModificacion(ownerId);

        return new HitoView(hito.getId(), hito.getIdSubevento(), hito.getNombreHito(), hito.getFechaHora());
    }

    @Override
    public void archive(Long eventId, Long hitoId, Long ownerId) {
        eventoRepo.findByIdAndUsuarioCreacion(eventId, ownerId)
                .orElseThrow(() -> new IllegalArgumentException("Evento no encontrado o no pertenece al usuario"));
        var hito = programaEventoRepository.findByIdAndUsuarioCreacion(hitoId, ownerId)
                .orElseThrow(() -> new IllegalArgumentException("Hito no encontrado"));
        hito.setEstadoHito(0);
        hito.setFechaModificacion(LocalDateTime.now());
        hito.setUsuarioModificacion(ownerId);
    }

}
