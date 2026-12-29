package com.microthon.feedback.repository;

import com.microthon.feedback.entity.LinkReadResult;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LinkReadResultRepository extends JpaRepository<LinkReadResult, Long> {

  List<LinkReadResult> findByFeedbackId(Long feedbackId);
}
