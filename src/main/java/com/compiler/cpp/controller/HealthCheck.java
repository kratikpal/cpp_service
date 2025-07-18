package com.compiler.cpp.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("health")
public class HealthCheck {
    @GetMapping
    ResponseEntity<String> healthCheck() {
        return ResponseEntity.ok("CPP Compiler is running");
    }
}
