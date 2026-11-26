package com.driveeasy.client.repository;

import com.driveeasy.client.model.Client;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Repository en mémoire pour les clients (sans base de données).
 */
@Repository
public class ClientRepository {

    private final ConcurrentHashMap<Long, Client> storage = new ConcurrentHashMap<>();
    private final AtomicLong sequence = new AtomicLong(0);

    public List<Client> findAll() {
        List<Client> list = new ArrayList<>(storage.values());
        list.sort(Comparator.comparing(Client::getId));
        return list;
    }

    public Optional<Client> findById(Long id) {
        return Optional.ofNullable(storage.get(id));
    }

    public Optional<Client> findByCinIgnoreCase(String cin) {
        if (cin == null) {
            return Optional.empty();
        }
        return storage.values().stream()
                .filter(c -> c.getCin().equalsIgnoreCase(cin.trim()))
                .findFirst();
    }

    public Optional<Client> findByEmailIgnoreCase(String email) {
        if (email == null) {
            return Optional.empty();
        }
        return storage.values().stream()
                .filter(c -> c.getEmail().equalsIgnoreCase(email.trim()))
                .findFirst();
    }

    public Optional<Client> findByNumeroPermisIgnoreCase(String numeroPermis) {
        if (numeroPermis == null) {
            return Optional.empty();
        }
        return storage.values().stream()
                .filter(c -> c.getNumeroPermis().equalsIgnoreCase(numeroPermis.trim()))
                .findFirst();
    }

    public Client save(Client client) {
        if (client.getId() == null) {
            client.setId(sequence.incrementAndGet());
        }
        storage.put(client.getId(), client);
        return client;
    }

    public void deleteById(Long id) {
        storage.remove(id);
    }
}
