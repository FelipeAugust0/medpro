package com.medpro.medpro.controller;

import com.medpro.medpro.service.RegraDeNegocioException;
import java.util.List;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestControllerAdvice
public class TratadorDeErros {
    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<Void> recursoIndisponivel(ResponseStatusException erro) {
        return ResponseEntity.status(erro.getStatusCode()).build();
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public List<ErroCampo> validar(MethodArgumentNotValidException erro) {
        return erro.getBindingResult().getFieldErrors().stream()
            .map(campo -> new ErroCampo(campo.getField(), campo.getDefaultMessage())).toList();
    }

    @ExceptionHandler(IllegalArgumentException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ErroMensagem argumento(IllegalArgumentException erro) {
        return new ErroMensagem(erro.getMessage());
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ErroMensagem jsonInvalido() {
        return new ErroMensagem("JSON inválido. Confira os campos e a especialidade informada.");
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public ErroMensagem conflito() {
        return new ErroMensagem("Cadastro em conflito: email, CRM ou CPF já registrado, ou dados incompatíveis com o banco.");
    }

    @ExceptionHandler(AuthenticationException.class)
    @ResponseStatus(HttpStatus.UNAUTHORIZED)
    public ErroMensagem autenticacao() {
        return new ErroMensagem("Login ou senha inválidos");
    }

    @ExceptionHandler(RegraDeNegocioException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ErroMensagem regraDeNegocio(RegraDeNegocioException erro) {
        return new ErroMensagem(erro.getMessage());
    }

    public record ErroCampo(String campo, String mensagem) {}
    public record ErroMensagem(String mensagem) {}
}
