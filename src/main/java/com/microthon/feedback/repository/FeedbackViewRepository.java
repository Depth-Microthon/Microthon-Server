package com.microthon.feedback.repository;

import com.microthon.feedback.entity.FeedbackView;
import org.springframework.data.jpa.repository.JpaRepository;

public interface FeedbackViewRepository extends JpaRepository<FeedbackView, Long> {

  boolean existsByUserIdAndFeedbackId(Long userId, Long feedbackId);
}
