package com.accessrevocation.controller;

import com.accessrevocation.dto.AccessChangeRequest;
import com.accessrevocation.dto.UserResponse;
import com.accessrevocation.entity.AccessHistory;
import com.accessrevocation.enums.AccessStatus;
import com.accessrevocation.service.AccessService;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin")
@PreAuthorize("hasRole('ADMIN')")
public class AccessController {
    private final AccessService accessService;

    public AccessController(AccessService accessService) {
        this.accessService = accessService;
    }

    @GetMapping("/users")
    public List<UserResponse> users() {
        return accessService.allUsers();
    }

    @PutMapping("/grant/{userId}")
    public UserResponse grant(@PathVariable String userId,
                              @Valid @RequestBody AccessChangeRequest request,
                              Authentication authentication) {
        return accessService.changeAccess(userId, (String) authentication.getPrincipal(),
                request.reason(), AccessStatus.ACTIVE);
    }

    @PutMapping("/revoke/{userId}")
    public UserResponse revoke(@PathVariable String userId,
                               @Valid @RequestBody AccessChangeRequest request,
                               Authentication authentication) {
        return accessService.changeAccess(userId, (String) authentication.getPrincipal(),
                request.reason(), AccessStatus.REVOKED);
    }

    @PutMapping("/restore/{userId}")
    public UserResponse restore(@PathVariable String userId,
                                @Valid @RequestBody AccessChangeRequest request,
                                Authentication authentication) {
        return accessService.changeAccess(userId, (String) authentication.getPrincipal(),
                request.reason(), AccessStatus.ACTIVE);
    }

    @GetMapping("/history")
    public List<AccessHistory> history() {
        return accessService.allHistory();
    }
}
