package com.mybank.acount;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;

@SpringBootTest
class AcountApplicationTests {

  @Autowired private JdbcTemplate jdbcTemplate;

  @Test
  void contextLoads() {}

  @Test
  void datasourceConnectsAndExecutesQuery() {
    assertEquals(1, jdbcTemplate.queryForObject("SELECT 1", Integer.class));
  }
}
