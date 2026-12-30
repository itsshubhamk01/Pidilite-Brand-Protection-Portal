package com.caseportal.config;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/** Serve React browser routes on the same HTTPS origin as the API. */
@Controller
public class PortalFrontendController {
    @GetMapping({"/login", "/dashboard", "/profile", "/cases", "/cases/new",
        "/cases/{id}", "/notifications", "/reports", "/assistant", "/admin/{page}"})
    public String frontend() {
        return "forward:/index.html";
    }
}
