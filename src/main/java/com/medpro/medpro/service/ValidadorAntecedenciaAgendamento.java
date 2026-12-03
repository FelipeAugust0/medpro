package com.medpro.medpro.service;

import com.medpro.medpro.model.entity.Medico;
import com.medpro.medpro.model.entity.Paciente;
import java.time.Clock;
import java.time.LocalDateTime;
import org.springframework.stereotype.Component;

@Component
public class ValidadorAntecedenciaAgendamento implements ValidadorAgendamento {
    private final Clock clock;

    public ValidadorAntecedenciaAgendamento(Clock clock) { this.clock = clock; }

    @Override
    public void validar(Paciente paciente, Medico medico, LocalDateTime data) {
        if (data.isBefore(LocalDateTime.now(clock).plusMinutes(30))) {
            throw new RegraDeNegocioException("Agendamento exige antecedência mínima de 30 minutos.");
        }
    }
}
