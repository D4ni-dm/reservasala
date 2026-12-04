package com.danieldiaz.reservasala.sala;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.danieldiaz.reservasala.reserva.ReservaRepository;

@Service 
public class SalaService {
    private final SalaRepository repo;
    private final ReservaRepository reservaRepo;

    public SalaService(SalaRepository repo, ReservaRepository reseservaRepo) {
        this.repo = repo;
        this.reservaRepo = reseservaRepo;
    }

    public List<Sala> listar() {
        return repo.findAll();
    }

    public Sala buscar(Long id) {
        return repo.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Sala no encontrada"));
    }

    public Sala crear(Sala datos) {
        if (repo.existsByNombre(datos.getNombre())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Ya existe una sala con ese nombre.");
        }

        Sala nueva = new Sala(datos.getNombre(), datos.getCapacidad(), datos.getUbicacion());
        return repo.save(nueva);
    }

    public Sala actualizar(Long id, Sala datos) {
        Sala sala = buscar(id);

        if (repo.existsByNombreAndIdNot(datos.getNombre(), id)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Ya existe una sala con ese nombre.");
        }

        sala.setNombre(datos.getNombre());
        sala.setCapacidad(datos.getCapacidad());
        sala.setUbicacion(datos.getUbicacion());

        return repo.save(sala);
    }

    public void borrar(Long id) {
        Sala sala = buscar(id);

        if (reservaRepo.existsBySalaId(id)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "No se puede borrar una sala con reservas.");
        }

        repo.delete(sala);
    }
}