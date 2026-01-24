package com.example.basemongo.repository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.repository.NoRepositoryBean;

@NoRepositoryBean
public interface BaseMongoRepository<T, ID> extends MongoRepository<T, ID> {

    default Optional<T> findOneRequired(ID id) {
        return findById(id);
    }

    default List<T> findAllByIds(Iterable<ID> ids) {
        return findAllById(ids);
    }
}
