package com.medpro.medpro.service;

import com.medpro.medpro.model.entity.Medico;
import com.medpro.medpro.model.entity.Paciente;
import java.time.DayOfWeek;
import java.time.LocalDateTime;
import java.time.LocalTime;
import org.springframework.stereotype.Component;

@Component
public class ValidadorHorarioFuncionamento implements ValidadorAgendamento {
    @Override
    public void validar(Paciente paciente, Medico medico, LocalDateTime data) {
        if (data.getDayOfWeek() == DayOfWeek.SUNDAY || data.toLocalTime().isBefore(LocalTime.of(7, 0))
                || !data.toLocalTime().isBefore(LocalTime.of(19, 0))) {
            throw new RegraDeNegocioException("Clínica funciona de segunda a sábado, entre 07:00 e 19:00.");
        }
    }
}
