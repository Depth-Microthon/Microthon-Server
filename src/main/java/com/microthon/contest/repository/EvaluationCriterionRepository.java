package com.microthon.contest.repository;

import com.microthon.contest.entity.EvaluationCriterion;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EvaluationCriterionRepository extends JpaRepository<EvaluationCriterion, Long> {

  List<EvaluationCriterion> findByContestIdOrderBySortOrder(Long contestId);
}
