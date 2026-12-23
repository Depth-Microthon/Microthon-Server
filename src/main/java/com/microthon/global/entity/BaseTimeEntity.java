package com.microthon.global.entity;

import jakarta.persistence.Column;
import jakarta.persistence.MappedSuperclass;
import java.time.LocalDateTime;
import lombok.Getter;
import org.springframework.data.annotation.LastModifiedDate;

/** 생성·수정 시각이 있는 엔티티의 부모 */
@Getter
@MappedSuperclass
public abstract class BaseTimeEntity extends BaseCreatedTimeEntity {

  @LastModifiedDate
  @Column(nullable = false)
  private LocalDateTime updatedAt;
}
