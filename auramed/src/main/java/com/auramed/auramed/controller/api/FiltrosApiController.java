package com.auramed.auramed.controller.api;

import java.util.List;

import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.auramed.auramed.controller.api.ApiDtos.HistoricoResponse;
import com.auramed.auramed.controller.api.ApiDtos.QuartoResponse;
import com.auramed.auramed.controller.api.AtendimentoApiController.AtendimentoResponse;
import com.auramed.auramed.model.Atendimento;
import com.auramed.auramed.model.Quarto;
import com.auramed.auramed.model.StatusConsulta;
import com.auramed.auramed.service.FiltroService;
import com.auramed.auramed.service.HistoricoMedicoService;
import com.auramed.auramed.service.QuartoService;

@RestController
public class FiltrosApiController {
    private final FiltroService filtros;
    private final HistoricoMedicoService historico;
    private final QuartoService quartos;

    public FiltrosApiController(FiltroService filtros, HistoricoMedicoService historico, QuartoService quartos) {
        this.filtros = filtros; this.historico = historico; this.quartos = quartos;
    }

    @GetMapping(value = "/filtros/pacientes/{id}/atendimentos", produces = MediaType.APPLICATION_JSON_VALUE)
    public List<AtendimentoResponse> atendimentosDoPaciente(@PathVariable Long id) {
        return respostas(filtros.atendimentosDoPaciente(id));
    }

    @GetMapping(value = "/filtros/profissionais/{id}/consultas", produces = MediaType.APPLICATION_JSON_VALUE)
    public List<AtendimentoResponse> consultasDoProfissional(@PathVariable Long id) {
        return respostas(filtros.consultasDoProfissional(id));
    }

    @GetMapping(value = "/filtros/atendimentos", produces = MediaType.APPLICATION_JSON_VALUE)
    public List<AtendimentoResponse> atendimentosPorStatus(@RequestParam StatusConsulta status) {
        return respostas(filtros.atendimentosPorStatus(status));
    }

    @GetMapping(value = "/filtros/quartos/disponiveis", produces = MediaType.APPLICATION_JSON_VALUE)
    public List<QuartoResponse> quartosDisponiveis() {
        return filtros.quartosDisponiveis().stream().map(this::resposta).toList();
    }

    @GetMapping(value = "/filtros/atendimentos/emergencia", produces = MediaType.APPLICATION_JSON_VALUE)
    public List<AtendimentoResponse> atendimentosDeEmergencia() {
        return respostas(filtros.atendimentosDeEmergencia());
    }

    @GetMapping(value = "/pacientes/{id}/historico", produces = MediaType.APPLICATION_JSON_VALUE)
    public HistoricoResponse historico(@PathVariable Long id) {
        return HistoricoResponse.from(historico.consultar(id));
    }

    private List<AtendimentoResponse> respostas(List<Atendimento> lista) {
        return lista.stream().map(AtendimentoResponse::from).toList();
    }

    private QuartoResponse resposta(Quarto quarto) {
        return QuartoResponse.from(quarto, quartos.vagasDisponiveis(quarto.getId()));
    }
}
