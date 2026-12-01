package com.arianewelke.raizesdonordeste.exception;

import org.springframework.http.HttpStatus;

import java.util.List;

public class ApiException extends RuntimeException {

    private final HttpStatus status;
    private final String codigo;
    private final List<DetalheErro> detalhes;

    public ApiException(HttpStatus status, String codigo, String message) {
        this(status, codigo, message, List.of());
    }

    public ApiException(HttpStatus status, String codigo, String message, List<DetalheErro> detalhes) {
        super(message);
        this.status = status;
        this.codigo = codigo;
        this.detalhes = detalhes;
    }

    public HttpStatus getStatus() {
        return status;
    }

    public String getCodigo() {
        return codigo;
    }

    public List<DetalheErro> getDetalhes() {
        return detalhes;
    }
}