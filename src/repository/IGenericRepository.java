package repository;

import java.util.List;

public interface IGenericRepository<T, ID> {
    void add(T entity);

    void remove(ID id);

    // Changed from Optional<T> to T to match your implementation
    // Added 'throws Exception' to allow custom checked exceptions in implementations
    T findById(ID id) throws Exception;

    List<T> findAll();
}