package com.auramed.auramed.model;

import com.auramed.auramed.exception.AtendimentoIndisponivelException;
import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import java.time.LocalDateTime;

@Entity
@DiscriminatorValue("PROCEDIMENTO_CIRURGICO")
public class ProcedimentoCirurgico extends Atendimento {
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "sala_cirurgica_id")
    private SalaCirurgica salaCirurgica;

    @Column(name = "tipo_cirurgia", length = 100)
    private String tipoCirurgia;

    @Column(name = "descricao_procedimento", length = 1000)
    private String descricaoProcedimento;

    @Column(name = "observacoes_pre_operatorias", length = 1000)
    private String observacoesPreOperatorias;

    @Column(name = "observacoes_pos_operatorias", length = 1000)
    private String observacoesPosOperatorias;

    @Column(name = "data_hora_efetiva_inicio")
    private LocalDateTime dataHoraEfetivaInicio;

    @Column(name = "data_hora_efetiva_fim")
    private LocalDateTime dataHoraEfetivaFim;

    @Enumerated(EnumType.STRING)
    @Column(name = "status_procedimento", length = 20)
    private StatusProcedimento statusProcedimento = StatusProcedimento.AGENDADO;

    protected ProcedimentoCirurgico() {}

    public ProcedimentoCirurgico(Paciente paciente, ProfissionalSaude profissional,
                                 SalaCirurgica salaCirurgica,
                                 LocalDateTime dataHoraPrevistaInicio, LocalDateTime dataHoraPrevistaFim,
                                 String tipoCirurgia, String descricaoProcedimento) {
        super(paciente, profissional, dataHoraPrevistaInicio, dataHoraPrevistaFim,
            descricaoProcedimento != null && !descricaoProcedimento.isBlank() ? descricaoProcedimento : tipoCirurgia);
        this.salaCirurgica = salaCirurgica;
        this.tipoCirurgia = tipoCirurgia;
        this.descricaoProcedimento = descricaoProcedimento;
    }

    @Override
    public void validar() {
        if (salaCirurgica == null) {
            throw new IllegalArgumentException("Sala cirúrgica é obrigatória para procedimento cirúrgico");
        }
        if (!salaCirurgica.isAtiva()) {
            throw new AtendimentoIndisponivelException("Sala cirúrgica está inativa");
        }
        if (tipoCirurgia == null || tipoCirurgia.isBlank()) {
            throw new IllegalArgumentException("Tipo de cirurgia é obrigatório");
        }
        validarBase();
    }

    @Override
    public String getModalidade() {
        return "PROCEDIMENTO_CIRURGICO";
    }

    public void iniciar(LocalDateTime inicioEfetivo) {
        alterarStatusProcedimento(StatusProcedimento.EM_ANDAMENTO);
        sincronizarStatus(StatusConsulta.EM_ATENDIMENTO);
        this.dataHoraEfetivaInicio = inicioEfetivo != null ? inicioEfetivo : LocalDateTime.now();
    }

    public void concluir(LocalDateTime fimEfetivo, String observacoesPosOperatorias) {
        alterarStatusProcedimento(StatusProcedimento.CONCLUIDO);
        sincronizarStatus(StatusConsulta.CONCLUIDA);
        this.dataHoraEfetivaFim = fimEfetivo != null ? fimEfetivo : LocalDateTime.now();
        if (observacoesPosOperatorias != null) {
            this.observacoesPosOperatorias = observacoesPosOperatorias;
        }
    }

    public void cancelarProcedimento() {
        alterarStatusProcedimento(StatusProcedimento.CANCELADO);
        sincronizarStatus(StatusConsulta.CANCELADA);
    }

    public void alterarStatusProcedimento(StatusProcedimento proximo) {
        StatusProcedimento atual = getStatusProcedimento();
        if (!atual.permiteTransicaoPara(proximo)) {
            throw new IllegalStateException("Transição de procedimento de " + atual + " para " + proximo + " não permitida");
        }
        this.statusProcedimento = proximo;
    }

    public SalaCirurgica getSalaCirurgica() { return salaCirurgica; }
    public String getTipoCirurgia() { return tipoCirurgia; }
    public String getDescricaoProcedimento() { return descricaoProcedimento; }
    public String getObservacoesPreOperatorias() { return observacoesPreOperatorias; }
    public void setObservacoesPreOperatorias(String observacoesPreOperatorias) { this.observacoesPreOperatorias = observacoesPreOperatorias; }
    public String getObservacoesPosOperatorias() { return observacoesPosOperatorias; }
    public void setObservacoesPosOperatorias(String observacoesPosOperatorias) { this.observacoesPosOperatorias = observacoesPosOperatorias; }
    public LocalDateTime getDataHoraEfetivaInicio() { return dataHoraEfetivaInicio; }
    public LocalDateTime getDataHoraEfetivaFim() { return dataHoraEfetivaFim; }
    public StatusProcedimento getStatusProcedimento() {
        return statusProcedimento != null ? statusProcedimento : StatusProcedimento.AGENDADO;
    }
}
