package com.example.dacs.config;

import com.example.dacs.util.UserContext;
import org.springframework.stereotype.Component;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.*;
import java.io.IOException;

@Component
public class UserContextFilter extends HttpFilter {
    public static final String HEADER = "X-User";

    @Override
    protected void doFilter(HttpServletRequest req, HttpServletResponse res, FilterChain chain)
            throws IOException, ServletException {
        try {
            String user = req.getHeader(HEADER);
            if (user == null || user.isBlank()) {
                UserContext.clear();
            } else {
                UserContext.setCurrentUser(user.trim());
            }
            chain.doFilter(req, res);
        } finally {
            UserContext.clear();
        }
    }
}
