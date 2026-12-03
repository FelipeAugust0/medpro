package com.medpro.medpro.service;

import com.medpro.medpro.model.entity.Consulta;
import org.springframework.stereotype.Component;

@Component
public class ValidadorConsultaNaoCancelada implements ValidadorCancelamento {
    @Override
    public void validar(Consulta consulta) {
        if (consulta.getMotivoCancelamento() != null)
            throw new RegraDeNegocioException("Consulta já foi cancelada.");
    }
}
