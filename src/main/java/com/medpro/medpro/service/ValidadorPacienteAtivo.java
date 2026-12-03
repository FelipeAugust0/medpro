package com.medpro.medpro.service;

import com.medpro.medpro.model.entity.Medico;
import com.medpro.medpro.model.entity.Paciente;
import java.time.LocalDateTime;
import org.springframework.stereotype.Component;

@Component
public class ValidadorPacienteAtivo implements ValidadorAgendamento {
    @Override
    public void validar(Paciente paciente, Medico medico, LocalDateTime data) {
        if (!paciente.isAtivo()) throw new RegraDeNegocioException("Paciente inativo não pode agendar consulta.");
    }
}
