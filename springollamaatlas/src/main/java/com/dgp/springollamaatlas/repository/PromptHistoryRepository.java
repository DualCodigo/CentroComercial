package com.dgp.springollamaatlas.repository;

import com.dgp.springollamaatlas.model.PromptHistory;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface PromptHistoryRepository extends MongoRepository<PromptHistory, String> {
    List<PromptHistory> findTop20ByOrderByCreatedAtDesc();
}