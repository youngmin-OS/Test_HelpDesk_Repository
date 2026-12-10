package com.test.helpdesk.service;


import com.test.helpdesk.repository.UserRepository;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;

@Service
public class AdminService {
    private final UserRepository userRepository;
    public AdminService(UserRepository userRepository) {
        this.userRepository = userRepository;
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
}
