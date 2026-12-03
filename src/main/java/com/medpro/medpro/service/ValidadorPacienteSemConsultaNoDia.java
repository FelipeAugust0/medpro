package com.medpro.medpro.service;

import com.medpro.medpro.model.entity.Medico;
import com.medpro.medpro.model.entity.Paciente;
import com.medpro.medpro.repository.ConsultaRepository;
import java.time.LocalDateTime;
import org.springframework.stereotype.Component;

@Component
public class ValidadorPacienteSemConsultaNoDia implements ValidadorAgendamento {
    private final ConsultaRepository consultas;

    public ValidadorPacienteSemConsultaNoDia(ConsultaRepository consultas) { this.consultas = consultas; }

    @Override
    public void validar(Paciente paciente, Medico medico, LocalDateTime data) {
        var inicio = data.toLocalDate().atStartOfDay();
        if (consultas.pacienteTemConsultaNoDia(paciente.getId(), inicio, inicio.plusDays(1)))
            throw new RegraDeNegocioException("Paciente já possui consulta neste dia.");
    }
}
