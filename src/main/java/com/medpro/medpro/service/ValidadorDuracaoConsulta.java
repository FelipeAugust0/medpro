package com.medpro.medpro.service;

import com.medpro.medpro.model.entity.Consulta;
import com.medpro.medpro.model.entity.Medico;
import com.medpro.medpro.model.entity.Paciente;
import java.time.LocalDateTime;
import java.time.LocalTime;
import org.springframework.stereotype.Component;

@Component
public class ValidadorDuracaoConsulta implements ValidadorAgendamento {
    @Override
    public void validar(Paciente paciente, Medico medico, LocalDateTime data) {
        if (data.plus(Consulta.DURACAO).isAfter(data.toLocalDate().atTime(LocalTime.of(19, 0)))) {
            throw new RegraDeNegocioException("A consulta dura 1 hora e deve terminar até 19:00.");
        }
    }
}
