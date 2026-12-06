package com.auramed.auramed.model;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import java.time.LocalDateTime;

@Entity
@DiscriminatorValue("CONSULTA_ROTINA")
public class Consulta extends Atendimento {
    protected Consulta() {}

    public Consulta(Paciente paciente, ProfissionalSaude profissional, LocalDateTime dataHora, String motivo) {
        super(paciente, profissional, dataHora, null, motivo);
    }

    public Consulta(Paciente paciente, ProfissionalSaude profissional,
                    LocalDateTime dataHora, LocalDateTime dataHoraFim, String motivo) {
        super(paciente, profissional, dataHora, dataHoraFim, motivo);
    }

    @Override
    public void validar() {
        validarBase();
    }

    @Override
    public String getModalidade() {
        return "CONSULTA_ROTINA";
    }
}
