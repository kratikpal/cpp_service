package com.compiler.cpp.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class CodeRequest {
    private String code;
    private String input;
}
