package com.danieldiaz.reservasala.reserva;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.danieldiaz.reservasala.sala.Sala;
import com.danieldiaz.reservasala.sala.SalaService;

@Service 
public class ReservaService {
    private final ReservaRepository repo;
    private final SalaService salaService;

    public ReservaService(ReservaRepository repo, SalaService salaService) {
        this.repo = repo;
        this.salaService = salaService;
    }

    public List<Reserva> listar() {
        return repo.findAll();
    }

    public Reserva buscar(Long id) {
        return repo.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Reserva no encontrada"));
    }

    public Reserva crear(ReservaRequest req) {
        Sala sala = salaService.buscar(req.salaId());
        return repo.save(new Reserva(sala, req.titulo(), req.responsable(), req.inicio(), req.fin()));
    }

    public void borrar(Long id) {
        Reserva reserva = buscar(id);

        repo.delete(reserva);
    }
}