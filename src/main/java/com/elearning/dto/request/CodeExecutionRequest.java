package com.elearning.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class CodeExecutionRequest {
    @NotBlank private String code;
    @NotBlank private String language; // java, python, javascript, sql
}
