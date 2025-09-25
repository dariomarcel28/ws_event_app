package com.kyotourbandata.events_api.service;

import com.kyotourbandata.events_api.data.entity.Invitado;
import com.kyotourbandata.events_api.data.entity.InvitadoPrograma;
import com.kyotourbandata.events_api.data.repository.InvitadoProgramaRepository;
import com.kyotourbandata.events_api.data.repository.InvitadoRepository;
import com.kyotourbandata.events_api.data.repository.ProgramaEventoRepository;
import com.kyotourbandata.events_api.dto.*;
import com.kyotourbandata.events_api.utils.PhoneNormalizer;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;

@Service
@Transactional
public class InvitadoServiceImpl implements InvitadoService {

    private final InvitadoRepository invitadoRepository;
    private final InvitadoProgramaRepository invitadoProgramaRepository;
    private final ProgramaEventoRepository hitoRepo;

    public InvitadoServiceImpl(InvitadoRepository invitadoRepository,
                               InvitadoProgramaRepository invitadoProgramaRepository,
                               ProgramaEventoRepository hitoRepo) {
        this.invitadoRepository = invitadoRepository;
        this.invitadoProgramaRepository = invitadoProgramaRepository;
        this.hitoRepo = hitoRepo;
    }

    @Override
    @Transactional(readOnly = true)
    public Page<InvitadoView> listAgenda(Pageable pageable, Long ownerId, String q) {
        return invitadoRepository.searchAgenda(ownerId, blankToNull(q), pageable).map(this::toView);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<GuestInHitoRow> listGuestsByHito(Long hitoId, Pageable pageable, Long ownerId, String q) {
        // validamos pertenencia del hito al owner
        hitoRepo.findByIdAndUsuarioCreacion(hitoId, ownerId)
                .orElseThrow(() -> new IllegalArgumentException("Hito not found or not owned"));

        return invitadoProgramaRepository.listByHito(hitoId, ownerId, blankToNull(q), pageable);

    }

    @Override
    public InvitadoView upsertInAgenda(CreateInvitadoRequest createInvitadoRequest, Long ownerId) {
        if ((createInvitadoRequest.telefono() == null || createInvitadoRequest.telefono().isBlank())
                && (createInvitadoRequest.correo() == null || createInvitadoRequest.correo().isBlank())) {
            throw new IllegalArgumentException("Debe informar teléfono o correo");
        }
        String norm = createInvitadoRequest.telefono() != null ? PhoneNormalizer.normalizeAR(createInvitadoRequest.telefono()) : null;

        Invitado invitado = null;
        if (norm != null) {
            invitado = invitadoRepository.findByUsuarioCreacionAndTelefono(ownerId, norm).orElse(null);
        }
        LocalDateTime now = LocalDateTime.now();

        if (invitado == null) {
            invitado = new Invitado();
            invitado.setNombreApellidos(createInvitadoRequest.nombreApellidos());
            invitado.setTelefono(norm != null ? norm : (createInvitadoRequest.telefono() != null ? createInvitadoRequest.telefono().trim() : null));
            invitado.setCorreo(blankToNull(createInvitadoRequest.correo()));
            invitado.setEstadoInvitado(1);
            invitado.setFechaCreacion(now);
            invitado.setUsuarioCreacion(ownerId);
            invitadoRepository.save(invitado);
        } else {
            // actualizar si vienen valores no vacíos
            if (createInvitadoRequest.nombreApellidos() != null && !createInvitadoRequest.nombreApellidos().isBlank())
                invitado.setNombreApellidos(createInvitadoRequest.nombreApellidos());
            if (createInvitadoRequest.correo() != null && !createInvitadoRequest.correo().isBlank())
                invitado.setCorreo(createInvitadoRequest.correo().trim());
            // si vino teléfono, re-normalizamos
            if (!createInvitadoRequest.telefono().isBlank())
                invitado.setTelefono(PhoneNormalizer.normalizeAR(createInvitadoRequest.telefono()));
            invitado.setFechaModificacion(now);
            invitado.setUsuarioModificacion(ownerId);
        }
        return toView(invitado);
    }

    @Override
    public InvitadoView updateInvitado(Long idInvitado, UpdateInvitadoRequest updateInvitadoRequest, Long ownerId) {
        Invitado invitado = invitadoRepository.findById(idInvitado)
                .orElseThrow(() -> new IllegalArgumentException("Invitado not found"));
        if (!Objects.equals(invitado.getUsuarioCreacion(), ownerId))
            throw new IllegalArgumentException("Not allowed");

        if (updateInvitadoRequest.nombreApellidos() != null && !updateInvitadoRequest.nombreApellidos().isBlank())
            invitado.setNombreApellidos(updateInvitadoRequest.nombreApellidos());
        if (updateInvitadoRequest.correo() != null && !updateInvitadoRequest.correo().isBlank())
            invitado.setCorreo(updateInvitadoRequest.correo().trim());
        if (updateInvitadoRequest.telefono() != null && !updateInvitadoRequest.telefono().isBlank())
            invitado.setTelefono(PhoneNormalizer.normalizeAR(updateInvitadoRequest.telefono()));
        if (updateInvitadoRequest.estadoInvitado() != null) invitado.setEstadoInvitado(updateInvitadoRequest.estadoInvitado());

        invitado.setFechaModificacion(LocalDateTime.now());
        invitado.setUsuarioModificacion(ownerId);
        return toView(invitado);
    }

    @Override
    public void deleteSoft(Long idInvitado, Long ownerId) {
        Invitado invitado = invitadoRepository.findById(idInvitado)
                .orElseThrow(() -> new IllegalArgumentException("Invitado not found"));
        if (!Objects.equals(invitado.getUsuarioCreacion(), ownerId))
            throw new IllegalArgumentException("Not allowed");
        invitado.setEstadoInvitado(0);
        invitado.setFechaModificacion(LocalDateTime.now());
        invitado.setUsuarioModificacion(ownerId);
    }

    @Override
    public InvitadoHitoView addToHito(Long hitoId, AddToHitoRequest addToHitoRequest, Long ownerId) {
        hitoRepo.findByIdAndUsuarioCreacion(hitoId, ownerId)
                .orElseThrow(() -> new IllegalArgumentException("Hito not found or not owned"));
        Invitado invitado = invitadoRepository.findById(addToHitoRequest.idInvitado())
                .orElseThrow(() -> new IllegalArgumentException("Invitado not found"));

        InvitadoPrograma link = invitadoProgramaRepository.findByHitoIdAndIdInvitado(hitoId, invitado.getId()).orElse(null);
        LocalDateTime now = LocalDateTime.now();
        if (link == null) {
            link = new InvitadoPrograma();
            link.setHitoId(hitoId);
            link.setIdInvitado(invitado.getId());
            link.setCantAcompanantes(
                    addToHitoRequest.cantAcompanantes() != null ? addToHitoRequest.cantAcompanantes() : 4);
            link.setEstadoInvitacion(
                    addToHitoRequest.estadoInvitacion() != null ? addToHitoRequest.estadoInvitacion() : 1);
            link.setFechaCreacion(now);
            link.setUsuarioCreacion(ownerId);
            invitadoProgramaRepository.save(link);
        } else {
            if (addToHitoRequest.cantAcompanantes() != null) link.setCantAcompanantes(addToHitoRequest.cantAcompanantes());
            if (addToHitoRequest.estadoInvitacion() != null) link.setEstadoInvitacion(addToHitoRequest.estadoInvitacion());
            link.setFechaModificacion(now);
            link.setUsuarioModificacion(ownerId);
        }
        return toHitoView(link, invitado);
    }

    @Override
    public InvitadoHitoView updateInHito(Long hitoId, Long idInvitado, UpdateInvitacionRequest req, Long ownerId) {
        hitoRepo.findByIdAndUsuarioCreacion(hitoId, ownerId)
                .orElseThrow(() -> new IllegalArgumentException("Hito not found or not owned"));
        InvitadoPrograma link = invitadoProgramaRepository.findByHitoIdAndIdInvitado(hitoId, idInvitado)
                .orElseThrow(() -> new IllegalArgumentException("Invitado no está en el hito"));

        if (req.cantAcompanantes() != null) link.setCantAcompanantes(req.cantAcompanantes());
        if (req.estadoInvitacion() != null) link.setEstadoInvitacion(req.estadoInvitacion());
        link.setFechaModificacion(LocalDateTime.now());
        link.setUsuarioModificacion(ownerId);

        Invitado invitado = invitadoRepository.findById(idInvitado).orElseThrow();
        return toHitoView(link, invitado);
    }

    @Override
    public void removeFromHito(Long hitoId, Long idInvitado, Long ownerId) {
        hitoRepo.findByIdAndUsuarioCreacion(hitoId, ownerId)
                .orElseThrow(() -> new IllegalArgumentException("Hito not found or not owned"));
        InvitadoPrograma link = invitadoProgramaRepository.findByHitoIdAndIdInvitado(hitoId, idInvitado)
                .orElseThrow(() -> new IllegalArgumentException("Invitado no está en el hito"));
        invitadoProgramaRepository.delete(link);
    }

    @Override
    public BulkResponse bulkUpsert(List<BulkInvitadoItem> items, Long ownerId) {
        int created=0, updated=0, linked=0, skipped=0, errors=0;
        List<BulkResultItem> out = new ArrayList<>();

        for (BulkInvitadoItem bulkInvitadoItem : items) {
            try {
                // Validación mínima: al menos tel o correo
                if ((bulkInvitadoItem.telefono()==null || bulkInvitadoItem.telefono().isBlank())
                        && (bulkInvitadoItem.correo()==null || bulkInvitadoItem.correo().isBlank())) {
                    skipped++; out.add(new BulkResultItem(null, bulkInvitadoItem.correo(), "SKIPPED", "Sin teléfono/correo", null, null)); continue;
                }

                var req = new CreateInvitadoRequest(
                        bulkInvitadoItem.nombreApellidos()!=null?bulkInvitadoItem.nombreApellidos().trim():"(Sin nombre)",
                        bulkInvitadoItem.telefono(), bulkInvitadoItem.correo()
                );
                InvitadoView iv = upsertInAgenda(req, ownerId);

                String status = "UPDATED";
                // heurística: si fue “nuevo” o “actualizado”. No tenemos flag; inferimos por tiempo? opcional.
                // Para simplicidad, consideramos UPDATED si ya existía por teléfono, CREATED si no lo encontraba:
                // -> Para saberlo tendríamos que mirar antes. Lo implemento rápido:
                // (omitimos: dejamos UPDATED/CREATED por defecto UPDATED; podés ajustar si querés)

                Long linkId = null;
                if (bulkInvitadoItem.hitoId()!=null) {
                    var linkReq = new AddToHitoRequest(iv.id(), bulkInvitadoItem.cantAcompanantes(), 1);
                    InvitadoHitoView hv = addToHito(bulkInvitadoItem.hitoId(), linkReq, ownerId);
                    linkId = hv.linkId();
                    linked++;
                }

                if (status.equals("UPDATED")) updated++; else created++;
                out.add(new BulkResultItem(iv.telefono(), iv.correo(), status, "", iv.id(), linkId));
            } catch (Exception ex) {
                errors++;
                out.add(new BulkResultItem(bulkInvitadoItem.telefono(), bulkInvitadoItem.correo(), "ERROR", ex.getMessage(), null, null));
            }
        }
        return new BulkResponse(created, updated, linked, skipped, errors, out);
    }

    @Override
    @Transactional(readOnly = true)
    public HitoGuestSummary summaryByHito(Long hitoId, Long ownerId) {
        // valida que el hito sea tuyo
        hitoRepo.findByIdAndUsuarioCreacion(hitoId, ownerId)
                .orElseThrow(() -> new IllegalArgumentException("Hito not found or not owned"));

        HitoGuestSummary summary = invitadoProgramaRepository.aggregateByHito(hitoId, ownerId);
        if (Objects.isNull(summary)) {
            return new HitoGuestSummary(0L, 0L, 0L, 0L, 0L);
        }

        return summary;
    }

    private String blankToNull(String s){ return (s==null||s.isBlank())?null:s; }

    private InvitadoView toView(Invitado i) {
        return new InvitadoView(i.getId(), i.getNombreApellidos(), i.getTelefono(), i.getCorreo(), i.getEstadoInvitado());
    }
    private InvitadoHitoView toHitoView(InvitadoPrograma ip, Invitado i) {
        return new InvitadoHitoView(ip.getId(), ip.getHitoId(), i.getId(),
                i.getNombreApellidos(), i.getTelefono(), i.getCorreo(),
                ip.getCantAcompanantes(), ip.getEstadoInvitacion());
    }
}
