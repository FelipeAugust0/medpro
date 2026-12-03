package com.medpro.medpro.service;

import com.medpro.medpro.model.entity.Consulta;
import java.time.Clock;
import java.time.LocalDateTime;
import org.springframework.stereotype.Component;

@Component
public class ValidadorAntecedenciaCancelamento implements ValidadorCancelamento {
    private final Clock clock;

    public ValidadorAntecedenciaCancelamento(Clock clock) { this.clock = clock; }

    @Override
    public void validar(Consulta consulta) {
        if (consulta.getData().isBefore(LocalDateTime.now(clock).plusHours(24)))
            throw new RegraDeNegocioException("Cancelamento exige antecedência mínima de 24 horas.");
    }
}
