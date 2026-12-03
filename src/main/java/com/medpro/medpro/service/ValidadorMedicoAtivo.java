package com.medpro.medpro.service;

import com.medpro.medpro.model.entity.Medico;
import com.medpro.medpro.model.entity.Paciente;
import java.time.LocalDateTime;
import org.springframework.stereotype.Component;

@Component
public class ValidadorMedicoAtivo implements ValidadorAgendamento {
    @Override
    public void validar(Paciente paciente, Medico medico, LocalDateTime data) {
        if (medico != null && !medico.isAtivo())
            throw new RegraDeNegocioException("Médico inativo não pode receber consulta.");
    }
}
