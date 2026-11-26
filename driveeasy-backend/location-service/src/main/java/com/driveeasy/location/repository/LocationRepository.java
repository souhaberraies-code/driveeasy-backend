package com.driveeasy.location.repository;

import com.driveeasy.location.model.Location;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Repository en mémoire pour les locations (sans base de données).
 */
@Repository
public class LocationRepository {

    private final ConcurrentHashMap<Long, Location> storage = new ConcurrentHashMap<>();
    private final AtomicLong sequence = new AtomicLong(0);

    public List<Location> findAll() {
        List<Location> list = new ArrayList<>(storage.values());
        list.sort(Comparator.comparing(Location::getId));
        return list;
    }

    public Optional<Location> findById(Long id) {
        return Optional.ofNullable(storage.get(id));
    }

    public Location save(Location location) {
        if (location.getId() == null) {
            location.setId(sequence.incrementAndGet());
        }
        storage.put(location.getId(), location);
        return location;
    }
}
