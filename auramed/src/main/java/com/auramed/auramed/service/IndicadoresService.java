package com.auramed.auramed.service;

import com.auramed.auramed.model.*;
import com.auramed.auramed.repository.AtendimentoRepository;
import com.auramed.auramed.repository.QuartoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.function.Function;
import java.util.function.Predicate;

import static java.util.stream.Collectors.counting;
import static java.util.stream.Collectors.groupingBy;

@Service
public class IndicadoresService {
    static final Function<Atendimento, String> MODALIDADE = Atendimento::getModalidade;
    static final Function<Atendimento, ProfissionalSaude> PROFISSIONAL = Atendimento::getProfissional;
    static final Function<Quarto, SituacaoQuarto> SITUACAO = Quarto::getSituacao;

    static final Predicate<Atendimento> EH_CONSULTA = a -> a instanceof Consulta || a instanceof ConsultaEspecializada;
    static final Predicate<Atendimento> REALIZADA = Filtros.comStatus(StatusConsulta.CONCLUIDA);

    static Predicate<Atendimento> noPeriodo(LocalDate inicio, LocalDate fim) {
        return a -> {
            LocalDate dia = a.getDataHora().toLocalDate();
            return !dia.isBefore(inicio) && !dia.isAfter(fim);
        };
    }

    private final AtendimentoRepository atendimentos;
    private final QuartoRepository quartos;

    public IndicadoresService(AtendimentoRepository atendimentos, QuartoRepository quartos) {
        this.atendimentos = atendimentos;
        this.quartos = quartos;
    }

    @Transactional(readOnly = true)
    public long consultasRealizadas(LocalDate inicio, LocalDate fim) {
        if (inicio == null || fim == null) throw new IllegalArgumentException("Data inicial e data final são obrigatórias");
        if (fim.isBefore(inicio)) throw new IllegalArgumentException("Data final anterior à data inicial");
        return atendimentos.findAll().stream()
            .filter(EH_CONSULTA.and(REALIZADA).and(noPeriodo(inicio, fim)))
            .count();
    }

    @Transactional(readOnly = true)
    public Map<String, Long> atendimentosPorModalidade() {
        return atendimentos.findAll().stream()
            .collect(groupingBy(MODALIDADE, TreeMap::new, counting()));
    }

    @Transactional(readOnly = true)
    public Map<SituacaoQuarto, Long> quartosPorSituacao() {
        Map<SituacaoQuarto, Long> total = quartos.findAll().stream()
            .collect(groupingBy(SITUACAO, () -> new EnumMap<>(SituacaoQuarto.class), counting()));
        for (SituacaoQuarto situacao : SituacaoQuarto.values()) total.putIfAbsent(situacao, 0L);
        return total;
    }

    @Transactional(readOnly = true)
    public List<TotalPorProfissional> atendimentosPorProfissional() {
        return atendimentos.findAll().stream()
            .collect(groupingBy(PROFISSIONAL, counting()))
            .entrySet().stream()
            .map(e -> new TotalPorProfissional(e.getKey().getId(), e.getKey().getNome(), e.getValue()))
            .sorted(Comparator.comparingLong(TotalPorProfissional::total).reversed()
                .thenComparing(TotalPorProfissional::profissionalNome))
            .toList();
    }
}
