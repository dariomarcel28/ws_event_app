package com.kyotourbandata.events_api.data.repository;

import com.kyotourbandata.events_api.data.entity.Invitado;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface InvitadoRepository extends JpaRepository<Invitado, Long> {

    Optional<Invitado> findByUsuarioCreacionAndTelefono(Long usuarioId, String telefono);

    @Query("""
    select i from Invitado i
    where i.usuarioCreacion = :uid and i.estadoInvitado = 1
      and ( :filterParam is null
            or lower(i.nombreApellidos) like lower(concat('%', :filterParam, '%'))
            or lower(i.telefono) like lower(concat('%', :filterParam, '%'))
            or lower(i.correo) like lower(concat('%', :filterParam, '%')) )
    """)
    Page<Invitado> searchAgenda(@Param("uid") Long usuarioId, @Param("filterParam") String filterParam, Pageable pageable);
}
