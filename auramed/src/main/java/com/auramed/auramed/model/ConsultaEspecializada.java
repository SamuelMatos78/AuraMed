package com.auramed.auramed.model;

import com.auramed.auramed.exception.ProfissionalIncompativelException;
import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import java.time.LocalDateTime;

@Entity
@DiscriminatorValue("CONSULTA_ESPECIALIZADA")
public class ConsultaEspecializada extends Atendimento {
    @Column(name = "especialidade_solicitada", length = 100)
    private String especialidadeSolicitada;

    protected ConsultaEspecializada() {}

    public ConsultaEspecializada(Paciente paciente, ProfissionalSaude profissional,
                                 LocalDateTime dataHora, LocalDateTime dataHoraFim,
                                 String motivo, String especialidadeSolicitada) {
        super(paciente, profissional, dataHora, dataHoraFim, motivo);
        this.especialidadeSolicitada = especialidadeSolicitada;
    }

    @Override
    public void validar() {
        if (especialidadeSolicitada == null || especialidadeSolicitada.isBlank()) {
            throw new ProfissionalIncompativelException("Especialidade solicitada é obrigatória para consulta especializada");
        }
        validarBase();
    }

    @Override
    public String getModalidade() {
        return "CONSULTA_ESPECIALIZADA";
    }

    public String getEspecialidadeSolicitada() { return especialidadeSolicitada; }
    public void setEspecialidadeSolicitada(String especialidadeSolicitada) { this.especialidadeSolicitada = especialidadeSolicitada; }
}
