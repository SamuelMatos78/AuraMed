package com.auramed.auramed;

import com.auramed.auramed.controller.api.ApiExceptionHandler;
import com.auramed.auramed.controller.api.FiltrosApiController;
import com.auramed.auramed.model.*;
import com.auramed.auramed.repository.*;
import com.auramed.auramed.service.FiltroService;
import com.auramed.auramed.service.Filtros;
import com.auramed.auramed.service.HistoricoMedicoService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.NoSuchElementException;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class FiltrosTest {
    private static final LocalDateTime BASE = LocalDateTime.of(2026, 10, 1, 8, 0);

    private ConsultaRepository consultas;
    private QuartoRepository quartos;
    private PacienteRepository pacientes;
    private ProfissionalSaudeRepository profissionais;
    private FiltroService service;
    private Paciente ana, bia;
    private ProfissionalSaude drA, drB;

    @BeforeEach
    void preparar() {
        consultas = mock(ConsultaRepository.class);
        quartos = mock(QuartoRepository.class);
        pacientes = mock(PacienteRepository.class);
        profissionais = mock(ProfissionalSaudeRepository.class);
        service = new FiltroService(consultas, quartos, pacientes, profissionais);
        ana = paciente(1L, "Ana");
        bia = paciente(2L, "Bia");
        drA = profissional(10L, "Dr. A");
        drB = profissional(11L, "Dr. B");
    }

    @Test
    void atendimentosDoPacienteFiltraEOrdenaDoMaisRecente() {
        Consulta antiga = consulta(ana, drA, 0, Prioridade.NORMAL);
        Consulta recente = consulta(ana, drB, 5, Prioridade.NORMAL);
        Consulta deOutra = consulta(bia, drA, 3, Prioridade.NORMAL);
        when(pacientes.existsById(1L)).thenReturn(true);
        when(consultas.findAll()).thenReturn(List.of(antiga, deOutra, recente));

        assertEquals(List.of(recente, antiga), service.atendimentosDoPaciente(1L));
    }

    @Test
    void atendimentosDePacienteInexistenteLancaNaoEncontrado() {
        when(pacientes.existsById(9L)).thenReturn(false);
        assertThrows(NoSuchElementException.class, () -> service.atendimentosDoPaciente(9L));
    }

    @Test
    void consultasPorProfissionalResponsavel() {
        Consulta c1 = consulta(ana, drA, 1, Prioridade.NORMAL);
        Consulta c2 = consulta(bia, drB, 2, Prioridade.NORMAL);
        when(profissionais.existsById(10L)).thenReturn(true);
        when(consultas.findAll()).thenReturn(List.of(c1, c2));

        assertEquals(List.of(c1), service.consultasDoProfissional(10L));
    }

    @Test
    void consultasDeProfissionalInexistenteLancaNaoEncontrado() {
        assertThrows(NoSuchElementException.class, () -> service.consultasDoProfissional(99L));
    }

    @Test
    void atendimentosPorStatusConsideraStatusLegadoRealizadaComoConcluida() {
        Consulta agendada = consulta(ana, drA, 1, Prioridade.NORMAL);
        Consulta cancelada = consulta(ana, drA, 2, Prioridade.NORMAL);
        cancelada.alterarStatus(StatusConsulta.CANCELADA);
        when(consultas.findAll()).thenReturn(List.of(agendada, cancelada));

        assertEquals(List.of(cancelada), service.atendimentosPorStatus(StatusConsulta.CANCELADA));
        assertEquals(List.of(agendada), service.atendimentosPorStatus(StatusConsulta.AGENDADA));
        assertTrue(service.atendimentosPorStatus(StatusConsulta.REALIZADA).isEmpty());
        assertThrows(IllegalArgumentException.class, () -> service.atendimentosPorStatus(null));
    }

    @Test
    void quartosDisponiveisExcluiOcupadosEOrdenaPorAndarENumero() {
        Quarto q201 = new Quarto("201", 2, 2);
        Quarto q102 = new Quarto("102", 1, 2);
        Quarto q101 = new Quarto("101", 1, 2);
        Quarto cheio = new Quarto("103", 1, 1);
        cheio.setSituacao(SituacaoQuarto.OCUPADO);
        when(quartos.findAll()).thenReturn(List.of(q201, cheio, q102, q101));

        assertEquals(List.of(q101, q102, q201), service.quartosDisponiveis());
    }

    @Test
    void emergenciasOrdenadasPorPrioridadeDepoisHorarioIgnorandoNormais() {
        Consulta normal = consulta(ana, drA, 0, Prioridade.NORMAL);
        Consulta urgenteCedo = consulta(ana, drA, 1, Prioridade.URGENTE);
        Consulta emergenciaTarde = consulta(bia, drB, 9, Prioridade.EMERGENCIA);
        Consulta emergenciaCedo = consulta(bia, drB, 4, Prioridade.EMERGENCIA);
        when(consultas.findAll()).thenReturn(List.of(normal, urgenteCedo, emergenciaTarde, emergenciaCedo));

        assertEquals(List.of(emergenciaCedo, emergenciaTarde, urgenteCedo), service.atendimentosDeEmergencia());
    }

    @Test
    void aplicarFuncionaParaQualquerTipoEAceitaFiltroOuOrdemNulos() {
        List<String> palavras = List.of("pera", "uva", "abacaxi", "kiwi");

        assertEquals(List.of("uva", "kiwi", "pera"),
            Filtros.aplicar(palavras, s -> s.length() <= 4, Comparator.comparing(String::length).thenComparing(Comparator.naturalOrder())));
        assertEquals(palavras, Filtros.aplicar(palavras, null, null));
        assertEquals(List.of("abacaxi", "kiwi", "pera", "uva"), Filtros.aplicar(palavras, null, Comparator.naturalOrder()));
    }

    @Test
    void consultaSemPrioridadeDefinidaEhNormal() {
        Consulta c = new Consulta(ana, drA, BASE, "Rotina");
        assertEquals(Prioridade.NORMAL, c.getPrioridade());
        c.definirPrioridade(null);
        assertEquals(Prioridade.NORMAL, c.getPrioridade());
    }

    @Test
    void historicoEndpointUsaHistoricoMedicoService() throws Exception {
        HistoricoMedicoService historico = mock(HistoricoMedicoService.class);
        Consulta concluida = consulta(ana, drA, 1, Prioridade.NORMAL);
        Internacao internacao = new Internacao(ana, drA, new Quarto("101", 1, 2), BASE, BASE.plusDays(2), "Obs");
        when(historico.consultar(1L)).thenReturn(new HistoricoMedico(ana, List.of(concluida), List.of(internacao)));
        when(historico.consultar(404L)).thenThrow(new NoSuchElementException("Paciente não encontrado"));
        MockMvc mvc = MockMvcBuilders.standaloneSetup(new FiltrosApiController(service, historico))
            .setControllerAdvice(new ApiExceptionHandler()).build();

        mvc.perform(get("/pacientes/1/historico"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.paciente.nome", is("Ana")))
            .andExpect(jsonPath("$.consultas", hasSize(1)))
            .andExpect(jsonPath("$.consultas[0].profissionalNome", is("Dr. A")))
            .andExpect(jsonPath("$.internacoes", hasSize(1)))
            .andExpect(jsonPath("$.internacoes[0].quartoNumero", is("101")));
        mvc.perform(get("/pacientes/404/historico"))
            .andExpect(status().isNotFound())
            .andExpect(jsonPath("$.erro", is("Paciente não encontrado")));
    }

    @Test
    void endpointDeEmergenciaRetornaListaOrdenada() throws Exception {
        when(consultas.findAll()).thenReturn(List.of(
            consulta(ana, drA, 5, Prioridade.URGENTE), consulta(bia, drB, 6, Prioridade.EMERGENCIA)));
        MockMvc mvc = MockMvcBuilders.standaloneSetup(new FiltrosApiController(service, mock(HistoricoMedicoService.class)))
            .setControllerAdvice(new ApiExceptionHandler()).build();

        mvc.perform(get("/filtros/atendimentos/emergencia"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$[0].prioridade", is("EMERGENCIA")))
            .andExpect(jsonPath("$[1].prioridade", is("URGENTE")));
    }

    private Consulta consulta(Paciente p, ProfissionalSaude pr, int horas, Prioridade prioridade) {
        Consulta c = new Consulta(p, pr, BASE.plusHours(horas), "Motivo");
        c.definirPrioridade(prioridade);
        return c;
    }

    private Paciente paciente(Long id, String nome) {
        Paciente p = new Paciente(nome, "12345678901", LocalDate.of(1990, 1, 1), "31999999999", "Rua A", nome + "@exemplo.com");
        ReflectionTestUtils.setField(p, "id", id);
        return p;
    }

    private ProfissionalSaude profissional(Long id, String nome) {
        ProfissionalSaude p = new ProfissionalSaude(nome, "CRM" + id, "Clínica", "31999999999", "b@exemplo.com");
        ReflectionTestUtils.setField(p, "id", id);
        return p;
    }
}
