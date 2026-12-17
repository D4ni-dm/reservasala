package com.danieldiaz.reservasala.reserva;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.danieldiaz.reservasala.sala.Sala;
import com.danieldiaz.reservasala.sala.SalaService;
import com.danieldiaz.reservasala.usuario.Usuario;
import com.danieldiaz.reservasala.usuario.UsuarioRepository;

@Service 
public class ReservaService {
    private final ReservaRepository repo;
    private final SalaService salaService;
    private final UsuarioRepository usuarioRepo;

    public ReservaService(ReservaRepository repo, SalaService salaService, UsuarioRepository usuarioRepo) {
        this.repo = repo;
        this.salaService = salaService;
        this.usuarioRepo = usuarioRepo;
    }

    public List<ReservaResponse> listar() {
        return repo.findAll().stream().map(ReservaResponse::desde).toList();
    }

    private Reserva buscarEntidad(Long id) {
        return repo.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Reserva no encontrada"));
    }

    public ReservaResponse buscar(Long id) {
        return ReservaResponse.desde(buscarEntidad(id));
    }

    public ReservaResponse crear(ReservaRequest req, Long usuarioId) {
        if (!req.fin().isAfter(req.inicio())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La hora de fin debe ser posterior a la de inicio");
        }
        Sala sala = salaService.buscar(req.salaId());
        Usuario usuario = usuarioRepo.findById(usuarioId).orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Usuario no válido"));
        if (repo.existsBySalaIdAndInicioLessThanAndFinGreaterThan(sala.getId(), req.fin(), req.inicio())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "La sala ya está reservada en ese horario");
        }
        return ReservaResponse.desde(repo.save(new Reserva(sala, req.titulo(), req.inicio(), req.fin(), usuario)));
    }

    public void borrar(Long id, Long usuarioId) {
        Reserva reserva = buscarEntidad(id);

        if (!reserva.getUsuario().getId().equals(usuarioId)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Solo puedes cancelar tus propias reservas");
        }

        repo.delete(reserva);
    }
}