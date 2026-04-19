package repository;

import java.util.List;
import java.util.Optional;

public interface IGenericRepository<T, ID> {
    void add(T entity);
    void remove(ID id);
    Optional<T> findById(ID id);
    List<T> findAll();
}