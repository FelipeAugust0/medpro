package com.medpro.medpro.service;

import com.medpro.medpro.model.entity.Medico;
import com.medpro.medpro.model.entity.Consulta;
import com.medpro.medpro.model.entity.Paciente;
import com.medpro.medpro.repository.ConsultaRepository;
import java.time.LocalDateTime;
import org.springframework.stereotype.Component;

@Component
public class ValidadorMedicoDisponivel implements ValidadorAgendamento {
    private final ConsultaRepository consultas;

    public ValidadorMedicoDisponivel(ConsultaRepository consultas) { this.consultas = consultas; }

    public boolean estaDisponivel(Medico medico, LocalDateTime data) {
        return !consultas.medicoTemConflito(medico.getId(), data.minus(Consulta.DURACAO), data.plus(Consulta.DURACAO));
    }

    @Override
    public void validar(Paciente paciente, Medico medico, LocalDateTime data) {
        if (medico != null && !estaDisponivel(medico, data))
            throw new RegraDeNegocioException("Médico já possui consulta nesse horário.");
    }
}
