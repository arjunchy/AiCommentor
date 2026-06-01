package com.example.aicommentor.service.file;

import java.io.IOException;
import java.nio.file.Path;

public interface FileService {
    void scanProject(String jobId);

    void uploadFile(String jobId, String jobFileId) throws IOException;

    Path getFilePath(String jobFileId);
    void writeFile(Path path, String content) throws IOException;
}
