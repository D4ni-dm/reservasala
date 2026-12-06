package com.danieldiaz.reservasala.seguridad;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;

import com.danieldiaz.reservasala.usuario.Usuario;

@Service 
public class TokenService {
    private final JwtEncoder encoder;
    private final long duracionHoras;

    public TokenService(JwtEncoder encoder, @Value("${jwt.duracion-horas}") long duracionHoras) {
        this.encoder = encoder;
        this.duracionHoras = duracionHoras;
    }

    public String generar(Usuario usuario) {
        Instant ahora = Instant.now();

        JwtClaimsSet claims = JwtClaimsSet.builder().subject(usuario.getId().toString()).issuedAt(ahora).expiresAt(ahora.plus(duracionHoras, ChronoUnit.HOURS)).claim("nombre", usuario.getNombre()).build();

        JwsHeader cabecera = JwsHeader.with(MacAlgorithm.HS256).build();

        return encoder.encode(JwtEncoderParameters.from(cabecera, claims)).getTokenValue();
    }
}