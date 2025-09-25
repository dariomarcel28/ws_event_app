package com.kyotourbandata.events_api.service;


import com.kyotourbandata.events_api.dto.*;
import org.springframework.data.domain.*;

public interface InvitadoService {
    Page<InvitadoView> listAgenda(Pageable pageable, Long ownerId, String q);
    Page<GuestInHitoRow> listGuestsByHito(Long hitoId, Pageable pageable, Long ownerId, String q);

    InvitadoView upsertInAgenda(CreateInvitadoRequest req, Long ownerId);
    InvitadoView updateInvitado(Long idInvitado, UpdateInvitadoRequest req, Long ownerId);
    void deleteSoft(Long idInvitado, Long ownerId);

    InvitadoHitoView addToHito(Long hitoId, AddToHitoRequest req, Long ownerId);
    InvitadoHitoView updateInHito(Long hitoId, Long idInvitado, UpdateInvitacionRequest req, Long ownerId);
    void removeFromHito(Long hitoId, Long idInvitado, Long ownerId);

    BulkResponse bulkUpsert(java.util.List<BulkInvitadoItem> items, Long ownerId);

    HitoGuestSummary summaryByHito(Long hitoId, Long ownerId);
}
