package com.devconnect.DevConnect.service;

import com.devconnect.DevConnect.dto.developer.CreateDeveloperRequest;
import com.devconnect.DevConnect.dto.developer.DeveloperResponse;
import com.devconnect.DevConnect.dto.developer.UpdateDeveloperRequestDTO;

import java.util.List;

public interface DeveloperService {

    /*
    Retrieves all the developer profiles
     */
    List<DeveloperResponse> getAllDevelopers();

    /*
    Retrieves a developer profile by ID
     */
    DeveloperResponse getDeveloperById(Long id);

    /*
    Search developers by skill(Case-Sensitive)
     */
    List<DeveloperResponse> getDeveloperBySkill(String skill);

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
