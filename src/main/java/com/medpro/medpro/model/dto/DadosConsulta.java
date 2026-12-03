package com.medpro.medpro.model.dto;

import com.medpro.medpro.enums.MotivoCancelamento;
import com.medpro.medpro.model.entity.Consulta;
import java.time.LocalDateTime;

public record DadosConsulta(Long id, Long idPaciente, Long idMedico, LocalDateTime data,
        MotivoCancelamento motivoCancelamento) {
    public DadosConsulta(Consulta consulta) {
        this(consulta.getId(), consulta.getPaciente().getId(), consulta.getMedico().getId(),
            consulta.getData(), consulta.getMotivoCancelamento());
    }
}
