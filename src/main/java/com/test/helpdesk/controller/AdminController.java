package com.test.helpdesk.controller;

import com.test.helpdesk.service.AdminService;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;
import java.util.Map;

@Controller
public class AdminController {
    private final AdminService adminService;

    public AdminController(AdminService adminService) {
        this.adminService = adminService;
    }

    @GetMapping("/admin")
    public String toTeam(Principal principal) {
        int teamId = adminService.getTeamId(userId(principal));
        return "redirect:/admin/" + teamId;
    }

    @GetMapping("/admin/{teamId}")
    public ResponseEntity<Resource> showTeam(@PathVariable("teamId") int teamId, Principal  principal) {
        adminService.checkTeam(userId(principal), teamId);

        Resource page = new ClassPathResource("private/admin.html");
        return ResponseEntity.ok().contentType(MediaType.parseMediaType("text/html;charset=UTF-8")).body(page);
    }

    @GetMapping("/admin/tickets")
    @ResponseBody
    public List<Map<String, Object>> getTickets(Principal principal) {
        return adminService.getTickets(userId(principal));
    }

    private int userId(Principal principal) {
        if(principal == null){
            throw new AccessDeniedException("로그인이 필요합니다.");
        }

        try{
            return Integer.parseInt(principal.getName());
        }

        catch(NumberFormatException e){
            throw new AccessDeniedException("(임시) 숫자로 로그인 하세요");
        }
    }

    @PatchMapping("/admin/tickets/{ticketId}/accept")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void accept(@PathVariable("ticketId") int ticketId, Principal principal){
        adminService.accept(userId(principal), ticketId);
    }

    @GetMapping("/admin/csrf")
    @ResponseBody
    public Map<String, String> csrf(@RequestAttribute("_csrf")CsrfToken csrf){
        return Map.of("headerName", csrf.getHeaderName(),
                "token",csrf.getToken());
    }
}
