package com.caseportal.config;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import java.io.IOException;

/** Bounded write traffic for the public shared showcase; private portal is unaffected. */
@Component
public class RecruiterWriteLimit extends OncePerRequestFilter {
    @Value("${app.recruiter-access:false}") private boolean enabled;
    private long window;
    private int writes;
    private synchronized boolean allow() {
        long minute=System.currentTimeMillis()/60000;
        if (minute!=window) {window=minute;writes=0;}
        return ++writes<=120;
    }
    @Override protected void doFilterInternal(HttpServletRequest req,HttpServletResponse res,FilterChain chain) throws ServletException,IOException {
        if(enabled && req.getRequestURI().startsWith("/api/") && !"GET".equals(req.getMethod()) && !"HEAD".equals(req.getMethod()) && !"OPTIONS".equals(req.getMethod()) && !allow()) {
            res.setStatus(429);res.setContentType("application/json");res.getWriter().write("{\"message\":\"Shared showcase busy. Please retry in a minute.\"}");return;
        }
        chain.doFilter(req,res);
    }
}
