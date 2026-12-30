package com.arianewelke.raizesdonordeste.exception;

import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.resource.NoResourceFoundException;
import tools.jackson.databind.exc.MismatchedInputException;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {
    @ExceptionHandler(ApiException.class)
    public ResponseEntity<ErroResponse> handleException(ApiException ex, HttpServletRequest request ) {
        ErroResponse body = ErroResponse.of(ex.getCodigo(), ex.getMessage(), ex.getDetalhes(), request.getRequestURI());
        return ResponseEntity.status(ex.getStatus()).body(body);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErroResponse> handleValidacao(MethodArgumentNotValidException ex, HttpServletRequest request) {
        List<DetalheErro> detalhes = ex.getBindingResult().getFieldErrors().stream()
                .map(f -> new DetalheErro(f.getField(), f.getDefaultMessage()))
                .toList();
        ErroResponse body = ErroResponse.of("VALIDACAO_INVALIDA",
                "Há campos inválidos na requisição.", detalhes, request.getRequestURI());
        return ResponseEntity.status(422).body(body);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErroResponse> handleJsonInvalido(HttpMessageNotReadableException ex, HttpServletRequest request) {
        List<DetalheErro> detalhes = List.of();
        if (ex.getCause() instanceof MismatchedInputException mie && !mie.getPath().isEmpty()) {
            String campo = mie.getPath().stream()
                    .map(ref -> ref.getPropertyName() != null ? ref.getPropertyName() : "[" + ref.getIndex() + "]")
                    .collect(Collectors.joining("."))
                    .replace(".[", "[");
            String problema = "Valor ausente ou em formato inválido.";
            Class<?> tipo = mie.getTargetType();
            if (tipo != null && tipo.isEnum()) {
                problema = "Valor inválido. Valores aceitos: " + Arrays.stream(tipo.getEnumConstants())
                        .map(Object::toString).collect(Collectors.joining(", ")) + ".";
            }
            detalhes = List.of(new DetalheErro(campo, problema));
        }
        String mensagem = detalhes.isEmpty()
                ? "Corpo da requisição ausente ou com JSON malformado."
                : "Há campos ausentes ou com valor inválido na requisição.";
        ErroResponse body = ErroResponse.of("REQUISICAO_INVALIDA", mensagem, detalhes, request.getRequestURI());
        return ResponseEntity.status(422).body(body);
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ErroResponse> handleAcessoNegado(AccessDeniedException ex, HttpServletRequest request) {
        ErroResponse body = ErroResponse.of("ACESSO_NEGADO",
                "Você não tem permissão para executar esta ação.", List.of(), request.getRequestURI());
        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(body);
    }

    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<ErroResponse> handleRotaInexistente(NoResourceFoundException ex, HttpServletRequest request) {
        ErroResponse body = ErroResponse.of("RECURSO_NAO_ENCONTRADO",
                "A rota solicitada não existe.", List.of(), request.getRequestURI());
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(body);
    }

    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<ErroResponse> handleMetodoNaoSuportado(HttpRequestMethodNotSupportedException ex,
                                                                 HttpServletRequest request) {
        ErroResponse body = ErroResponse.of("METODO_NAO_PERMITIDO",
                "O método " + ex.getMethod() + " não é suportado nesta rota.", List.of(), request.getRequestURI());
        return ResponseEntity.status(HttpStatus.METHOD_NOT_ALLOWED).body(body);
    }

    @ExceptionHandler(HttpMediaTypeNotSupportedException.class)
    public ResponseEntity<ErroResponse> handleFormatoNaoSuportado(HttpMediaTypeNotSupportedException ex,
                                                                  HttpServletRequest request) {
        ErroResponse body = ErroResponse.of("FORMATO_NAO_SUPORTADO",
                "Envie o corpo da requisição em JSON (Content-Type: application/json).", List.of(),
                request.getRequestURI());
        return ResponseEntity.status(HttpStatus.UNSUPPORTED_MEDIA_TYPE).body(body);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErroResponse> handleErroInesperado(Exception ex, HttpServletRequest request) {
        log.error("Erro inesperado em {}", request.getRequestURI(), ex);
        ErroResponse body = ErroResponse.of("ERRO_INTERNO",
                "Ocorreu um erro inesperado.", List.of(), request.getRequestURI());
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(body);
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ErroResponse> handleTipoInvalido(MethodArgumentTypeMismatchException ex,
                                                           HttpServletRequest request) {
        DetalheErro detalhe = new DetalheErro(ex.getName(), "Valor inválido: " + ex.getValue());
        ErroResponse body = ErroResponse.of("VALIDACAO_INVALIDA", "Parâmetro com valor inválido.",
                List.of(detalhe), request.getRequestURI());
        return ResponseEntity.status(422).body(body);
    }
}
