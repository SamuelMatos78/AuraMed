package com.auramed.auramed.controller.api;

import com.auramed.auramed.model.*;
import com.auramed.auramed.service.AtendimentoService;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/atendimentos")
public class AtendimentoApiController {
    private final AtendimentoService atendimentos;

    public AtendimentoApiController(AtendimentoService atendimentos) {
        this.atendimentos = atendimentos;
    }

    public record AtendimentoRequest(
        String modalidade,
        Long pacienteId,
        Long profissionalId,
        LocalDateTime dataHora,
        LocalDateTime dataHoraFim,
        String motivo,
        String especialidadeSolicitada,
        PrioridadeEmergencia prioridade,
        Long salaCirurgicaId,
        String tipoCirurgia,
        String descricaoProcedimento,
        String observacoesPreOperatorias
    ) {}

    public record IniciarProcedimentoRequest(LocalDateTime dataHoraEfetivaInicio) {}
    public record ConcluirProcedimentoRequest(LocalDateTime dataHoraEfetivaFim, String observacoesPosOperatorias) {}

    public record AtendimentoResponse(
        Long id,
        String modalidade,
        Long pacienteId,
        String pacienteNome,
        Long profissionalId,
        String profissionalNome,
        LocalDateTime dataHora,
        LocalDateTime dataHoraFim,
        String motivo,
        StatusConsulta status,
        String especialidadeSolicitada,
        PrioridadeEmergencia prioridade,
        Long salaCirurgicaId,
        String salaCirurgicaCodigo,
        String tipoCirurgia,
        StatusProcedimento statusProcedimento
    ) {
        static AtendimentoResponse from(Atendimento a) {
            String esp = a instanceof ConsultaEspecializada ce ? ce.getEspecialidadeSolicitada() : null;
            PrioridadeEmergencia prio = a instanceof AtendimentoEmergencia ae ? ae.getPrioridade() : null;
            Long salaId = null;
            String salaCodigo = null;
            String tipoCir = null;
            StatusProcedimento statusProc = null;
            if (a instanceof ProcedimentoCirurgico pc) {
                if (pc.getSalaCirurgica() != null) {
                    salaId = pc.getSalaCirurgica().getId();
                    salaCodigo = pc.getSalaCirurgica().getCodigo();
                }
                tipoCir = pc.getTipoCirurgia();
                statusProc = pc.getStatusProcedimento();
            }
            return new AtendimentoResponse(
                a.getId(), a.getModalidade(),
                a.getPaciente().getId(), a.getPaciente().getNome(),
                a.getProfissional().getId(), a.getProfissional().getNome(),
                a.getDataHora(), a.getDataHoraFim(), a.getMotivo(), a.getStatus(),
                esp, prio, salaId, salaCodigo, tipoCir, statusProc
            );
        }
    }

    @GetMapping(produces = MediaType.APPLICATION_JSON_VALUE)
    public List<AtendimentoResponse> listar() {
        return atendimentos.listar().stream().map(AtendimentoResponse::from).toList();
    }

    @GetMapping(value = "/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    public AtendimentoResponse buscar(@PathVariable Long id) {
        return AtendimentoResponse.from(atendimentos.buscar(id));
    }

    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<AtendimentoResponse> agendar(@RequestBody AtendimentoRequest dados) {
        if (dados == null) throw new IllegalArgumentException("Dados do atendimento são obrigatórios");
        String modalidade = dados.modalidade() == null ? "CONSULTA_ROTINA" : dados.modalidade().trim().toUpperCase();
        Atendimento salvo = switch (modalidade) {
            case "CONSULTA_ROTINA", "" -> atendimentos.agendarRotina(
                dados.pacienteId(), dados.profissionalId(), dados.dataHora(), dados.dataHoraFim(), dados.motivo());
            case "CONSULTA_ESPECIALIZADA" -> atendimentos.agendarEspecializada(
                dados.pacienteId(), dados.profissionalId(), dados.dataHora(), dados.dataHoraFim(),
                dados.motivo(), dados.especialidadeSolicitada());
            case "ATENDIMENTO_EMERGENCIA" -> atendimentos.agendarEmergencia(
                dados.pacienteId(), dados.profissionalId(), dados.dataHora(), dados.dataHoraFim(),
                dados.motivo(), dados.prioridade());
            case "PROCEDIMENTO_CIRURGICO" -> atendimentos.agendarProcedimentoCirurgico(
                dados.pacienteId(), dados.profissionalId(), dados.salaCirurgicaId(),
                dados.dataHora(), dados.dataHoraFim(),
                dados.tipoCirurgia(), dados.descricaoProcedimento(), dados.observacoesPreOperatorias());
            default -> throw new IllegalArgumentException("Modalidade inválida: " + dados.modalidade());
        };
        URI location = ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}")
            .buildAndExpand(salvo.getId()).toUri();
        return ResponseEntity.created(location).body(AtendimentoResponse.from(salvo));
    }

    @PatchMapping(value = "/{id}/iniciar", produces = MediaType.APPLICATION_JSON_VALUE)
    public AtendimentoResponse iniciar(@PathVariable Long id,
                                       @RequestBody(required = false) IniciarProcedimentoRequest dados) {
        LocalDateTime inicio = dados != null ? dados.dataHoraEfetivaInicio() : null;
        return AtendimentoResponse.from(atendimentos.iniciarProcedimento(id, inicio));
    }

    @PatchMapping(value = "/{id}/concluir", produces = MediaType.APPLICATION_JSON_VALUE)
    public AtendimentoResponse concluir(@PathVariable Long id,
                                        @RequestBody(required = false) ConcluirProcedimentoRequest dados) {
        LocalDateTime fim = dados != null ? dados.dataHoraEfetivaFim() : null;
        String obs = dados != null ? dados.observacoesPosOperatorias() : null;
        return AtendimentoResponse.from(atendimentos.concluirProcedimento(id, fim, obs));
    }

    @PatchMapping(value = "/{id}/cancelar", produces = MediaType.APPLICATION_JSON_VALUE)
    public AtendimentoResponse cancelar(@PathVariable Long id) {
        return AtendimentoResponse.from(atendimentos.cancelarProcedimento(id));
    }
}
