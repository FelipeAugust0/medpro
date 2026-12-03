package com.medpro.medpro.controller;

import com.medpro.medpro.model.dto.DadosAutenticacao;
import com.medpro.medpro.model.dto.DadosTokenJWT;
import com.medpro.medpro.model.entity.Usuario;
import com.medpro.medpro.security.TokenService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/login")
public class AutenticacaoController {
    private final AuthenticationManager manager;
    private final TokenService tokens;

    public AutenticacaoController(AuthenticationManager manager, TokenService tokens) {
        this.manager = manager;
        this.tokens = tokens;
    }

    @PostMapping
    public ResponseEntity<DadosTokenJWT> efetuarLogin(@RequestBody @Valid DadosAutenticacao dados) {
        var auth = manager.authenticate(new UsernamePasswordAuthenticationToken(dados.login(), dados.senha()));
        return ResponseEntity.ok(new DadosTokenJWT(tokens.gerarToken((Usuario) auth.getPrincipal())));
    }
}
