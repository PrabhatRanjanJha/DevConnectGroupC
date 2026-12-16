package com.devconnect.DevConnect.service;

import com.devconnect.DevConnect.model.Skill;

import java.util.List;

public interface SkillService {

    List<Skill> getAllSkills();

    Skill createSkill(Skill skill);
}
