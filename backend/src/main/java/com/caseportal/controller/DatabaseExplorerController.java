package com.caseportal.controller;

import com.caseportal.service.DatabaseExplorerService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@org.springframework.transaction.annotation.Transactional
@RestController
@RequestMapping("/api/admin/database")
@RequiredArgsConstructor
@PreAuthorize("hasRole('SUPER_ADMIN')")
public class DatabaseExplorerController {
    private final DatabaseExplorerService explorer;

    @GetMapping("/tables")
    public List<Map<String,Object>> tables() { return explorer.tables(); }

    @GetMapping("/{table}/rows")
    public Map<String,Object> rows(@PathVariable String table,
                                   @RequestParam(defaultValue = "0") int page,
                                   @RequestParam(defaultValue = "50") int size,
                                   @RequestParam(required = false) String search) {
        return explorer.rows(table, page, size, search);
    }
}
