package com.civicagent.civic_agent_backend.repository;

import com.civicagent.civic_agent_backend.model.Complaint;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ComplaintRepository extends JpaRepository<Complaint, Long> {
}