package com.danieldiaz.reservasala.usuario;

import java.nio.charset.StandardCharsets;

import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.danieldiaz.reservasala.seguridad.TokenService;

@Service 
public class UsuarioService {
    private final UsuarioRepository repo;
    private final PasswordEncoder encoder;
    private final TokenService tokenService;

    public UsuarioService(UsuarioRepository repo, PasswordEncoder encoder, TokenService tokenService) {
        this.repo = repo;
        this.encoder = encoder;
        this.tokenService = tokenService;
    }

    public UsuarioResponse registrar(RegistroRequest req) {
        if(repo.existsByEmail(req.email())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Ya existe un usuario con ese email.");
        }

        // BCrypt solo admite 72 bytes (no caracteres: "ñ" ocupa 2 y un emoji 4), por eso no basta con @Size
        if (req.password().getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La contraseña es demasiado larga.");
        }

        String hash = encoder.encode(req.password());
        Usuario guardado = repo.save(new Usuario(req.email(), hash, req.nombre()));

        return new UsuarioResponse(guardado.getId(), guardado.getEmail(), guardado.getNombre());
    }

    public TokenResponse login(LoginRequest req) {
        Usuario usuario = repo.findByEmail(req.email()).orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Email o contraseña incorrectos."));
        
        if (!encoder.matches(req.password(), usuario.getPassword())) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Email o contraseña incorrectos.");
        }

        String token = tokenService.generar(usuario);
        
        return new TokenResponse(token);
    }
}
