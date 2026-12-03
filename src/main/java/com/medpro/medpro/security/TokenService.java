package com.medpro.medpro.security;

import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.exceptions.JWTVerificationException;
import com.medpro.medpro.model.entity.Usuario;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class TokenService {
    private static final String ISSUER = "API MedPro";
    private final Algorithm algoritmo;

    public TokenService(@Value("${api.security.token.secret}") String secret) {
        this.algoritmo = Algorithm.HMAC256(secret);
    }

    public String gerarToken(Usuario usuario) {
        return JWT.create().withIssuer(ISSUER).withSubject(usuario.getLogin())
            .withExpiresAt(Instant.now().plus(2, ChronoUnit.HOURS)).sign(algoritmo);
    }

    public String getSubject(String token) throws JWTVerificationException {
        return JWT.require(algoritmo).withIssuer(ISSUER).build().verify(token).getSubject();
    }
}
