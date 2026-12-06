package com.auramed.auramed.service;

import com.auramed.auramed.exception.AtendimentoIndisponivelException;
import com.auramed.auramed.model.*;
import com.auramed.auramed.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Set;

@Service
public class AtendimentoService {
    static final Set<StatusConsulta> STATUS_OCUPADOS = Set.of(
        StatusConsulta.AGENDADA,
        StatusConsulta.CONFIRMADA,
        StatusConsulta.EM_ATENDIMENTO,
        StatusConsulta.CONCLUIDA,
        StatusConsulta.REALIZADA
    );

    private final AtendimentoRepository repository;
    private final PacienteRepository pacientes;
    private final ProfissionalSaudeRepository profissionais;
    private final SalaCirurgicaRepository salas;

    public AtendimentoService(AtendimentoRepository repository,
                              PacienteRepository pacientes,
                              ProfissionalSaudeRepository profissionais,
                              SalaCirurgicaRepository salas) {
        this.repository = repository;
        this.pacientes = pacientes;
        this.profissionais = profissionais;
        this.salas = salas;
    }

    @Transactional
    public Consulta agendarRotina(Long pacienteId, Long profissionalId,
                                  LocalDateTime inicio, LocalDateTime fim, String motivo) {
        Paciente paciente = buscarPaciente(pacienteId);
        ProfissionalSaude profissional = buscarProfissional(profissionalId);
        String motivoLimpo = Validacao.obrigatorio(motivo, "Motivo");
        return (Consulta) registrar(new Consulta(paciente, profissional, inicio, fim, motivoLimpo));
    }

    @Transactional
    public ConsultaEspecializada agendarEspecializada(Long pacienteId, Long profissionalId,
                                                      LocalDateTime inicio, LocalDateTime fim,
                                                      String motivo, String especialidadeSolicitada) {
        Paciente paciente = buscarPaciente(pacienteId);
        ProfissionalSaude profissional = buscarProfissional(profissionalId);
        String motivoLimpo = Validacao.obrigatorio(motivo, "Motivo");
        return (ConsultaEspecializada) registrar(
            new ConsultaEspecializada(paciente, profissional, inicio, fim, motivoLimpo, especialidadeSolicitada));
    }

    @Transactional
    public AtendimentoEmergencia agendarEmergencia(Long pacienteId, Long profissionalId,
                                                   LocalDateTime inicio, LocalDateTime fim,
                                                   String motivo, PrioridadeEmergencia prioridade) {
        Paciente paciente = buscarPaciente(pacienteId);
        ProfissionalSaude profissional = buscarProfissional(profissionalId);
        String motivoLimpo = Validacao.obrigatorio(motivo, "Motivo");
        return (AtendimentoEmergencia) registrar(
            new AtendimentoEmergencia(paciente, profissional, inicio, fim, motivoLimpo, prioridade));
    }

    @Transactional
    public ProcedimentoCirurgico agendarProcedimentoCirurgico(Long pacienteId, Long profissionalId,
                                                              Long salaCirurgicaId,
                                                              LocalDateTime inicio, LocalDateTime fim,
                                                              String tipoCirurgia, String descricaoProcedimento,
                                                              String observacoesPreOperatorias) {
        Paciente paciente = buscarPaciente(pacienteId);
        ProfissionalSaude profissional = buscarProfissional(profissionalId);
        SalaCirurgica sala = salas.findById(Validacao.id(salaCirurgicaId, "Sala cirúrgica"))
            .orElseThrow(() -> new NoSuchElementException("Sala cirúrgica não encontrada"));
        ProcedimentoCirurgico procedimento = new ProcedimentoCirurgico(
            paciente, profissional, sala, inicio, fim, tipoCirurgia, descricaoProcedimento);
        if (observacoesPreOperatorias != null && !observacoesPreOperatorias.isBlank()) {
            procedimento.setObservacoesPreOperatorias(observacoesPreOperatorias.trim());
        }
        return (ProcedimentoCirurgico) registrar(procedimento);
    }

    private Atendimento registrar(Atendimento atendimento) {
        atendimento.validar();

        LocalDateTime inicio = atendimento.getDataHora();
        LocalDateTime fim = atendimento.getDataHoraFim();
        Long profissionalId = atendimento.getProfissional().getId();
        Long pacienteId = atendimento.getPaciente().getId();

        if (repository.existeConflitoProfissional(profissionalId, inicio, fim, STATUS_OCUPADOS)) {
            throw new AtendimentoIndisponivelException("Profissional já possui atendimento agendado nesse período");
        }
        if (repository.existeConflitoPaciente(pacienteId, inicio, fim, STATUS_OCUPADOS)) {
            throw new AtendimentoIndisponivelException("Paciente já possui atendimento simultâneo nesse período");
        }
        if (atendimento instanceof ProcedimentoCirurgico cirurgia) {
            Long salaId = cirurgia.getSalaCirurgica().getId();
            if (repository.existeConflitoSalaCirurgica(salaId, inicio, fim, STATUS_OCUPADOS)) {
                throw new AtendimentoIndisponivelException("Sala cirúrgica já reservada para outro procedimento nesse período");
            }
        }
        return repository.save(atendimento);
    }

    @Transactional
    public ProcedimentoCirurgico iniciarProcedimento(Long id, LocalDateTime inicioEfetivo) {
        ProcedimentoCirurgico cirurgia = buscarProcedimento(id);
        cirurgia.iniciar(inicioEfetivo);
        return cirurgia;
    }

    @Transactional
    public ProcedimentoCirurgico concluirProcedimento(Long id, LocalDateTime fimEfetivo, String observacoesPos) {
        ProcedimentoCirurgico cirurgia = buscarProcedimento(id);
        cirurgia.concluir(fimEfetivo, observacoesPos);
        return cirurgia;
    }

    @Transactional
    public ProcedimentoCirurgico cancelarProcedimento(Long id) {
        ProcedimentoCirurgico cirurgia = buscarProcedimento(id);
        cirurgia.cancelarProcedimento();
        return cirurgia;
    }

    @Transactional(readOnly = true)
    public Atendimento buscar(Long id) {
        return repository.findById(Validacao.id(id, "Atendimento"))
            .orElseThrow(() -> new NoSuchElementException("Atendimento não encontrado"));
    }

    @Transactional(readOnly = true)
    public List<Atendimento> listar() {
        return repository.findAll();
    }

    private Paciente buscarPaciente(Long pacienteId) {
        return pacientes.buscarComBloqueio(Validacao.id(pacienteId, "Paciente"))
            .orElseThrow(() -> new NoSuchElementException("Paciente não encontrado"));
    }

    private ProfissionalSaude buscarProfissional(Long profissionalId) {
        return profissionais.buscarComBloqueio(Validacao.id(profissionalId, "Profissional"))
            .orElseThrow(() -> new NoSuchElementException("Profissional não encontrado"));
    }

    private ProcedimentoCirurgico buscarProcedimento(Long id) {
        Atendimento atendimento = buscar(id);
        if (!(atendimento instanceof ProcedimentoCirurgico cirurgia)) {
            throw new IllegalArgumentException("O atendimento informado não é um procedimento cirúrgico");
        }
        return cirurgia;
    }
}
