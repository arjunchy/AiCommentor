package com.example.aicommentor.service.filemethod;

import com.example.aicommentor.model.FileMethodCache;
import com.example.aicommentor.repository.FileMethodCacheRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class FileMethodCacheServiceImpl implements FileMethodCacheService {

    private final FileMethodCacheRepository cacheRepository;

    @Override
    public void save(FileMethodCache cache) {
        cacheRepository.save(cache);
    }

    @Override
    public boolean exists(String methodHash) {
        return cacheRepository.existsById(methodHash);
    }

    @Override
    public FileMethodCache get(String methodHash) {
        return cacheRepository.findById(methodHash)
                .orElse(null);
    }
}