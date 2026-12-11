package com.test.helpdesk.service;


import com.test.helpdesk.repository.RequestRepository;
import com.test.helpdesk.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Map;

@Service
public class AdminService {
    private final UserRepository userRepository;
    private final RequestRepository requestRepository;

    public AdminService(UserRepository userRepository, RequestRepository requestRepository) {
        this.userRepository = userRepository;
        this.requestRepository = requestRepository;
    }

    public int getTeamId(int userId){
        Integer teamId = userRepository.findTeamId(userId);

        if(teamId == null){
            throw new AccessDeniedException("접근 불가");
        }
        return teamId;
    }

    public void checkTeam(int userId, int teamId){
        if(getTeamId(userId) != teamId){
            throw new org.springframework.security.access.AccessDeniedException("다른 부서 업무함 접근 불가");
        }
    }

    public List<Map<String, Object>> getTickets(int userId){
        int teamId = getTeamId(userId);
        return requestRepository.findByTeamId(teamId);
    }

    public void accept(int userId, int ticketId){
        int teamId = getTeamId(userId);
        int rows = requestRepository.accept(ticketId, teamId, userId);

        if (rows == 0) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "접수 불가");
        }
    }
}
