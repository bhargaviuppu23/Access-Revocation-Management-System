package com.accessrevocation.controller;

import com.accessrevocation.dto.UserResponse;
import com.accessrevocation.entity.AccessHistory;
import com.accessrevocation.service.AccessService;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/users")
public class UserController {
    private final AccessService accessService;

    public UserController(AccessService accessService) {
        this.accessService = accessService;
    }

    @GetMapping("/me")
    public UserResponse me(Authentication authentication) {
        return accessService.currentUser((String) authentication.getPrincipal());
    }

    @GetMapping("/me/access-history")
    public List<AccessHistory> myHistory(Authentication authentication) {
        return accessService.userHistory((String) authentication.getPrincipal());
    }
}
