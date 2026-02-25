package com.AIproj.AiProj.controller;

import com.AIproj.AiProj.dto.*;
import com.AIproj.AiProj.service.AiService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/ai")
public class AiController {

    private final AiService aiService;

    public AiController(AiService aiService) {
        this.aiService = aiService;
    }

    @PostMapping("/improve")
    public ResponseEntity<AiResponse> improve(@RequestBody AiRequest request) {
        return ResponseEntity.ok(aiService.improve(request));
    }

    @PostMapping("/summarize")
    public ResponseEntity<AiResponse> summarize(@RequestBody AiRequest request) {
        return ResponseEntity.ok(aiService.summarize(request));
    }

    @PostMapping("/suggest-tags")
    public ResponseEntity<AiResponse> suggestTags(@RequestBody AiRequest request) {
        return ResponseEntity.ok(aiService.suggestTags(request));
    }
}
