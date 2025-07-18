package com.compiler.cpp.controller;

import com.compiler.cpp.dto.CodeRequest;
import com.compiler.cpp.dto.CodeResponse;
import com.compiler.cpp.service.CppCompilerService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class CppCompilerController {
    private final CppCompilerService cppCompilerService;

    public CppCompilerController(CppCompilerService cppCompilerService) {
        this.cppCompilerService = cppCompilerService;
    }

    @PostMapping("/compile")
    public ResponseEntity<?> compileCode(@RequestBody CodeRequest request) {
        return cppCompilerService.compileCode(request);
    }
}
