package com.test.helpdesk.repository;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class UserRepository {
    private final JdbcTemplate jdbcTemplate;

    public UserRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public Integer findTeamId(int userId){
        String sql = """
                SELECT team_id
                FROM users
                WHERE id = ?
        """;

        return jdbcTemplate.query(
                sql,
                rows -> rows.next() ? rows.getObject("team_id", Integer.class) : null,
                userId
        );
    }
}
