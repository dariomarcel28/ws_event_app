package com.kyotourbandata.events_api.service;

import com.kyotourbandata.events_api.core.ApiResponse;
import com.kyotourbandata.events_api.data.entity.Evento;
import com.kyotourbandata.events_api.data.repository.EventoRepository;
import com.kyotourbandata.events_api.dto.EventoCreateRequest;
import com.kyotourbandata.events_api.dto.EventoUpdateRequest;
import com.kyotourbandata.events_api.dto.EventoView;
import com.kyotourbandata.events_api.security.JwtUser;
import com.kyotourbandata.events_api.utils.SecurityUtils;
import jakarta.transaction.Transactional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Objects;

@Service
@Transactional
public class EventoServiceImpl implements EventoService {

    private final EventoRepository eventoRepository;

    public EventoServiceImpl(EventoRepository eventoRepository) {
        this.eventoRepository = eventoRepository;
    }

    @Override
    @Transactional
    public ApiResponse<Page<EventoView>> getEventsList(int page, int size, Sort sort) {
        Pageable pageable = PageRequest.of(page, size, sort);

        JwtUser jwtUser = SecurityUtils.getCurrentUser();
        Long userId = Objects.nonNull(jwtUser) ? jwtUser.id() : null;

        if (Objects.isNull(userId)) {
            return new ApiResponse<>(false, "Usuario no existe", null, null);
        }

        Page<Evento> eventoList = eventoRepository.findByEstadoEventoAndUsuarioCreacion(1, userId, pageable);
        return new ApiResponse<>(true, "OK", eventoList.map(this::toView), null);
    }

    @Override
    @Transactional
    public EventoView get(Long id) {
        Evento evento = eventoRepository.findById(id).orElseThrow(() -> new IllegalArgumentException("Evento not found"));
        return toView(evento);
    }

    @Override
    public EventoView create(EventoCreateRequest req) {
        validateDates(req.fechaInicio(), req.fechaFin());
        Long userId = SecurityUtils.getCurrentUserId();
        var now = LocalDateTime.now();

        if (Objects.isNull(userId)){
            throw new IllegalArgumentException("Usuario no existe");
        }

        Evento evento = new Evento();
        evento.setTipoEvento(req.tipoEvento());
        evento.setNombreEvento(req.nombreEvento());
        evento.setDescripcionEvento(req.descripcionEvento());
        evento.setFechaInicio(req.fechaInicio());
        evento.setFechaFin(req.fechaFin());
        evento.setEstadoEvento(1);
        evento.setUsuarioCreacion(userId);
        evento.setFechaCreacion(now);

        eventoRepository.save(evento);
        return toView(evento);
    }

    @Override
    public EventoView update(Long id, EventoUpdateRequest eventoUpdateRequest, Long userId) {
        Evento evento = eventoRepository.findById(id).orElseThrow(() -> new IllegalArgumentException("Evento not found"));

        if (eventoUpdateRequest.tipoEvento() != null) evento.setTipoEvento(eventoUpdateRequest.tipoEvento());
        if (eventoUpdateRequest.nombreEvento() != null) evento.setNombreEvento(eventoUpdateRequest.nombreEvento());
        if (eventoUpdateRequest.descripcionEvento() != null)
            evento.setDescripcionEvento(eventoUpdateRequest.descripcionEvento());
        if (eventoUpdateRequest.fechaInicio() != null) evento.setFechaInicio(eventoUpdateRequest.fechaInicio());
        if (eventoUpdateRequest.fechaFin() != null) evento.setFechaFin(eventoUpdateRequest.fechaFin());
        if (eventoUpdateRequest.estadoEvento() != null) evento.setEstadoEvento(eventoUpdateRequest.estadoEvento());

        // Validar coherencia de fechas si cambió alguna
        if (eventoUpdateRequest.fechaInicio() != null || eventoUpdateRequest.fechaFin() != null) {
            validateDates(evento.getFechaInicio(), evento.getFechaFin());
        }

        evento.setFechaModificacion(LocalDateTime.now());
        evento.setUsuarioModificacion(userId != null ? userId : evento.getUsuarioModificacion());

        return toView(evento);
    }

    @Override
    public void deleteSoft(Long id, Long userId) {
        Evento evento = eventoRepository.findById(id).orElseThrow(() -> new IllegalArgumentException("Evento not found"));
        evento.setEstadoEvento(0);
        evento.setFechaModificacion(LocalDateTime.now());
        evento.setUsuarioModificacion(userId != null ? userId : evento.getUsuarioModificacion());
    }

    private void validateDates(LocalDate inicio, LocalDate fin) {
        if (fin.isBefore(inicio)) {
            throw new IllegalArgumentException("fecha_fin must be >= fecha_inicio");
        }
    }

    private EventoView toView(Evento evento) {
        return new EventoView(
                evento.getId(),
                evento.getTipoEvento(),
                evento.getNombreEvento(),
                evento.getDescripcionEvento(),
                evento.getFechaInicio(),
                evento.getFechaFin(),
                evento.getEstadoEvento(),
                evento.getFechaCreacion(),
                evento.getFechaModificacion(),
                evento.getUsuarioCreacion(),
                evento.getUsuarioModificacion()
        );
    }
}
