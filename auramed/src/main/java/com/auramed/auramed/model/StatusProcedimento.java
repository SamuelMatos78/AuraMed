package com.auramed.auramed.model;

public enum StatusProcedimento {
    AGENDADO,
    EM_ANDAMENTO,
    CONCLUIDO,
    CANCELADO;

    public boolean permiteTransicaoPara(StatusProcedimento proximo) {
        if (proximo == null) return false;
        return switch (this) {
            case AGENDADO -> proximo == EM_ANDAMENTO || proximo == CANCELADO;
            case EM_ANDAMENTO -> proximo == CONCLUIDO || proximo == CANCELADO;
            case CONCLUIDO, CANCELADO -> false;
        };
    }
}
