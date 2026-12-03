package com.medpro.medpro;

import com.jayway.jsonpath.JsonPath;
import com.medpro.medpro.model.entity.Consulta;
import com.medpro.medpro.repository.ConsultaRepository;
import com.medpro.medpro.repository.MedicoRepository;
import com.medpro.medpro.repository.PacienteRepository;
import java.time.Clock;
import java.time.DayOfWeek;
import java.time.LocalDateTime;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class ConsultaIntegrationTests {
    @Autowired MockMvc mvc;
    @Autowired Clock clock;
    @Autowired ConsultaRepository consultas;
    @Autowired MedicoRepository medicos;
    @Autowired PacienteRepository pacientes;
    String token;

    @BeforeEach
    void preparar() throws Exception {
        consultas.deleteAll();
        medicos.deleteAll();
        pacientes.deleteAll();
        var resposta = mvc.perform(post("/login").contentType(MediaType.APPLICATION_JSON).content("""
            {"login":"andre.roberto@medpro.com","senha":"123456"}
            """)).andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        token = JsonPath.read(resposta, "$.token");
    }

    @Test
    void loginESeguranca() throws Exception {
        mvc.perform(get("/consultas")).andExpect(status().isUnauthorized());
        mvc.perform(get("/medicos")).andExpect(status().isUnauthorized());
        mvc.perform(get("/pacientes")).andExpect(status().isUnauthorized());
        mvc.perform(get("/consultas").header("Authorization", "Bearer token-invalido"))
            .andExpect(status().isUnauthorized()).andExpect(jsonPath("$.mensagem").exists());
        mvc.perform(post("/login").contentType(MediaType.APPLICATION_JSON).content("""
            {"login":"andre.roberto@medpro.com","senha":"errada"}
            """)).andExpect(status().isUnauthorized())
            .andExpect(jsonPath("$.mensagem").value("Login ou senha inválidos"));
        mvc.perform(auth(get("/consultas"))).andExpect(status().isOk());
    }

    @Test
    void agendarListarCancelarEReutilizarHorario() throws Exception {
        var medico1 = cadastrarMedico(1);
        var medico2 = cadastrarMedico(2);
        var paciente1 = cadastrarPaciente(1);
        var paciente2 = cadastrarPaciente(2);
        var data = horarioValido();

        var criacao = mvc.perform(auth(post("/consultas")).contentType(MediaType.APPLICATION_JSON)
            .content(agendamento(paciente1, medico1, data))).andExpect(status().isCreated())
            .andExpect(header().exists("Location"))
            .andExpect(jsonPath("$.idMedico").value(medico1))
            .andReturn();
        long consultaId = ((Number) JsonPath.read(criacao.getResponse().getContentAsString(), "$.id")).longValue();
        assertThat(criacao.getResponse().getHeader("Location")).endsWith("/consultas/" + consultaId);
        mvc.perform(auth(get("/consultas/" + consultaId))).andExpect(status().isOk())
            .andExpect(jsonPath("$.idPaciente").value(paciente1));

        mvc.perform(auth(post("/consultas")).contentType(MediaType.APPLICATION_JSON)
            .content(agendamento(paciente2, medico1, data.plusMinutes(30))))
            .andExpect(status().isBadRequest()).andExpect(jsonPath("$.mensagem").exists());
        mvc.perform(auth(post("/consultas")).contentType(MediaType.APPLICATION_JSON)
            .content(agendamento(paciente1, medico2, data.plusHours(2))))
            .andExpect(status().isBadRequest()).andExpect(jsonPath("$.mensagem").exists());

        mvc.perform(auth(post("/consultas")).contentType(MediaType.APPLICATION_JSON)
            .content("{\"idPaciente\":" + paciente2 + ",\"data\":\"" + data + "\"}"))
            .andExpect(status().isCreated()).andExpect(jsonPath("$.idMedico").value(medico2));

        mvc.perform(auth(delete("/consultas")).contentType(MediaType.APPLICATION_JSON)
            .content("{\"idConsulta\":" + consultaId + ",\"motivo\":\"PACIENTE_DESISTIU\"}"))
            .andExpect(status().isNoContent());
        mvc.perform(auth(get("/consultas").param("size", "1").param("sort", "data,asc")))
            .andExpect(status().isOk()).andExpect(jsonPath("$.totalElements").value(2));
        mvc.perform(auth(get("/consultas/" + consultaId)))
            .andExpect(jsonPath("$.motivoCancelamento").value("PACIENTE_DESISTIU"));
        mvc.perform(auth(post("/consultas")).contentType(MediaType.APPLICATION_JSON)
            .content(agendamento(paciente1, medico1, data))).andExpect(status().isCreated());
    }

    @Test
    void rejeitarCamposInvalidosInativosEAntecedenciaDeCancelamento() throws Exception {
        var medicoId = cadastrarMedico(3);
        var pacienteId = cadastrarPaciente(3);
        var data = horarioValido();
        mvc.perform(auth(post("/consultas")).contentType(MediaType.APPLICATION_JSON).content("{}"))
            .andExpect(status().isBadRequest()).andExpect(jsonPath("$[0].campo").exists());
        mvc.perform(auth(delete("/consultas")).contentType(MediaType.APPLICATION_JSON)
            .content("{\"idConsulta\":1}"))
            .andExpect(status().isBadRequest()).andExpect(jsonPath("$[0].campo").value("motivo"));

        mvc.perform(auth(delete("/pacientes/" + pacienteId))).andExpect(status().isNoContent());
        mvc.perform(auth(post("/consultas")).contentType(MediaType.APPLICATION_JSON)
            .content(agendamento(pacienteId, medicoId, data)))
            .andExpect(status().isBadRequest()).andExpect(jsonPath("$.mensagem").exists());
        var pacienteAtivo = cadastrarPaciente(4);
        mvc.perform(auth(delete("/medicos/" + medicoId))).andExpect(status().isNoContent());
        mvc.perform(auth(post("/consultas")).contentType(MediaType.APPLICATION_JSON)
            .content(agendamento(pacienteAtivo, medicoId, data)))
            .andExpect(status().isBadRequest()).andExpect(jsonPath("$.mensagem").exists());
        mvc.perform(auth(post("/consultas")).contentType(MediaType.APPLICATION_JSON)
            .content(agendamento(pacienteAtivo, 999999, data))).andExpect(status().isNotFound());

        var medicoAtivo = cadastrarMedico(4);
        var consulta = consultas.save(new Consulta(medicos.findById(medicoAtivo).orElseThrow(),
            pacientes.findById(pacienteAtivo).orElseThrow(), LocalDateTime.now(clock).plusHours(23)));
        mvc.perform(auth(delete("/consultas")).contentType(MediaType.APPLICATION_JSON)
            .content("{\"idConsulta\":" + consulta.getId() + ",\"motivo\":\"OUTROS\"}"))
            .andExpect(status().isBadRequest()).andExpect(jsonPath("$.mensagem").exists());
        assertThat(consultas.findById(consulta.getId()).orElseThrow().getMotivoCancelamento()).isNull();
    }

    private MockHttpServletRequestBuilder auth(MockHttpServletRequestBuilder request) {
        return request.header("Authorization", "Bearer " + token);
    }

    private long cadastrarMedico(int numero) throws Exception {
        var json = """
            {"nome":"Medico %d","email":"medico%d@example.com","crm":"12340%d",
             "telefone":"16999999999","especialidade":"ORTOPEDIA","endereco":%s}
            """.formatted(numero, numero, numero, endereco());
        return cadastrar("medicos", json);
    }

    private long cadastrarPaciente(int numero) throws Exception {
        var json = """
            {"nome":"Paciente %d","email":"paciente%d@example.com","cpf":"1234567890%d",
             "telefone":"16999999999","endereco":%s}
            """.formatted(numero, numero, numero, endereco());
        return cadastrar("pacientes", json);
    }

    private long cadastrar(String recurso, String json) throws Exception {
        var resultado = mvc.perform(auth(post("/" + recurso)).contentType(MediaType.APPLICATION_JSON).content(json))
            .andExpect(status().isCreated()).andExpect(header().exists("Location"))
            .andReturn().getResponse().getContentAsString();
        return ((Number) JsonPath.read(resultado, "$.id")).longValue();
    }

    private String endereco() {
        return """
            {"logradouro":"Rua A","bairro":"Centro","cep":"13574000","cidade":"São Carlos","uf":"SP"}
            """;
    }

    private String agendamento(long pacienteId, long medicoId, LocalDateTime data) {
        return "{\"idPaciente\":" + pacienteId + ",\"idMedico\":" + medicoId + ",\"data\":\"" + data + "\"}";
    }

    private LocalDateTime horarioValido() {
        var data = LocalDateTime.now(clock).plusDays(3).withHour(10).withMinute(0).withSecond(0).withNano(0);
        return data.getDayOfWeek() == DayOfWeek.SUNDAY ? data.plusDays(1) : data;
    }
}
