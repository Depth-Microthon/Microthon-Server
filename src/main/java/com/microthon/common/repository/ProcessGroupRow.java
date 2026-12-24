package com.microthon.common.repository;

import com.microthon.common.provided.ProcessType;
import com.microthon.global.type.Round;

/** 순서대로 실행할 단계 묶음 */
public record ProcessGroupRow(ProcessType processType, Long contestId, Round round) {}
