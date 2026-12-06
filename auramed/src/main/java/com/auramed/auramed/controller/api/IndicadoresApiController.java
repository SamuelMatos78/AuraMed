package com.auramed.auramed.controller.api;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.auramed.auramed.controller.api.ApiDtos.ConsultasRealizadasResponse;
import com.auramed.auramed.model.SituacaoQuarto;
import com.auramed.auramed.model.TotalPorProfissional;
import com.auramed.auramed.service.IndicadoresService;

@RestController
@RequestMapping("/indicadores")
public class IndicadoresApiController {
    private final IndicadoresService indicadores;

    public IndicadoresApiController(IndicadoresService indicadores) {
        this.indicadores = indicadores;
    }

    @GetMapping(value = "/consultas-realizadas", produces = MediaType.APPLICATION_JSON_VALUE)
    public ConsultasRealizadasResponse consultasRealizadas(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate inicio,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fim) {
        return new ConsultasRealizadasResponse(inicio, fim, indicadores.consultasRealizadas(inicio, fim));
    }

    @GetMapping(value = "/atendimentos-por-modalidade", produces = MediaType.APPLICATION_JSON_VALUE)
    public Map<String, Long> atendimentosPorModalidade() {
        return indicadores.atendimentosPorModalidade();
    }

    @GetMapping(value = "/quartos", produces = MediaType.APPLICATION_JSON_VALUE)
    public Map<SituacaoQuarto, Long> quartos() {
        return indicadores.quartosPorSituacao();
    }

    @GetMapping(value = "/atendimentos-por-profissional", produces = MediaType.APPLICATION_JSON_VALUE)
    public List<TotalPorProfissional> atendimentosPorProfissional() {
        return indicadores.atendimentosPorProfissional();
    }
}
