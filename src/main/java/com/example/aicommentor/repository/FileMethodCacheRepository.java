package com.example.aicommentor.repository;

import com.example.aicommentor.model.FileMethodCache;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface FileMethodCacheRepository extends CrudRepository<FileMethodCache, String> {
}