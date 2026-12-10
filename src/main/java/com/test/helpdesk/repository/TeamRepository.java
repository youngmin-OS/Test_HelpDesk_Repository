package com.test.helpdesk.repository;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;

@Repository
public class TeamRepository {
    private final JdbcTemplate jdbcTemplate;

    public TeamRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public List<Map<String, Object>> findAll(){//테이블에 있는 데이터를 전부 조회해서 목록으로 돌려주는 메소드
        String sql = """
                select id, name
                from teams
                order by id
                """;

        return jdbcTemplate.queryForList(sql);
    }
}
