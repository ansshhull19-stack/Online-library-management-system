package com.library.dao;

import java.util.List;

/**
 * Generic Data Access Object contract demonstrating Interfaces and Java Generics.
 *
 * @param <T> Domain entity type
 */
public interface GenericDAO<T> {
    T findById(int id);
    List<T> findAll();
    boolean save(T entity);
    boolean update(T entity);
    boolean delete(int id);
}
