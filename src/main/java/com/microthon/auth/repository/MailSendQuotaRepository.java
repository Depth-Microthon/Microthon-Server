package com.microthon.auth.repository;

import com.microthon.auth.entity.MailSendQuota;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MailSendQuotaRepository extends JpaRepository<MailSendQuota, Long> {}
