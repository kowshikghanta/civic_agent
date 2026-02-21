package com.civicagent.civic_agent_backend.controller;

import com.civicagent.civic_agent_backend.dto.ComplaintRequest;
import com.civicagent.civic_agent_backend.model.Complaint;
import com.civicagent.civic_agent_backend.service.ComplaintService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/complaints")
@RequiredArgsConstructor
public class ComplaintController {

    private final ComplaintService complaintService;

    @PostMapping
    public Complaint submitComplaint(@RequestBody ComplaintRequest request) {
        return complaintService.submitComplaint(request);
    }
}