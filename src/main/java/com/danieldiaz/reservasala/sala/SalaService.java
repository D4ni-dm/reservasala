package com.danieldiaz.reservasala.sala;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service 
public class SalaService {
    private final SalaRepository repo;

    public SalaService(SalaRepository repo) {
        this.repo = repo;
    }

    public List<Sala> listar() {
        return repo.findAll();
    }

    public Sala buscar(Long id) {
        return repo.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Sala no encontrada"));
    }

    public Sala crear(Sala datos) {
        Sala nueva = new Sala(datos.getNombre(), datos.getCapacidad(), datos.getUbicacion());
        return repo.save(nueva);
    }

    public Sala actualizar(Long id, Sala datos) {
        Sala sala = buscar(id);

        sala.setNombre(datos.getNombre());
        sala.setCapacidad(datos.getCapacidad());
        sala.setUbicacion(datos.getUbicacion());

        return repo.save(sala);
    }

    public void borrar(Long id) {
        Sala sala = buscar(id);

        repo.delete(sala);
    }
}