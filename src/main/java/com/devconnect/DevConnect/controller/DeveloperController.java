package com.devconnect.DevConnect.controller;

import com.devconnect.DevConnect.dto.developer.CreateDeveloperRequest;
import com.devconnect.DevConnect.dto.developer.DeveloperResponse;
import com.devconnect.DevConnect.dto.developer.UpdateDeveloperRequestDTO;
import com.devconnect.DevConnect.service.DeveloperService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/developers")
public class DeveloperController {

    private final DeveloperService developerService;

    DeveloperController(DeveloperService developerService) {
        this.developerService = developerService;
    }


    @GetMapping
    public List<DeveloperResponse> getAllDevelopers() {
        return developerService.getAllDevelopers();
    }

    // Path Variable
    @GetMapping("/{id}")
    public ResponseEntity<DeveloperResponse> getDeveloperByID(@PathVariable Long id) {
        return ResponseEntity.ok(developerService.getDeveloperById(id));
    }

    @GetMapping("/search")
    public List<DeveloperResponse> getDevelopersBySkill(
            @RequestParam String skill,
            @RequestParam(required = false) String name,
            @RequestParam(defaultValue = "0") int cpunt
    ) {

        return developerService.getDeveloperBySkill(skill);
    }

    @PostMapping

    public ResponseEntity<DeveloperResponse> createDeveloper(
            @Valid @RequestBody CreateDeveloperRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED).body(developerService.createDeveloper(request));
    }

    @PostMapping("/{id}/skills")
    public ResponseEntity<DeveloperResponse> addSkillsToDeveloper(
            @PathVariable Long id,
            @RequestBody List<Long> skillIds
    ) {
        return ResponseEntity.ok(developerService.addSkillsToDeveloper(id, skillIds));
    }

    @PutMapping("/{id}")
    public ResponseEntity<DeveloperResponse> replaceDeveloper(
            @PathVariable Long id,
            @Valid @RequestBody UpdateDeveloperRequestDTO request
    ) {
        return ResponseEntity.ok(developerService.replaceDeveloper(id, request));
    }

    @PatchMapping("/{id}")
    public ResponseEntity<DeveloperResponse> updateDeveloper(
            @PathVariable Long id,
            @Valid @RequestBody UpdateDeveloperRequestDTO request
    ) {
        return ResponseEntity.ok(developerService.updateDeveloper(id, request));
    }

}
