package com.auramed.auramed.controller.api;

import java.util.List;

import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.auramed.auramed.controller.api.ApiDtos.ConsultaResponse;
import com.auramed.auramed.controller.api.ApiDtos.HistoricoResponse;
import com.auramed.auramed.controller.api.ApiDtos.QuartoResponse;
import com.auramed.auramed.model.StatusConsulta;
import com.auramed.auramed.service.FiltroService;
import com.auramed.auramed.service.HistoricoMedicoService;

@RestController
public class FiltrosApiController {
    private final FiltroService filtros;
    private final HistoricoMedicoService historico;

    public FiltrosApiController(FiltroService filtros, HistoricoMedicoService historico) {
        this.filtros = filtros; this.historico = historico;
    }

    @GetMapping(value = "/filtros/pacientes/{id}/atendimentos", produces = MediaType.APPLICATION_JSON_VALUE)
    public List<ConsultaResponse> atendimentosDoPaciente(@PathVariable Long id) {
        return filtros.atendimentosDoPaciente(id).stream().map(ConsultaResponse::from).toList();
    }

    @GetMapping(value = "/filtros/profissionais/{id}/consultas", produces = MediaType.APPLICATION_JSON_VALUE)
    public List<ConsultaResponse> consultasDoProfissional(@PathVariable Long id) {
        return filtros.consultasDoProfissional(id).stream().map(ConsultaResponse::from).toList();
    }

    @GetMapping(value = "/filtros/atendimentos", produces = MediaType.APPLICATION_JSON_VALUE)
    public List<ConsultaResponse> atendimentosPorStatus(@RequestParam StatusConsulta status) {
        return filtros.atendimentosPorStatus(status).stream().map(ConsultaResponse::from).toList();
    }

    @GetMapping(value = "/filtros/quartos/disponiveis", produces = MediaType.APPLICATION_JSON_VALUE)
    public List<QuartoResponse> quartosDisponiveis() {
        return filtros.quartosDisponiveis().stream().map(QuartoResponse::from).toList();
    }

    @GetMapping(value = "/filtros/atendimentos/emergencia", produces = MediaType.APPLICATION_JSON_VALUE)
    public List<ConsultaResponse> atendimentosDeEmergencia() {
        return filtros.atendimentosDeEmergencia().stream().map(ConsultaResponse::from).toList();
    }

    @GetMapping(value = "/pacientes/{id}/historico", produces = MediaType.APPLICATION_JSON_VALUE)
    public HistoricoResponse historico(@PathVariable Long id) {
        return HistoricoResponse.from(historico.consultar(id));
    }
}
