package com.driveeasy.vehicule.repository;

import com.driveeasy.vehicule.model.Vehicule;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Repository en mémoire pour les véhicules (sans base de données).
 */
@Repository
public class VehiculeRepository {

    private final ConcurrentHashMap<Long, Vehicule> storage = new ConcurrentHashMap<>();
    private final AtomicLong sequence = new AtomicLong(0);

    public List<Vehicule> findAll() {
        List<Vehicule> list = new ArrayList<>(storage.values());
        list.sort(Comparator.comparing(Vehicule::getId));
        return list;
    }

    public Optional<Vehicule> findById(Long id) {
        return Optional.ofNullable(storage.get(id));
    }

    public Optional<Vehicule> findByImmatriculationIgnoreCase(String immatriculation) {
        if (immatriculation == null) {
            return Optional.empty();
        }
        return storage.values().stream()
                .filter(v -> v.getImmatriculation().equalsIgnoreCase(immatriculation.trim()))
                .findFirst();
    }

    public Vehicule save(Vehicule vehicule) {
        if (vehicule.getId() == null) {
            vehicule.setId(sequence.incrementAndGet());
        }
        storage.put(vehicule.getId(), vehicule);
        return vehicule;
    }

    public void deleteById(Long id) {
        storage.remove(id);
    }

    public boolean existsById(Long id) {
        return storage.containsKey(id);
    }
}
