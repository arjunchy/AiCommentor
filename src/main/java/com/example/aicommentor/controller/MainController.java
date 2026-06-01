package com.example.aicommentor.controller;

import com.example.aicommentor.dto.JobRequest;
import com.example.aicommentor.service.connection.ConnectionService;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.apache.coyote.Response;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

@Data
@RequiredArgsConstructor  // ← Keep this one only
@RestController
@RequestMapping("/api/comments")
public class MainController {

    private final ConnectionService connectionService;

    @PostMapping("/")
    public ResponseEntity<?> createJob(@RequestBody JobRequest request){
        final var jobUpdate = connectionService.open(request.path());
        return ResponseEntity.ok(jobUpdate);
    }

    @GetMapping(value = "/sse/{jobId}", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter getSseEmitter(@PathVariable String jobId){
        return connectionService.get(jobId);
    }
}