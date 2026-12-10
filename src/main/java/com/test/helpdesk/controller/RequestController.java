package com.test.helpdesk.controller;

import com.test.helpdesk.service.RequestService;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Map;

@RestController
public class RequestController {

    private final RequestService requestService;

    public RequestController(RequestService requestService) {
        this.requestService = requestService;
    }

    @PostMapping("/api/tickets")
    @ResponseStatus(HttpStatus.CREATED)
    public void createTicket(@RequestBody TicketRequest ticket) {
        int userId = 1; //테스트 사용자

        try{
            requestService.create(userId, ticket.teamId(), ticket.request(), ticket.userDept());
        }
        catch(IllegalArgumentException e){
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, e.getMessage());
        }
    }

    @GetMapping("/api/tickets/mine")
    public List<Map<String, Object>> getTickets() {
        int userId = 1;
        return requestService.getTickets(userId);
    }

    public record TicketRequest(Integer teamId, String request, String userDept) {}
}