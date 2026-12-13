package com.accessrevocation.repository;

import com.accessrevocation.entity.AccessHistory;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface AccessHistoryRepository extends MongoRepository<AccessHistory, String> {
    List<AccessHistory> findAllByOrderByPerformedAtDesc();
    List<AccessHistory> findByUserIdOrderByPerformedAtDesc(String userId);
}
