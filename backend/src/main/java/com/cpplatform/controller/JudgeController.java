package com.cpplatform.controller;

import com.cpplatform.model.SubmitRequest;
import com.cpplatform.model.SubmitResponse;
import com.cpplatform.service.JudgeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
public class JudgeController {

    @Autowired
    private JudgeService judgeService;

    @GetMapping("/health")
    public ResponseEntity<Map<String, Object>> healthCheck() {
        return ResponseEntity.ok(judgeService.checkHealth());
    }

    @PostMapping("/judge/test")
    public ResponseEntity<SubmitResponse> testJudge(@RequestBody SubmitRequest request) {
        if (request.getLanguage() == null || request.getSourceCode() == null) {
            return ResponseEntity.badRequest().build();
        }
        return ResponseEntity.ok(judgeService.judge(request));
    }
}
