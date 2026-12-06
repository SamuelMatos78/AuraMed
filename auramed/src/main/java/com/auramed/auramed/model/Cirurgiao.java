package com.auramed.auramed.model;

import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.OneToMany;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Entity
@DiscriminatorValue("CIRURGIAO")
public class Cirurgiao extends ProfissionalSaude {
    @Column(name = "area_cirurgica", length = 100)
    private String areaCirurgica;

    @OneToMany(mappedBy = "profissional", fetch = FetchType.LAZY)
    private List<ProcedimentoCirurgico> procedimentos = new ArrayList<>();

    protected Cirurgiao() {}

    public Cirurgiao(String nome, String registroProfissional, String especialidade, String telefone, String email, String areaCirurgica) {
        super(nome, registroProfissional, especialidade, telefone, email);
        this.areaCirurgica = areaCirurgica;
    }

    @Override
    public boolean podeRealizar(Atendimento atendimento) {
        if (atendimento instanceof ProcedimentoCirurgico) {
            return true;
        }
        if (atendimento instanceof ConsultaEspecializada especializada) {
            return possuiEspecialidade(especializada.getEspecialidadeSolicitada());
        }
        return atendimento instanceof Consulta || atendimento instanceof AtendimentoEmergencia;
    }

    @Override
    public String getTipoProfissional() {
        return "CIRURGIAO";
    }

    public String getAreaCirurgica() { return areaCirurgica; }
    public void setAreaCirurgica(String areaCirurgica) { this.areaCirurgica = areaCirurgica; }

    public List<ProcedimentoCirurgico> getProcedimentos() {
        return Collections.unmodifiableList(procedimentos);
    }

    public void registrarProcedimento(ProcedimentoCirurgico procedimento) {
        if (procedimento != null && !procedimentos.contains(procedimento)) {
            procedimentos.add(procedimento);
        }
    }
}
