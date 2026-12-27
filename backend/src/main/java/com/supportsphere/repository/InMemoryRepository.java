package com.supportsphere.repository;

import com.supportsphere.model.Identifiable;

import java.util.*;

public class InMemoryRepository<T extends Identifiable> implements Repository<T> {
    private final Map<Long, T> store = new HashMap<>();
    private long nextId = 1;

    @Override
    public T save(T entity) {
        if (entity.getId() == null) {
            entity.setId(nextId++);
        }
        store.put(entity.getId(), entity);
        return entity;
     }

    @Override
    public Optional<T> findById(Long id)
    {
        return Optional.ofNullable(store.get(id));
    }

    @Override
    public List<T> findAll()
    {
        return List.copyOf(store.values());
    }

    @Override
    public boolean deleteById(Long id)
    {
        return store.remove(id) != null;
    }

    @Override
    public int count()
    {
        return store.size();
    }
}