package com.microthon.contest.repository;

import com.microthon.contest.entity.Contest;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ContestRepository extends JpaRepository<Contest, Long> {

  boolean existsByIdAndHostId(Long id, Long hostId);
}
