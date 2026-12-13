package com.accessrevocation.service;

import com.accessrevocation.dto.UserResponse;
import com.accessrevocation.entity.AccessHistory;
import com.accessrevocation.entity.User;
import com.accessrevocation.enums.AccessStatus;
import com.accessrevocation.enums.HistoryAction;
import com.accessrevocation.repository.AccessHistoryRepository;
import com.accessrevocation.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.util.List;

@Service
public class AccessService {
    private final UserRepository users;
    private final AccessHistoryRepository history;

    public AccessService(UserRepository users, AccessHistoryRepository history) {
        this.users = users;
        this.history = history;
    }

    public UserResponse currentUser(String userId) {
        return toResponse(getUser(userId));
    }

    public List<UserResponse> allUsers() {
        return users.findAll().stream().map(this::toResponse).toList();
    }

    public UserResponse changeAccess(String targetId, String adminId, String reason,
                                     AccessStatus newStatus) {
        User target = getUser(targetId);
        User admin = getUser(adminId);

        if (target.getId().equals(admin.getId())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                    "Administrators cannot change their own access through this endpoint.");
        }
        if (target.getAccessStatus() == newStatus) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "User already has access status " + newStatus + ".");
        }

        AccessStatus oldStatus = target.getAccessStatus();
        target.setAccessStatus(newStatus);
        target.setUpdatedAt(Instant.now());
        users.save(target);

        HistoryAction action = newStatus == AccessStatus.REVOKED
                ? HistoryAction.REVOKED
                : (oldStatus == AccessStatus.REVOKED ? HistoryAction.RESTORED : HistoryAction.GRANTED);

        history.save(new AccessHistory(target.getId(), target.getEmail(), action,
                admin.getId(), admin.getEmail(), reason));
        return toResponse(target);
    }

    public List<AccessHistory> allHistory() {
        return history.findAllByOrderByPerformedAtDesc();
    }

    public List<AccessHistory> userHistory(String userId) {
        return history.findByUserIdOrderByPerformedAtDesc(userId);
    }

    private User getUser(String id) {
        return users.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found."));
    }

    private UserResponse toResponse(User user) {
        return new UserResponse(user.getId(), user.getName(), user.getEmail(),
                user.getRole(), user.getAccessStatus(), user.getCreatedAt());
    }
}
