package com.auramed.auramed;

import com.auramed.auramed.exception.AtendimentoIndisponivelException;
import com.auramed.auramed.exception.ProfissionalIncompativelException;
import com.auramed.auramed.exception.QuartoSemVagasException;
import com.auramed.auramed.model.*;
import com.auramed.auramed.repository.*;
import com.auramed.auramed.service.*;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class RegrasDeAtendimentoTest {

    private Paciente pacienteExemplo() {
        return new Paciente("Ana", "12345678901", LocalDate.of(1990, 1, 1), "31999999999", "Rua A", "ana@exemplo.com");
    }

    @Test
    void impedeDuasConsultasAgendadasNoMesmoHorario() {
        ConsultaRepository consultas = mock(ConsultaRepository.class);
        PacienteRepository pacientes = mock(PacienteRepository.class);
        ProfissionalSaudeRepository profissionais = mock(ProfissionalSaudeRepository.class);
        LocalDateTime horario = LocalDateTime.of(2026, 10, 1, 14, 0);
        when(pacientes.findById(1L)).thenReturn(Optional.of(pacienteExemplo()));
        when(profissionais.buscarComBloqueio(2L)).thenReturn(Optional.of(new ClinicoGeral("Dr. B", "CRM123", "31999999999", "b@exemplo.com")));
        when(consultas.existsByProfissionalIdAndDataHoraAndStatus(2L, horario, StatusConsulta.AGENDADA)).thenReturn(true);

        ConsultaService service = new ConsultaService(consultas, pacientes, profissionais);
        assertThrows(AtendimentoIndisponivelException.class, () -> service.agendar(1L, 2L, horario, "Avaliação"));
        verify(consultas, never()).save(any());
    }

    @Test
    void impedeInternacaoQuandoQuartoEstaCheio() {
        InternacaoRepository internacoes = mock(InternacaoRepository.class);
        PacienteRepository pacientes = mock(PacienteRepository.class);
        ProfissionalSaudeRepository profissionais = mock(ProfissionalSaudeRepository.class);
        QuartoRepository quartos = mock(QuartoRepository.class);
        when(pacientes.buscarComBloqueio(1L)).thenReturn(Optional.of(pacienteExemplo()));
        when(profissionais.findById(2L)).thenReturn(Optional.of(new Especialista("Dr. B", "CRM123", "Clínica", "31999999999", "b@exemplo.com")));
        when(quartos.buscarComBloqueio(3L)).thenReturn(Optional.of(new Quarto("101", 1, 1)));
        when(internacoes.countByQuartoIdAndDataAltaIsNull(3L)).thenReturn(1L);

        InternacaoService service = new InternacaoService(internacoes, pacientes, profissionais, quartos);
        LocalDateTime entrada = LocalDateTime.of(2026, 10, 1, 14, 0);
        assertThrows(QuartoSemVagasException.class, () -> service.internar(1L, 2L, 3L, entrada, entrada.plusDays(2), null));
        verify(internacoes, never()).save(any());
    }

    @Test
    void validaHierarquiaDeAtendimentoECompatibilidadeDeProfissional() {
        Paciente paciente = pacienteExemplo();
        Especialista cardiologista = new Especialista("Dr. Card", "CRM1", "Cardiologia", "31999999999", "c@exemplo.com");
        Cirurgiao cirurgiao = new Cirurgiao("Dra. Cir", "CRM2", "Cirurgia Geral", "31988888888", "cir@exemplo.com", "Geral");
        SalaCirurgica sala = new SalaCirurgica("SC-01", 2);
        LocalDateTime inicio = LocalDateTime.of(2026, 10, 5, 14, 0);

        ConsultaEspecializada incompativel = new ConsultaEspecializada(paciente, cardiologista, inicio, inicio.plusMinutes(30), "Dor de cabeça", "Neurologia");
        assertThrows(ProfissionalIncompativelException.class, incompativel::validar);

        ProcedimentoCirurgico cirurgiaSemCirurgiao = new ProcedimentoCirurgico(paciente, cardiologista, sala, inicio, inicio.plusHours(1), "Apendicectomia", "Cirurgia");
        assertThrows(ProfissionalIncompativelException.class, cirurgiaSemCirurgiao::validar);

        ProcedimentoCirurgico cirurgiaValida = new ProcedimentoCirurgico(paciente, cirurgiao, sala, inicio, inicio.plusHours(1), "Apendicectomia", "Cirurgia");
        assertDoesNotThrow(cirurgiaValida::validar);
        assertThrows(IllegalStateException.class, () -> cirurgiaValida.concluir(inicio.plusHours(1), "Sem iniciar"));
        assertTrue(cirurgiaValida.conflitaComPeriodo(inicio.plusMinutes(30), inicio.plusMinutes(90)));

        cirurgiaValida.cancelarProcedimento();
        assertEquals(StatusProcedimento.CANCELADO, cirurgiaValida.getStatusProcedimento());
        assertEquals(StatusConsulta.CANCELADA, cirurgiaValida.getStatus());

        SalaCirurgica salaInativa = new SalaCirurgica("SC-02", 2);
        salaInativa.setAtiva(false);
        ProcedimentoCirurgico emSalaInativa = new ProcedimentoCirurgico(paciente, cirurgiao, salaInativa, inicio, inicio.plusHours(1), "Cardíaca", "Cirurgia");
        assertThrows(AtendimentoIndisponivelException.class, emSalaInativa::validar);

        Consulta semProfissional = new Consulta(paciente, null, inicio, "Avaliação");
        assertThrows(IllegalArgumentException.class, semProfissional::validar);
    }
}
