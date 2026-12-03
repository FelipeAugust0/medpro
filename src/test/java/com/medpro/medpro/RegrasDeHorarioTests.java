package com.medpro.medpro;

import com.medpro.medpro.model.entity.Consulta;
import com.medpro.medpro.service.RegraDeNegocioException;
import com.medpro.medpro.service.ValidadorAntecedenciaAgendamento;
import com.medpro.medpro.service.ValidadorAntecedenciaCancelamento;
import com.medpro.medpro.service.ValidadorHorarioFuncionamento;
import com.medpro.medpro.service.ValidadorDuracaoConsulta;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class RegrasDeHorarioTests {
    private final Clock clock = Clock.fixed(Instant.parse("2027-01-04T12:00:00Z"),
        ZoneId.of("America/Sao_Paulo"));

    @Test
    void respeitarHorarioEDuracao() {
        var regra = new ValidadorHorarioFuncionamento();
        var duracao = new ValidadorDuracaoConsulta();
        assertThatCode(() -> regra.validar(null, null, LocalDateTime.parse("2027-01-04T07:00:00")))
            .doesNotThrowAnyException();
        assertThatCode(() -> regra.validar(null, null, LocalDateTime.parse("2027-01-04T18:00:00")))
            .doesNotThrowAnyException();
        assertThatCode(() -> duracao.validar(null, null, LocalDateTime.parse("2027-01-04T18:00:00")))
            .doesNotThrowAnyException();
        assertThatThrownBy(() -> duracao.validar(null, null, LocalDateTime.parse("2027-01-04T18:01:00")))
            .isInstanceOf(RegraDeNegocioException.class);
        assertThatThrownBy(() -> regra.validar(null, null, LocalDateTime.parse("2027-01-03T10:00:00")))
            .isInstanceOf(RegraDeNegocioException.class);
    }

    @Test
    void respeitarAntecedenciasMinimas() {
        var agendamento = new ValidadorAntecedenciaAgendamento(clock);
        var cancelamento = new ValidadorAntecedenciaCancelamento(clock);
        var agora = LocalDateTime.now(clock);
        assertThatCode(() -> agendamento.validar(null, null, agora.plusMinutes(30)))
            .doesNotThrowAnyException();
        assertThatThrownBy(() -> agendamento.validar(null, null, agora.plusMinutes(29)))
            .isInstanceOf(RegraDeNegocioException.class);
        assertThatCode(() -> cancelamento.validar(new Consulta(null, null, agora.plusHours(24))))
            .doesNotThrowAnyException();
        assertThatThrownBy(() -> cancelamento.validar(new Consulta(null, null, agora.plusHours(23))))
            .isInstanceOf(RegraDeNegocioException.class);
    }
}
