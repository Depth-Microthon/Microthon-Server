package com.microthon.contest.repository;

import com.microthon.contest.entity.ContestPart;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ContestPartRepository extends JpaRepository<ContestPart, Long> {

  List<ContestPart> findByContestId(Long contestId);
}
