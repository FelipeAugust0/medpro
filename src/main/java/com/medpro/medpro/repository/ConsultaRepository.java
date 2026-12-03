package com.medpro.medpro.repository;

import com.medpro.medpro.model.entity.Consulta;
import java.time.LocalDateTime;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface ConsultaRepository extends JpaRepository<Consulta, Long> {
    @Query("select count(c) > 0 from Consulta c where c.paciente.id = :pacienteId " +
        "and c.data >= :inicio and c.data < :fim and c.motivoCancelamento is null")
    boolean pacienteTemConsultaNoDia(Long pacienteId, LocalDateTime inicio, LocalDateTime fim);

    @Query("select count(c) > 0 from Consulta c where c.medico.id = :medicoId " +
        "and c.data > :inicioExclusivo and c.data < :fimExclusivo and c.motivoCancelamento is null")
    boolean medicoTemConflito(Long medicoId, LocalDateTime inicioExclusivo, LocalDateTime fimExclusivo);

    @Override
    @EntityGraph(attributePaths = {"medico", "paciente"})
    Page<Consulta> findAll(Pageable pageable);
}
