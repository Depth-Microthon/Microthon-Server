package com.microthon.feedback.repository;

import com.microthon.feedback.entity.FeedbackView;
import com.microthon.global.type.Round;
import org.springframework.data.jpa.repository.JpaRepository;

public interface FeedbackViewRepository extends JpaRepository<FeedbackView, Long> {

  boolean existsByUserIdAndContestIdAndViewType(Long userId, Long contestId, Round viewType);
}
