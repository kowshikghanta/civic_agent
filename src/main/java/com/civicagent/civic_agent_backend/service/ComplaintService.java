package com.civicagent.civic_agent_backend.service;

import com.civicagent.civic_agent_backend.dto.ComplaintRequest;
import com.civicagent.civic_agent_backend.model.*;
import com.civicagent.civic_agent_backend.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class ComplaintService {

    private final ComplaintRepository complaintRepository;
    private final UserRepository userRepository;
    private final DepartmentRepository departmentRepository;
    public Complaint submitComplaint(ComplaintRequest request) {

        String email = SecurityContextHolder
                .getContext()
                .getAuthentication()
                .getName();

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Complaint complaint = Complaint.builder()
                .title(request.getTitle())
                .description(request.getDescription())
                .status(ComplaintStatus.OPEN)
                .priority("LOW")
                .category("UNCLASSIFIED")
                .user(user)
                .createdAt(LocalDateTime.now())
                .build();
        Department assignedDepartment = autoAssignDepartment(request.getDescription());
        complaint.setDepartment(assignedDepartment);
        return complaintRepository.save(complaint);
    }

    private Department autoAssignDepartment(String description) {

        String desc = description.toLowerCase();

        if (desc.contains("water") || desc.contains("leak")) {
            return departmentRepository.findByName("Water Department")
                    .orElseThrow();
        }

        if (desc.contains("garbage") || desc.contains("waste")) {
            return departmentRepository.findByName("Sanitation Department")
                    .orElseThrow();
        }

        if (desc.contains("road") || desc.contains("pothole")) {
            return departmentRepository.findByName("Roads Department")
                    .orElseThrow();
        }

        if (desc.contains("electricity") || desc.contains("power")) {
            return departmentRepository.findByName("Electricity Department")
                    .orElseThrow();
        }

        return departmentRepository.findAll().get(0); // fallback
    }
}