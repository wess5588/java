package repository;

import java.util.List;

public interface IGenericRepository<T, ID> {
    void add(T entity);

    void remove(ID id);

    T findById(ID id) throws Exception;

    List<T> findAll();
}
