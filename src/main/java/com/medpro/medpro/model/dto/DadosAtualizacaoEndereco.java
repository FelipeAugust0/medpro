package com.medpro.medpro.model.dto;

import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

// No PUT, campos ausentes preservam os valores atuais do endereço.
public record DadosAtualizacaoEndereco(
    @Pattern(regexp = "(?s).*\\S.*", message = "não pode estar em branco") @Size(max = 100) String logradouro,
    @Pattern(regexp = "(?s).*\\S.*", message = "não pode estar em branco") @Size(max = 100) String bairro,
    @Pattern(regexp = "[0-9]{8}", message = "deve conter 8 dígitos") String cep,
    @Pattern(regexp = "(?s).*\\S.*", message = "não pode estar em branco") @Size(max = 100) String cidade,
    @Pattern(regexp = "[A-Za-z]{2}", message = "deve conter 2 letras") String uf,
    @Size(max = 20) String numero,
    @Size(max = 100) String complemento
) {}
