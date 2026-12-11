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
                            else h.status
                       end as status,
                       h.create_time as createTime
                       from help h 
                join teams t on t.id = h.team_id
                where h.user_id = ?
                order by h.id
                """;

        return jdbcTemplate.queryForList(sql, userId);
    }

    public List<Map<String, Object>> findByTeamId(int teamId) {
        String sql = """
            select h.id, h.request, h.status,
                   u.name as requester, h.user_dept as dept,
                   h.create_time as createTime,
                   m.name as manager,
                   h.accept_time as acceptTime,
                   h.complete_note as note,
                   h.complete_time as completeTime
            from help h
                
            join users u on u.id = h.user_id
            left join users m on m.id = h.manager_id
            where h.team_id = ?
              and h.delete_time is null
            order by h.id
            """;
        return jdbcTemplate.queryForList(sql, teamId);
    }

    public int accept(int ticketId, int teamId, int userId){
        String sql = """
                update help
                set manager_id = ?, accept_time = now(), status = '진행 중'   -- accept_time도 같이 기록
                where id = ?
                and team_id = ?
                and status = '접수'
                and manager_id is null
                and delete_time is null
                """;
        return jdbcTemplate.update(sql, userId, ticketId, teamId);
    }
}
