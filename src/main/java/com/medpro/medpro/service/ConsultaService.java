package com.medpro.medpro.service;

import com.medpro.medpro.model.dto.DadosAgendamentoConsulta;
import com.medpro.medpro.model.dto.DadosCancelamentoConsulta;
import com.medpro.medpro.model.dto.DadosConsulta;
import com.medpro.medpro.model.entity.Consulta;
import com.medpro.medpro.model.entity.Medico;
import com.medpro.medpro.repository.ConsultaRepository;
import com.medpro.medpro.repository.MedicoRepository;
import com.medpro.medpro.repository.PacienteRepository;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class ConsultaService {
    private final ConsultaRepository consultas;
    private final MedicoRepository medicos;
    private final PacienteRepository pacientes;
    private final List<ValidadorAgendamento> validadoresAgendamento;
    private final List<ValidadorCancelamento> validadoresCancelamento;
    private final ValidadorMedicoDisponivel disponibilidade;

    public ConsultaService(ConsultaRepository consultas, MedicoRepository medicos, PacienteRepository pacientes,
            List<ValidadorAgendamento> validadoresAgendamento,
            List<ValidadorCancelamento> validadoresCancelamento,
            ValidadorMedicoDisponivel disponibilidade) {
        this.consultas = consultas;
        this.medicos = medicos;
        this.pacientes = pacientes;
        this.validadoresAgendamento = validadoresAgendamento;
        this.validadoresCancelamento = validadoresCancelamento;
        this.disponibilidade = disponibilidade;
    }

    @Transactional
    public DadosConsulta agendar(DadosAgendamentoConsulta dados) {
        var paciente = pacientes.findByIdForUpdate(dados.idPaciente())
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Paciente não encontrado."));
        Medico medico = dados.idMedico() == null ? null : medicos.findByIdForUpdate(dados.idMedico())
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Médico não encontrado."));
        for (var validador : validadoresAgendamento) validador.validar(paciente, medico, dados.data());
        if (medico == null) {
            var candidatos = new ArrayList<>(medicos.findAllByAtivoTrue(Pageable.unpaged()).getContent());
            if (dados.especialidade() != null)
                candidatos.removeIf(candidato -> candidato.getEspecialidade() != dados.especialidade());
            candidatos.sort(Comparator.comparing(Medico::getId));
            var disponiveis = new ArrayList<Medico>();
            for (var candidato : candidatos) {
                var bloqueado = medicos.findByIdForUpdate(candidato.getId()).orElseThrow();
                if (disponibilidade.estaDisponivel(bloqueado, dados.data())) disponiveis.add(bloqueado);
            }
            if (disponiveis.isEmpty()) throw new RegraDeNegocioException("Nenhum médico disponível nesse horário.");
            Collections.shuffle(disponiveis);
            medico = disponiveis.getFirst();
        }
        return new DadosConsulta(consultas.save(new Consulta(medico, paciente, dados.data())));
    }

    @Transactional
    public void cancelar(DadosCancelamentoConsulta dados) {
        var consulta = consultas.findById(dados.idConsulta())
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Consulta não encontrada."));
        for (var validador : validadoresCancelamento) validador.validar(consulta);
        consulta.cancelar(dados.motivo());
    }
}
