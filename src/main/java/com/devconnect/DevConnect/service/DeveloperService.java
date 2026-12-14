package com.devconnect.DevConnect.service;

import com.devconnect.DevConnect.dto.developer.CreateDeveloperRequest;
import com.devconnect.DevConnect.dto.developer.DeveloperResponse;
import com.devconnect.DevConnect.dto.developer.PatchDeveloperRequest;
import com.devconnect.DevConnect.dto.developer.UpdateDeveloperRequest;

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
    DeveloperResponse createDeveloper(CreateDeveloperRequest createDeveloperRequest);

    /*
    Update the complete Developer Profile
     */
    DeveloperResponse replaceDeveloper(Long id, UpdateDeveloperRequest request);

    /*
    Partially update a developer profile
     */
    DeveloperResponse updateDeveloper(Long id, PatchDeveloperRequest request);

}