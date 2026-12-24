package com.supportsphere.repository;

import com.supportsphere.model.Identifiable;

import java.util.List;

public interface Repository<T extends Identifiable> {
    T save(T entity);
    T findById(Long id);
    List<T> findAll();
    boolean deleteById(Long id);
    int count();
}
