package com.auramed.auramed.service;

import com.auramed.auramed.model.Consulta;
import com.auramed.auramed.model.Prioridade;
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

    public static Predicate<Consulta> doPaciente(Long pacienteId) {
        return c -> c.getPaciente().getId().equals(pacienteId);
    }

    public static Predicate<Consulta> doProfissional(Long profissionalId) {
        return c -> c.getProfissional().getId().equals(profissionalId);
    }

    public static Predicate<Consulta> comStatus(StatusConsulta status) {
        StatusConsulta alvo = status.normalizado();
        return c -> c.getStatus() == alvo;
    }

    /** Emergência = prioridade EMERGENCIA ou URGENTE. */
    public static Predicate<Consulta> emergencia() {
        return c -> c.getPrioridade() != Prioridade.NORMAL;
    }

    public static Predicate<Quarto> disponivelParaInternacao() {
        return q -> q.getSituacao() == SituacaoQuarto.DISPONIVEL;
    }

    public static Comparator<Consulta> porPrioridadeEHorario() {
        return Comparator.comparing(Consulta::getPrioridade).thenComparing(Consulta::getDataHora);
    }

    public static Comparator<Consulta> maisRecentePrimeiro() {
        return Comparator.comparing(Consulta::getDataHora).reversed();
    }

    public static Comparator<Quarto> porAndarENumero() {
        return Comparator.comparing(Quarto::getAndar).thenComparing(Quarto::getNumero);
    }
}
