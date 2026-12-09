package org.delcom.ifs25059springbootcompetia.domain.repository;

import java.util.List;
import java.util.Optional;

/** Generic persistence contract shared by domain repositories. */
public interface IRepository<T, ID> {
    Optional<T> findById(ID id);
    T save(T entity);
    List<T> findAll();
    boolean deleteById(ID id);
}
