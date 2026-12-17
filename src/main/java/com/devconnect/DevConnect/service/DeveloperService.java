package com.devconnect.DevConnect.service;

import com.devconnect.DevConnect.dto.developer.CreateDeveloperRequest;
import com.devconnect.DevConnect.dto.developer.DeveloperResponse;
import com.devconnect.DevConnect.dto.developer.UpdateDeveloperRequestDTO;
import com.devconnect.DevConnect.dto.PageResponseDTO;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface DeveloperService {

    /*
    Retrieves all the developer profiles
     */
    List<DeveloperResponse> getAllDevelopers();

    PageResponseDTO<DeveloperResponse> getAllDevelopers(Pageable pageable);

    /*
    Retrieves a developer profile by ID
     */
    DeveloperResponse getDeveloperById(Long id);

    /*
    Search developers by skill(Case-Sensitive)
     */
    List<DeveloperResponse> getDeveloperBySkill(String skill);

    PageResponseDTO<DeveloperResponse> getDeveloperBySkill(String skill, Pageable pageable);

    /*
    Create a new Developer Profile
     */
    DeveloperResponse createDeveloper(CreateDeveloperRequest request);

    DeveloperResponse addSkillsToDeveloper(Long developerId, List<Long> skillIds);

    /*
    Update the complete Developer Profile
     */
    DeveloperResponse replaceDeveloper(Long id, UpdateDeveloperRequestDTO request);

    /*
    Partially update a developer profile
     */
    DeveloperResponse updateDeveloper(Long id, UpdateDeveloperRequestDTO request);



}
