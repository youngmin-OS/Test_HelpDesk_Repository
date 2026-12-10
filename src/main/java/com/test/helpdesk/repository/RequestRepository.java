package com.test.helpdesk.repository;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;

@Repository
public class RequestRepository {
    private final JdbcTemplate jdbcTemplate;

    public RequestRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public void save(int userId, int teamId, String request, String userDept) {
        String sql = """
                insert into help (user_id, team_id, request, user_dept) values (?, ?, ?, ?)
                """;

        jdbcTemplate.update(sql, userId, teamId, request, userDept);
    }

    public List<Map<String, Object>> findByUserId(int userId) { // 유저별로 요청 리스트 저장하는 메소드
        String sql = """
                select h.id, h.request, t.name as teamName,
                case
                    when h.delete_time is not null
                then '삭제 됨'
                
                end as status, h.create_time as createTime
                from help h
                
                join teams t on h.team_id = t.id 
                where h.user_id = ?
                order by h.id      
                """;

        return jdbcTemplate.queryForList(sql, userId);
    }
}
