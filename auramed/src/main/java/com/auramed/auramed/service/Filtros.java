package com.auramed.auramed.service;

import com.auramed.auramed.model.Atendimento;
import com.auramed.auramed.model.AtendimentoEmergencia;
import com.auramed.auramed.model.Quarto;
import com.auramed.auramed.model.SituacaoQuarto;
import com.auramed.auramed.model.StatusConsulta;
import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import java.util.function.Predicate;

/** Consulta genérica (filtro + ordenação) e catálogo de {@link Predicate}/{@link Comparator} reutilizáveis. */
public final class Filtros {
    private Filtros() {}

    /** Filtra e ordena qualquer coleção. Predicate nulo = sem filtro; Comparator nulo = ordem original. */
    public static <T> List<T> aplicar(Collection<T> origem, Predicate<? super T> filtro, Comparator<? super T> ordem) {
        Predicate<? super T> f = filtro == null ? t -> true : filtro;
        var stream = origem.stream().filter(f);
        return (ordem == null ? stream : stream.sorted(ordem)).toList();
    }

    public static Predicate<Atendimento> doPaciente(Long pacienteId) {
        return a -> a.getPaciente().getId().equals(pacienteId);
    }

    public static Predicate<Atendimento> doProfissional(Long profissionalId) {
        return a -> a.getProfissional().getId().equals(profissionalId);
    }

    public static Predicate<Atendimento> comStatus(StatusConsulta status) {
        StatusConsulta alvo = status.normalizado();
        return a -> a.getStatus() == alvo;
    }

    public static Predicate<Atendimento> emergencia() {
        return a -> a instanceof AtendimentoEmergencia;
    }

    public static Predicate<Quarto> disponivelParaInternacao() {
        return q -> q.getSituacao() == SituacaoQuarto.DISPONIVEL;
    }

    /** Mais crítico primeiro; empate resolvido pelo horário mais cedo. */
    public static Comparator<Atendimento> porPrioridadeEHorario() {
        Comparator<Atendimento> porNivel = Comparator.comparingInt(a ->
            a instanceof AtendimentoEmergencia e && e.getPrioridade() != null ? e.getPrioridade().getNivel() : 0);
        return porNivel.reversed().thenComparing(Atendimento::getDataHora);
    }

    public static Comparator<Atendimento> maisRecentePrimeiro() {
        return Comparator.comparing(Atendimento::getDataHora).reversed();
    }

    public static Comparator<Quarto> porAndarENumero() {
        return Comparator.comparing(Quarto::getAndar).thenComparing(Quarto::getNumero);
    }
}
