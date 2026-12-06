package com.auramed.auramed.model;

import com.auramed.auramed.exception.ProfissionalIncompativelException;
import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "consultas", indexes = {
    @Index(name = "ix_consultas_paciente", columnList = "paciente_id"),
    @Index(name = "ix_consultas_profissional_horario", columnList = "profissional_id,data_hora")
})
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@DiscriminatorColumn(name = "modalidade", discriminatorType = DiscriminatorType.STRING, length = 30)
public abstract class Atendimento {
    public static final int DURACAO_PADRAO_MINUTOS = 30;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "paciente_id", nullable = false)
    private Paciente paciente;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "profissional_id", nullable = false)
    private ProfissionalSaude profissional;

    @Column(name = "data_hora", nullable = false)
    private LocalDateTime dataHora;

    @Column(name = "data_hora_fim", nullable = false)
    private LocalDateTime dataHoraFim;

    @Column(nullable = false, length = 500)
    private String motivo;

    @Column(name = "observacoes_medicas", length = 2000)
    private String observacoesMedicas;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private StatusConsulta status = StatusConsulta.AGENDADA;

    protected Atendimento() {}

    protected Atendimento(Paciente paciente, ProfissionalSaude profissional,
                          LocalDateTime dataHora, LocalDateTime dataHoraFim, String motivo) {
        this.paciente = paciente;
        this.profissional = profissional;
        this.dataHora = dataHora;
        this.dataHoraFim = dataHoraFim != null ? dataHoraFim
            : (dataHora != null ? dataHora.plusMinutes(DURACAO_PADRAO_MINUTOS) : null);
        this.motivo = motivo;
    }

    public abstract void validar();

    public abstract String getModalidade();

    protected void validarBase() {
        if (paciente == null) {
            throw new IllegalArgumentException("Paciente é obrigatório");
        }
        if (profissional == null) {
            throw new IllegalArgumentException("Profissional responsável é obrigatório");
        }
        if (dataHora == null || dataHoraFim == null || !dataHoraFim.isAfter(dataHora)) {
            throw new IllegalArgumentException("Período inválido: a data/hora de fim deve ser posterior ao início");
        }
        if (motivo == null || motivo.isBlank()) {
            throw new IllegalArgumentException("Motivo do atendimento é obrigatório");
        }
        if (!profissional.podeRealizar(this)) {
            throw new ProfissionalIncompativelException(
                "Profissional " + profissional.getNome() + " não é compatível com " + getModalidade());
        }
    }

    public boolean conflitaComPeriodo(LocalDateTime inicio, LocalDateTime fim) {
        if (inicio == null || fim == null || dataHora == null || dataHoraFim == null) {
            return false;
        }
        return this.dataHora.isBefore(fim) && inicio.isBefore(this.dataHoraFim);
    }

    public Long getId() { return id; }
    public Paciente getPaciente() { return paciente; }
    public ProfissionalSaude getProfissional() { return profissional; }
    public LocalDateTime getDataHora() { return dataHora; }
    public LocalDateTime getDataHoraFim() { return dataHoraFim; }
    public String getMotivo() { return motivo; }
    public void setMotivo(String motivo) { this.motivo = motivo; }
    public String getObservacoesMedicas() { return observacoesMedicas; }

    public void registrarObservacoes(String observacoesMedicas) {
        if (getStatus() != StatusConsulta.EM_ATENDIMENTO && getStatus() != StatusConsulta.CONCLUIDA) {
            throw new IllegalStateException("Observações só podem ser registradas durante ou após o atendimento");
        }
        this.observacoesMedicas = observacoesMedicas;
    }

    @Deprecated(forRemoval = false)
    public void setObservacoesMedicas(String observacoesMedicas) { registrarObservacoes(observacoesMedicas); }

    public StatusConsulta getStatus() { return status.normalizado(); }

    public void alterarStatus(StatusConsulta proximoStatus) {
        StatusConsulta atual = getStatus();
        StatusConsulta destino = proximoStatus == null ? null : proximoStatus.normalizado();
        if (!atual.permiteTransicaoPara(destino)) {
            throw new IllegalStateException("Transição de " + atual + " para " + destino + " não permitida");
        }
        this.status = destino;
    }

    protected void sincronizarStatus(StatusConsulta novoStatus) {
        if (novoStatus != null) {
            this.status = novoStatus.normalizado();
        }
    }

    @Deprecated(forRemoval = false)
    public void setStatus(StatusConsulta proximoStatus) { alterarStatus(proximoStatus); }
}
