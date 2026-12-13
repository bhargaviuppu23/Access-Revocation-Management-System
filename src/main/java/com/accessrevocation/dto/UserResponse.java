package com.accessrevocation.dto;

import com.accessrevocation.enums.AccessStatus;
import com.accessrevocation.enums.Role;
import java.time.Instant;

public record UserResponse(String id, String name, String email, Role role,
                           AccessStatus accessStatus, Instant createdAt) {}
