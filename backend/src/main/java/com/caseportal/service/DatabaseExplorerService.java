package com.caseportal.service;

import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.util.*;

/**
 * Safe, read-only database explorer for SUPER_ADMIN. It intentionally exposes
 * only approved application tables and never returns password hashes/secrets.
 */
@Service
@RequiredArgsConstructor
public class DatabaseExplorerService {
    private final JdbcTemplate jdbc;

    private static final List<String> TABLES = List.of(
            "app_user", "case_record", "case_comment", "case_document", "case_rnd_review", "case_action",
            "case_subflow", "case_approval", "sla_timer", "related_case", "delegation", "integration_transaction",
            "notification", "audit_log", "system_audit_log", "master_data_item", "system_setting", "case_record_aud"
    );

    public List<Map<String, Object>> tables() {
        List<Map<String, Object>> result = new ArrayList<>();

        for (String table : TABLES) {
            Long count = jdbc.queryForObject(
                    "select count(*) from " + table,
                    Long.class
            );

            Map<String, Object> row = new LinkedHashMap<>();
            row.put("name", table);
            row.put("count", count == null ? 0L : count);

            result.add(row);
        }

        return result;
    }

    public Map<String, Object> rows(String table, int page, int size, String search) {
        requireAllowed(table);
        int safePage = Math.max(0, page);
        int safeSize = Math.min(Math.max(1, size), 200);
        int offset = safePage * safeSize;

        long total = count(table, search);
        List<Map<String,Object>> rows;
        if ("app_user".equals(table)) {
            String where = search == null || search.isBlank() ? "" : " where cast(id as text) ilike ? or employee_id ilike ? or full_name ilike ? or email ilike ? or role ilike ?";
            Object[] args = search == null || search.isBlank() ? new Object[0] : new Object[]{term(search),term(search),term(search),term(search),term(search)};
            rows = jdbc.queryForList("select id, employee_id, full_name, email, role, active, created_date from app_user" + where + " order by id desc limit ? offset ?", append(args, safeSize, offset));
        } else if ("system_setting".equals(table)) {
            String where = search == null || search.isBlank() ? "" : " where category ilike ? or config_key ilike ? or description ilike ?";
            Object[] args = search == null || search.isBlank() ? new Object[0] : new Object[]{term(search),term(search),term(search)};
            rows = jdbc.queryForList("select id, category, config_key, config_value, secret, description from system_setting" + where + " order by id desc limit ? offset ?", append(args, safeSize, offset));
            rows.forEach(r -> { if (Boolean.TRUE.equals(r.get("secret"))) r.put("config_value", "[SECRET]"); });
        } else {
            String where = buildSearch(table, search);
            Object[] args = buildSearchArgs(table, search, safeSize, offset);
            rows = jdbc.queryForList("select * from " + table + where + " order by 1 desc limit ? offset ?", args);
        }

        Set<String> columns = new LinkedHashSet<>();
        rows.forEach(r -> columns.addAll(r.keySet()));
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("table", table);
        result.put("page", safePage);
        result.put("size", safeSize);
        result.put("total", total);
        result.put("columns", columns);
        result.put("rows", rows);
        return result;
    }

    private long count(String table, String search) {
        requireAllowed(table);
        String where = buildSearch(table, search);
        Object[] args = buildSearchOnlyArgs(table, search);
        Long count;
        if (args.length == 0) {
            count = jdbc.queryForObject("select count(*) from " + table + where, Long.class);
        } else {
            count = jdbc.queryForObject("select count(*) from " + table + where, Long.class, args);
        }
        return count == null ? 0L : count;
    }

    private String buildSearch(String table, String search) {
        if (search == null || search.isBlank()) return "";
        String p = " ilike ?";
        return switch (table) {
            case "app_user" -> " where cast(id as text)" + p + " or employee_id" + p + " or full_name" + p + " or email" + p + " or role" + p;
            case "system_setting" -> " where category" + p + " or config_key" + p + " or description" + p;
            case "case_record" -> " where cast(id as text)" + p + " or case_code" + p + " or title" + p + " or current_queue" + p + " or status" + p + " or category" + p;
            case "case_comment" -> " where cast(id as text)" + p + " or body" + p + " or visibility" + p;
            case "case_document" -> " where cast(id as text)" + p + " or file_name" + p + " or document_type" + p + " or scan_status" + p;
            default -> " where cast(row_to_json(" + table + ") as text) ilike ?";
        };
    }

    private Object[] buildSearchOnlyArgs(String table, String search) {
        if (search == null || search.isBlank()) return new Object[0];
        int n = switch (table) {
            case "app_user" -> 5;
            case "case_record" -> 6;
            case "case_comment", "system_setting" -> 3;
            case "case_document" -> 4;
            default -> 1;
        };
        Object[] args = new Object[n]; Arrays.fill(args, term(search)); return args;
    }

    private Object[] buildSearchArgs(String table, String search, int size, int offset) {
        Object[] base = buildSearchOnlyArgs(table, search);
        return append(base, size, offset);
    }

    private Object[] append(Object[] a, Object... values) {
        Object[] out = Arrays.copyOf(a, a.length + values.length);
        System.arraycopy(values, 0, out, a.length, values.length);
        return out;
    }

    private String term(String s) { return "%" + s.trim().replace("%", "\\%") + "%"; }

    private void requireAllowed(String table) {
        if (!TABLES.contains(table)) throw new IllegalArgumentException("Table is not available in the database explorer");
    }
}
