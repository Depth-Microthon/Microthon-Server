package com.microthon.feedback.repository;

import com.microthon.feedback.entity.Rating;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RatingRepository extends JpaRepository<Rating, Long> {

  boolean existsByContestIdAndUserId(Long contestId, Long userId);
}
