package com.auramed.auramed;

import com.auramed.auramed.model.*;
import com.auramed.auramed.repository.AtendimentoRepository;
import com.auramed.auramed.repository.QuartoRepository;
import com.auramed.auramed.service.IndicadoresService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class IndicadoresServiceTest {
    private AtendimentoRepository atendimentos;
    private QuartoRepository quartos;
    private IndicadoresService service;

    private Paciente ana;
    private ClinicoGeral clinico;
    private Especialista cardiologista;
    private Cirurgiao cirurgiao;

    @BeforeEach
    void preparar() {
        atendimentos = mock(AtendimentoRepository.class);
        quartos = mock(QuartoRepository.class);
        service = new IndicadoresService(atendimentos, quartos);

        ana = new Paciente("Ana Souza", "12345678901", LocalDate.of(1990, 5, 10), "31999990001", "Rua A", "ana@exemplo.com");
        clinico = comId(new ClinicoGeral("Dr. João", "CRM-100", "3133330001", "joao@exemplo.com"), 1L);
        cardiologista = comId(new Especialista("Dra. Carla", "CRM-200", "Cardiologia", "3133330002", "carla@exemplo.com"), 2L);
        cirurgiao = comId(new Cirurgiao("Dr. Marcos", "CRM-300", "Cirurgia Geral", "3133330003", "marcos@exemplo.com", "Geral"), 3L);
    }

    private static <T> T comId(T entidade, Long id) {
        ReflectionTestUtils.setField(entidade, "id", id);
        return entidade;
    }

    private static <T extends Atendimento> T concluido(T atendimento) {
        atendimento.alterarStatus(StatusConsulta.CONFIRMADA);
        atendimento.alterarStatus(StatusConsulta.EM_ATENDIMENTO);
        atendimento.alterarStatus(StatusConsulta.CONCLUIDA);
        return atendimento;
    }

    private Consulta rotina(LocalDateTime dataHora) {
        return new Consulta(ana, clinico, dataHora, "Check-up");
    }

    @Test
    void contaSoConsultasRealizadasDentroDoPeriodo() {
        LocalDateTime dezembro = LocalDateTime.of(2026, 12, 10, 14, 0);
        when(atendimentos.findAll()).thenReturn(List.of(
            concluido(rotina(dezembro)),
            concluido(new ConsultaEspecializada(ana, cardiologista, dezembro.plusDays(1), null, "Dor no peito", "Cardiologia")),
            concluido(rotina(LocalDateTime.of(2026, 12, 31, 23, 0))),
            rotina(dezembro),
            concluido(rotina(LocalDateTime.of(2026, 11, 30, 10, 0))),
            concluido(new AtendimentoEmergencia(ana, clinico, dezembro, null, "Falta de ar", PrioridadeEmergencia.ALTA))
        ));

        assertEquals(3, service.consultasRealizadas(LocalDate.of(2026, 12, 1), LocalDate.of(2026, 12, 31)));
    }

    @Test
    void rejeitaPeriodoInvalido() {
        assertThrows(IllegalArgumentException.class,
            () -> service.consultasRealizadas(LocalDate.of(2026, 12, 31), LocalDate.of(2026, 12, 1)));
        assertThrows(IllegalArgumentException.class, () -> service.consultasRealizadas(null, LocalDate.of(2026, 12, 1)));
        verifyNoInteractions(atendimentos);
    }

    @Test
    void agrupaAtendimentosPorModalidade() {
        LocalDateTime base = LocalDateTime.of(2026, 12, 10, 14, 0);
        SalaCirurgica sala = new SalaCirurgica("SC-01", 2);
        when(atendimentos.findAll()).thenReturn(List.of(
            rotina(base),
            rotina(base.plusHours(1)),
            new AtendimentoEmergencia(ana, clinico, base, null, "Falta de ar", PrioridadeEmergencia.CRITICA),
            new ProcedimentoCirurgico(ana, cirurgiao, sala, base, base.plusHours(2), "Apendicectomia", "Retirada do apêndice")
        ));

        assertEquals(Map.of("CONSULTA_ROTINA", 2L, "ATENDIMENTO_EMERGENCIA", 1L, "PROCEDIMENTO_CIRURGICO", 1L),
            service.atendimentosPorModalidade());
    }

    @Test
    void contaQuartosDisponiveisEOcupados() {
        Quarto livre = new Quarto("101", 1, 2);
        Quarto outroLivre = new Quarto("102", 1, 2);
        Quarto cheio = new Quarto("201", 2, 1);
        cheio.setSituacao(SituacaoQuarto.OCUPADO);
        when(quartos.findAll()).thenReturn(List.of(livre, outroLivre, cheio));

        assertEquals(Map.of(SituacaoQuarto.DISPONIVEL, 2L, SituacaoQuarto.OCUPADO, 1L), service.quartosPorSituacao());
    }

    @Test
    void mostraZeroParaSituacaoSemQuartos() {
        when(quartos.findAll()).thenReturn(List.of(new Quarto("101", 1, 2)));

        assertEquals(0L, service.quartosPorSituacao().get(SituacaoQuarto.OCUPADO));
    }

    @Test
    void agrupaAtendimentosPorProfissionalDoMaiorParaOMenor() {
        LocalDateTime base = LocalDateTime.of(2026, 12, 10, 14, 0);
        when(atendimentos.findAll()).thenReturn(List.of(
            rotina(base),
            new ConsultaEspecializada(ana, cardiologista, base, null, "Dor no peito", "Cardiologia"),
            rotina(base.plusHours(1)),
            new AtendimentoEmergencia(ana, clinico, base.plusHours(2), null, "Febre", PrioridadeEmergencia.BAIXA)
        ));

        assertEquals(List.of(
            new TotalPorProfissional(1L, "Dr. João", 3),
            new TotalPorProfissional(2L, "Dra. Carla", 1)
        ), service.atendimentosPorProfissional());
    }

    @Test
    void semAtendimentosRetornaVazio() {
        when(atendimentos.findAll()).thenReturn(List.of());

        assertTrue(service.atendimentosPorModalidade().isEmpty());
        assertTrue(service.atendimentosPorProfissional().isEmpty());
        assertEquals(0, service.consultasRealizadas(LocalDate.of(2026, 12, 1), LocalDate.of(2026, 12, 31)));
    }
}
