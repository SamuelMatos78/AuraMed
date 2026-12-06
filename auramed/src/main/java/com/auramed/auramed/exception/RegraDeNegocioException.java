package com.auramed.auramed.exception;

public abstract class RegraDeNegocioException extends RuntimeException {
    protected RegraDeNegocioException(String mensagem) {
        super(mensagem);
    }
}
