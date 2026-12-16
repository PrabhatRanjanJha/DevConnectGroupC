package com.devconnect.DevConnect.dto;

import com.devconnect.DevConnect.model.ProjectMemberRole;

public record ProjectMemberRequest(Long developerId, ProjectMemberRole role) {}
