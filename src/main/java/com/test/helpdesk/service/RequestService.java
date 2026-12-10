package com.test.helpdesk.service;

import com.test.helpdesk.repository.RequestRepository;
import com.test.helpdesk.repository.TeamRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
public class RequestService {
    private final RequestRepository requestRepository;
    private final TeamRepository teamRepository;

    public RequestService(RequestRepository requestRepository, TeamRepository teamRepository) {
        this.requestRepository = requestRepository;
        this.teamRepository = teamRepository;
    }

    public void create(int userId, Integer teamId, String request, String userDept) {
        if (teamId == null) {
            throw new IllegalArgumentException("담당 팀을 선택해 주세요.");
        }

        if(request == null || request.isBlank()){
            throw new IllegalArgumentException("요청 내용을 입력해 주세요.");
        }

        if(userDept == null || userDept.isBlank()){
            throw new IllegalArgumentException("내 부서를 입력해 주세요.");
        }

        requestRepository.save(userId, teamId, request.strip(),userDept);
    }

    public List<Map<String, Object>> getTickets(int userId) {
        return requestRepository.findByUserId(userId);
    }
}
