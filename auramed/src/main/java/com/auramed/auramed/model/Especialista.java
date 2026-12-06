package com.auramed.auramed.model;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

@Entity
@DiscriminatorValue("ESPECIALISTA")
public class Especialista extends ProfissionalSaude {
    protected Especialista() {}

    public Especialista(String nome, String registroProfissional, String especialidade, String telefone, String email) {
        super(nome, registroProfissional, especialidade, telefone, email);
    }

    @Override
    public boolean podeRealizar(Atendimento atendimento) {
        if (atendimento instanceof ConsultaEspecializada especializada) {
            return possuiEspecialidade(especializada.getEspecialidadeSolicitada());
        }
        return atendimento instanceof Consulta || atendimento instanceof AtendimentoEmergencia;
    }

    @Override
    public String getTipoProfissional() {
        return "ESPECIALISTA";
    }
}
