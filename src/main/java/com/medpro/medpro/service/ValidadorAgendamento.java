package com.medpro.medpro.service;

import com.medpro.medpro.model.entity.Medico;
import com.medpro.medpro.model.entity.Paciente;
import java.time.LocalDateTime;

public interface ValidadorAgendamento {
    void validar(Paciente paciente, Medico medico, LocalDateTime data);
}
