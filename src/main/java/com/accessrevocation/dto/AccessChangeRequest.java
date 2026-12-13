package com.accessrevocation.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record AccessChangeRequest(@NotBlank @Size(max = 300) String reason) {}
