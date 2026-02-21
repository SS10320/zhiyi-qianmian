package com.zhiyiqianmian.translation.controller;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 数据库测试控制器
 * 用于验证数据库连接和表是否存在
 */
@Slf4j
@RestController
@RequestMapping("/api/translation/test")
public class DatabaseTestController {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    /**
     * 测试数据库连接和表是否存在
     */
    @GetMapping("/database")
    public ResponseEntity<Map<String, Object>> testDatabase() {
        Map<String, Object> result = new HashMap<>();
        
        try {
            // 1. 测试数据库连接
            String currentDb = jdbcTemplate.queryForObject("SELECT DATABASE()", String.class);
            result.put("currentDatabase", currentDb);
            result.put("connectionStatus", "success");
            
            // 2. 检查表是否存在
            String checkTableSql = "SELECT COUNT(*) FROM information_schema.TABLES " +
                    "WHERE TABLE_SCHEMA = ? AND TABLE_NAME = 'brand_registration'";
            Integer tableExists = jdbcTemplate.queryForObject(checkTableSql, Integer.class, currentDb);
            result.put("tableExists", tableExists > 0);
            
            // 3. 列出当前数据库中的所有表
            List<String> allTables = jdbcTemplate.queryForList(
                "SELECT TABLE_NAME FROM information_schema.TABLES WHERE TABLE_SCHEMA = ?", 
                String.class, currentDb);
            result.put("allTables", allTables);
            
            // 4. 尝试直接查询表（如果表存在但 information_schema 查询失败）
            try {
                jdbcTemplate.queryForObject("SELECT COUNT(*) FROM brand_registration WHERE 1=0", Integer.class);
                result.put("tableAccessible", true);
            } catch (Exception e) {
                result.put("tableAccessible", false);
                result.put("tableAccessError", e.getMessage());
            }
            
            // 3. 如果表存在，获取表结构信息
            if (tableExists > 0) {
                String descSql = "SELECT COLUMN_NAME, DATA_TYPE, IS_NULLABLE, COLUMN_DEFAULT " +
                        "FROM information_schema.COLUMNS " +
                        "WHERE TABLE_SCHEMA = ? AND TABLE_NAME = 'brand_registration' " +
                        "ORDER BY ORDINAL_POSITION";
                List<Map<String, Object>> columns = jdbcTemplate.queryForList(descSql, currentDb);
                result.put("tableColumns", columns);
                result.put("columnCount", columns.size());
            }
            
            // 4. 获取数据库 URL（从配置中）
            result.put("message", "数据库连接测试成功");
            
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            log.error("数据库连接测试失败", e);
            result.put("connectionStatus", "failed");
            result.put("error", e.getMessage());
            result.put("errorClass", e.getClass().getName());
            return ResponseEntity.status(500).body(result);
        }
    }
}
