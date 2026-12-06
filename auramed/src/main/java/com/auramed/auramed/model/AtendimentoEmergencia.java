package com.auramed.auramed.model;

import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import java.time.LocalDateTime;

@Entity
@DiscriminatorValue("ATENDIMENTO_EMERGENCIA")
public class AtendimentoEmergencia extends Atendimento {
    @Enumerated(EnumType.STRING)
    @Column(length = 20)
    private PrioridadeEmergencia prioridade;

    protected AtendimentoEmergencia() {}

    public AtendimentoEmergencia(Paciente paciente, ProfissionalSaude profissional,
                                 LocalDateTime dataHora, LocalDateTime dataHoraFim,
                                 String motivo, PrioridadeEmergencia prioridade) {
        super(paciente, profissional, dataHora, dataHoraFim, motivo);
        this.prioridade = prioridade;
    }

    @Override
    public void validar() {
        if (prioridade == null) {
            throw new IllegalArgumentException("Classificação de prioridade é obrigatória para atendimento de emergência");
        }
        validarBase();
    }

    @Override
    public String getModalidade() {
        return "ATENDIMENTO_EMERGENCIA";
    }

    public PrioridadeEmergencia getPrioridade() { return prioridade; }
    public void setPrioridade(PrioridadeEmergencia prioridade) { this.prioridade = prioridade; }
}
