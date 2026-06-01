package com.example.aicommentor.service.filemethod;

import com.example.aicommentor.model.FileMethodCache;

public interface FileMethodCacheService {

    void save(FileMethodCache cache);

    boolean exists(String methodHash);

    FileMethodCache get(String methodHash);
}