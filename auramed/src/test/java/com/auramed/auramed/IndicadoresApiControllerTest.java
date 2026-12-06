package com.auramed.auramed;

import com.auramed.auramed.controller.api.ApiExceptionHandler;
import com.auramed.auramed.controller.api.IndicadoresApiController;
import com.auramed.auramed.model.SituacaoQuarto;
import com.auramed.auramed.model.TotalPorProfissional;
import com.auramed.auramed.service.IndicadoresService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.time.LocalDate;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class IndicadoresApiControllerTest {
    private IndicadoresService service;
    private MockMvc mvc;

    @BeforeEach
    void preparar() {
        service = mock(IndicadoresService.class);
        mvc = MockMvcBuilders.standaloneSetup(new IndicadoresApiController(service))
            .setControllerAdvice(new ApiExceptionHandler())
            .build();
    }

    @Test
    void retornaConsultasRealizadasNoPeriodo() throws Exception {
        when(service.consultasRealizadas(LocalDate.of(2026, 12, 1), LocalDate.of(2026, 12, 31))).thenReturn(7L);

        mvc.perform(get("/indicadores/consultas-realizadas").param("inicio", "2026-12-01").param("fim", "2026-12-31"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.inicio").value("2026-12-01"))
            .andExpect(jsonPath("$.fim").value("2026-12-31"))
            .andExpect(jsonPath("$.total").value(7));
    }

    @Test
    void periodoInvalidoRetorna400() throws Exception {
        when(service.consultasRealizadas(any(), any()))
            .thenThrow(new IllegalArgumentException("Data final anterior à data inicial"));

        mvc.perform(get("/indicadores/consultas-realizadas").param("inicio", "2026-12-31").param("fim", "2026-12-01"))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.erro").value("Data final anterior à data inicial"));
    }

    @Test
    void semPeriodoRetorna400() throws Exception {
        mvc.perform(get("/indicadores/consultas-realizadas"))
            .andExpect(status().isBadRequest());
        verifyNoInteractions(service);
    }

    @Test
    void retornaAtendimentosPorModalidade() throws Exception {
        when(service.atendimentosPorModalidade()).thenReturn(new TreeMap<>(Map.of("CONSULTA_ROTINA", 2L, "PROCEDIMENTO_CIRURGICO", 1L)));

        mvc.perform(get("/indicadores/atendimentos-por-modalidade"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.CONSULTA_ROTINA").value(2))
            .andExpect(jsonPath("$.PROCEDIMENTO_CIRURGICO").value(1));
    }

    @Test
    void retornaQuartosPorSituacao() throws Exception {
        Map<SituacaoQuarto, Long> quartos = new EnumMap<>(Map.of(SituacaoQuarto.DISPONIVEL, 5L, SituacaoQuarto.OCUPADO, 2L));
        when(service.quartosPorSituacao()).thenReturn(quartos);

        mvc.perform(get("/indicadores/quartos"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.DISPONIVEL").value(5))
            .andExpect(jsonPath("$.OCUPADO").value(2));
    }

    @Test
    void retornaAtendimentosPorProfissional() throws Exception {
        when(service.atendimentosPorProfissional()).thenReturn(List.of(
            new TotalPorProfissional(1L, "Dr. João", 3), new TotalPorProfissional(2L, "Dra. Carla", 1)));

        mvc.perform(get("/indicadores/atendimentos-por-profissional"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$[0].profissionalNome").value("Dr. João"))
            .andExpect(jsonPath("$[0].total").value(3))
            .andExpect(jsonPath("$[1].profissionalId").value(2));
    }
}
