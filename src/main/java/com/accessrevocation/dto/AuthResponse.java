package com.accessrevocation.dto;

import com.accessrevocation.enums.AccessStatus;
import com.accessrevocation.enums.Role;

public record AuthResponse(String token, String tokenType, String userId,
                           String name, String email, Role role, AccessStatus accessStatus) {}
