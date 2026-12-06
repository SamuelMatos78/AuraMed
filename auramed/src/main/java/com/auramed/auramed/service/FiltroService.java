package com.auramed.auramed.service;

import com.auramed.auramed.model.Atendimento;
import com.auramed.auramed.model.Quarto;
import com.auramed.auramed.model.StatusConsulta;
import com.auramed.auramed.repository.AtendimentoRepository;
import com.auramed.auramed.repository.PacienteRepository;
import com.auramed.auramed.repository.ProfissionalSaudeRepository;
import com.auramed.auramed.repository.QuartoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.NoSuchElementException;

/** Consultas baseadas em Predicate/Comparator; cada método só escolhe o filtro e a ordem. */
@Service
public class FiltroService {
    private final AtendimentoRepository atendimentos;
    private final QuartoRepository quartos;
    private final PacienteRepository pacientes;
    private final ProfissionalSaudeRepository profissionais;

    public FiltroService(AtendimentoRepository atendimentos, QuartoRepository quartos,
                         PacienteRepository pacientes, ProfissionalSaudeRepository profissionais) {
        this.atendimentos = atendimentos; this.quartos = quartos;
        this.pacientes = pacientes; this.profissionais = profissionais;
    }

    @Transactional(readOnly = true)
    public List<Atendimento> atendimentosDoPaciente(Long pacienteId) {
        Long id = Validacao.id(pacienteId, "Paciente");
        if (!pacientes.existsById(id)) throw new NoSuchElementException("Paciente não encontrado");
        return Filtros.aplicar(atendimentos.findAll(), Filtros.doPaciente(id), Filtros.maisRecentePrimeiro());
    }

    @Transactional(readOnly = true)
    public List<Atendimento> consultasDoProfissional(Long profissionalId) {
        Long id = Validacao.id(profissionalId, "Profissional");
        if (!profissionais.existsById(id)) throw new NoSuchElementException("Profissional não encontrado");
        return Filtros.aplicar(atendimentos.findAll(), Filtros.doProfissional(id), Filtros.maisRecentePrimeiro());
    }

    @Transactional(readOnly = true)
    public List<Atendimento> atendimentosPorStatus(StatusConsulta status) {
        if (status == null) throw new IllegalArgumentException("Status é obrigatório");
        return Filtros.aplicar(atendimentos.findAll(), Filtros.comStatus(status), Filtros.maisRecentePrimeiro());
    }

    @Transactional(readOnly = true)
    public List<Quarto> quartosDisponiveis() {
        return Filtros.aplicar(quartos.findAll(), Filtros.disponivelParaInternacao(), Filtros.porAndarENumero());
    }

    @Transactional(readOnly = true)
    public List<Atendimento> atendimentosDeEmergencia() {
        return Filtros.aplicar(atendimentos.findAll(), Filtros.emergencia(), Filtros.porPrioridadeEHorario());
    }
}
