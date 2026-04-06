package com.gymapp.gym_backend.controller;

import com.gymapp.gym_backend.entity.SessionTemplate;
import com.gymapp.gym_backend.service.SessionTemplateService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.DayOfWeek;
import java.util.List;

@RestController
@RequestMapping("/api/templates")
public class SessionTemplateController {

    private final SessionTemplateService templateService;

    public SessionTemplateController(SessionTemplateService templateService) {
        this.templateService = templateService;
    }

    // GET all template slots
    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping
    public List<SessionTemplate> getAllTemplates() {
        return templateService.getAllTemplates();
    }

    // POST add new slot to template
    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping
    public ResponseEntity<?> addTemplate(@RequestBody AddTemplateRequest request) {
        try {
            SessionTemplate template = templateService.addTemplate(
                    request.dayOfWeek(),
                    request.startHour(),
                    request.endHour()
            );
            return ResponseEntity.ok(template);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    // DELETE remove slot from template
    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{id}")
    public ResponseEntity<?> removeTemplate(@PathVariable Long id) {
        try {
            templateService.removeTemplate(id);
            return ResponseEntity.ok("Template slot removed and next week regenerated");
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    public record AddTemplateRequest(
            DayOfWeek dayOfWeek,
            int startHour,
            int endHour
    ) {}
}