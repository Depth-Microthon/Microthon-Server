package com.microthon.feedback.repository;

import com.microthon.feedback.entity.FeedbackPart;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface FeedbackPartRepository extends JpaRepository<FeedbackPart, Long> {

  List<FeedbackPart> findByFeedbackId(Long feedbackId);
}
