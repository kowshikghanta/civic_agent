package com.civicagent.civic_agent_backend.dto;

import lombok.Data;

@Data
public class ComplaintRequest {
    private String title;
    private String description;
}