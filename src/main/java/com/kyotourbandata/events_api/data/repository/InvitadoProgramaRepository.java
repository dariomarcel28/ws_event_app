package com.kyotourbandata.events_api.data.repository;

import com.kyotourbandata.events_api.data.entity.InvitadoPrograma;
import com.kyotourbandata.events_api.dto.GuestInHitoRow;
import com.kyotourbandata.events_api.dto.HitoGuestSummary;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface InvitadoProgramaRepository extends JpaRepository<InvitadoPrograma, Long> {

    Optional<InvitadoPrograma> findByHitoIdAndIdInvitado(Long hitoId, Long idInvitado);

    List<InvitadoPrograma> findByHitoIdInAndIdInvitado(Collection<Long> hitoIds, Long idInvitado);

    // Hitos asignados a un invitado dentro de un evento (join: ip -> hito -> subevento -> evento)
    @Query("""
              select ip.hitoId
              from InvitadoPrograma ip
                join ProgramaEvento h on h.id = ip.hitoId
                join Subevento s on s.id = h.idSubevento
              where ip.idInvitado = :idInvitado and s.idEvento = :eventoId
            """)
    List<Long> findHitoIdsByInvitadoAndEvento(@Param("idInvitado") Long idInvitado,
                                              @Param("eventoId") Long eventoId);

    // Estados de todos los hitos de ese invitado en ese evento
    @Query("""
              select ip.estadoInvitacion
              from InvitadoPrograma ip
                join ProgramaEvento h on h.id = ip.hitoId
                join Subevento s on s.id = h.idSubevento
              where ip.idInvitado = :idInvitado and s.idEvento = :eventoId
            """)
    List<Integer> estadosPorInvitadoEvento(@Param("idInvitado") Long idInvitado,
                                           @Param("eventoId") Long eventoId);

    @Query(
            value = """
                    select
                      ip.id               as asignacionId,
                      g.id                as idInvitado,
                      g.nombreApellidos   as nombreApellidos,
                      g.telefono          as telefono,
                      g.correo            as correo,
                      ip.estadoInvitacion as estadoInvitacion,
                      ip.cantAcompanantes as cantAcompanantes,
                      ip.checkinAt        as checkinAt
                    from InvitadoPrograma ip
                      join Invitado g on g.id = ip.idInvitado
                      join ProgramaEvento h on h.id = ip.hitoId
                    where ip.hitoId = :hitoId
                      and h.usuarioCreacion = :ownerId
                      and ( :q is null
                            or lower(g.nombreApellidos) like lower(concat('%', :q, '%'))
                            or g.telefono like concat('%', :q, '%')
                            or (g.correo is not null and lower(g.correo) like lower(concat('%', :q, '%')))
                      )
                    """,
            countQuery = """
                    select count(ip.id)
                    from InvitadoPrograma ip
                      join ProgramaEvento h on h.id = ip.hitoId
                      join Invitado g on g.id = ip.idInvitado
                    where ip.hitoId = :hitoId
                      and h.usuarioCreacion = :ownerId
                      and ( :q is null
                            or lower(g.nombreApellidos) like lower(concat('%', :q, '%'))
                            or g.telefono like concat('%', :q, '%')
                            or (g.correo is not null and lower(g.correo) like lower(concat('%', :q, '%')))
                      )
                    """
    )
    Page<GuestInHitoRow> listByHito(@Param("hitoId") Long hitoId,
                                    @Param("ownerId") Long ownerId,
                                    @Param("q") String q,
                                    Pageable pageable);

    @Query("""
              select new com.kyotourbandata.events_api.dto.HitoGuestSummary(
                count(ip.id),
                coalesce(sum(case when ip.estadoInvitacion = 0 then 1 else 0 end), 0),
                coalesce(sum(case when ip.estadoInvitacion = 1 then 1 else 0 end), 0),
                coalesce(sum(case when ip.estadoInvitacion = 2 then 1 else 0 end), 0),
                coalesce(sum(case when ip.estadoInvitacion = 1 then ip.cantAcompanantes else 0 end), 0)
              )
              from InvitadoPrograma ip
                join ProgramaEvento h on h.id = ip.hitoId
              where ip.hitoId = :hitoId
                and h.usuarioCreacion = :ownerId
            """)
    HitoGuestSummary aggregateByHito(@Param("hitoId") Long hitoId,
                                     @Param("ownerId") Long ownerId);

}
