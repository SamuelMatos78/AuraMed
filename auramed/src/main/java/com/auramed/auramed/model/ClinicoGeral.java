package com.auramed.auramed.model;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

@Entity
@DiscriminatorValue("CLINICO_GERAL")
public class ClinicoGeral extends ProfissionalSaude {
    protected ClinicoGeral() {}

    public ClinicoGeral(String nome, String registroProfissional, String telefone, String email) {
        super(nome, registroProfissional, "Clínica Geral", telefone, email);
    }

    public ClinicoGeral(String nome, String registroProfissional, String especialidade, String telefone, String email) {
        super(nome, registroProfissional, especialidade != null && !especialidade.isBlank() ? especialidade : "Clínica Geral", telefone, email);
    }

    @Override
    public boolean podeRealizar(Atendimento atendimento) {
        return atendimento instanceof Consulta || atendimento instanceof AtendimentoEmergencia;
    }

    @Override
    public String getTipoProfissional() {
        return "CLINICO_GERAL";
    }
}
