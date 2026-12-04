package com.danieldiaz.reservasala.usuario;

import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service 
public class UsuarioService {
    private final UsuarioRepository repo;
    private final PasswordEncoder encoder;

    public UsuarioService(UsuarioRepository repo, PasswordEncoder encoder) {
        this.repo = repo;
        this.encoder = encoder;
    }

    public UsuarioResponse registrar(RegistroRequest req) {
        if(repo.existsByEmail(req.email())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Ya existe un usuario con ese email.");
        }

        String hash = encoder.encode(req.password());
        Usuario guardado = repo.save(new Usuario(req.email(), hash, req.nombre()));

        return new UsuarioResponse(guardado.getId(), guardado.getEmail(), guardado.getNombre());
    }
}
