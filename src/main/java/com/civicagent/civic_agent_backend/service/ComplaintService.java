package com.civicagent.civic_agent_backend.service;

import com.civicagent.civic_agent_backend.dto.ComplaintRequest;
import com.civicagent.civic_agent_backend.model.*;
import com.civicagent.civic_agent_backend.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import java.util.*;
import com.civicagent.civic_agent_backend.dto.AiResponse;
import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class ComplaintService {

    private final ComplaintRepository complaintRepository;
    private final UserRepository userRepository;
    private final DepartmentRepository departmentRepository;
    private final RestTemplate restTemplate;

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
                .user(user)
                .createdAt(LocalDateTime.now())
                .build();

        try {

            String flaskUrl = "http://localhost:5001/classify";

            Map<String, String> requestBody = new HashMap<>();
            requestBody.put("description", request.getDescription());

            ResponseEntity<AiResponse> response =
                    restTemplate.postForEntity(flaskUrl, requestBody, AiResponse.class);

            AiResponse ai = response.getBody();

            complaint.setCategory(ai.getCategory());
            complaint.setPriority(ai.getPriority());

            Department department = mapCategoryToDepartment(ai.getCategory());
            complaint.setDepartment(department);

        } catch (Exception e) {

            complaint.setCategory("UNCLASSIFIED");
            complaint.setPriority("LOW");

            Department fallbackDept =
                    autoAssignDepartment(request.getDescription());

            complaint.setDepartment(fallbackDept);
        }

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
    private Department mapCategoryToDepartment(String category) {

        return switch (category) {
            case "WATER" ->
                    departmentRepository.findByName("Water Department").orElseThrow();
            case "WASTE" ->
                    departmentRepository.findByName("Sanitation Department").orElseThrow();
            case "ROAD" ->
                    departmentRepository.findByName("Roads Department").orElseThrow();
            case "ELECTRICITY" ->
                    departmentRepository.findByName("Electricity Department").orElseThrow();
            default -> throw new RuntimeException("Unknown category: " + category);
        };
    }
}