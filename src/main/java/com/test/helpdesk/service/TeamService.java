package com.test.helpdesk.service;

import com.test.helpdesk.repository.TeamRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
public class TeamService {
    private final TeamRepository teamRepository;

    public TeamService(TeamRepository teamRepository) {
        this.teamRepository = teamRepository;
    }

    public List<Map<String, Object>> getTeams() {
        return teamRepository.findAll();
    }
}
