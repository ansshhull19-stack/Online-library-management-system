package com.library.filter;

import com.library.model.User;
import jakarta.servlet.*;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

/**
 * Security filter for authentication and role-based authorization.
 * Protects admin routes (/admin, /admin/*) and authenticated student routes
 * (/dashboard, /loans, /borrow, /issue-request, /return).
 */
@WebFilter(filterName = "AuthFilter", urlPatterns = {"/*"})
public class AuthFilter implements Filter {

    @Override
    public void init(FilterConfig filterConfig) throws ServletException {
    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse resp = (HttpServletResponse) response;

        req.setCharacterEncoding("UTF-8");
        resp.setCharacterEncoding("UTF-8");

        String contextPath = req.getContextPath();
        String path = req.getRequestURI().substring(contextPath.length());

        // Allow static assets
        if (path.startsWith("/assets/") || path.startsWith("/css/") || path.startsWith("/js/") ||
            path.endsWith(".css") || path.endsWith(".js") || path.endsWith(".png") || path.endsWith(".jpg")) {
            chain.doFilter(request, response);
            return;
        }

        HttpSession session = req.getSession(false);
        User loggedUser = (session != null) ? (User) session.getAttribute("loggedUser") : null;
        boolean isJsonRequest = "json".equalsIgnoreCase(req.getParameter("format")) ||
                                "XMLHttpRequest".equalsIgnoreCase(req.getHeader("X-Requested-With"));

        // 1. Role-based authorization for Admin routes
        if (path.equals("/admin") || path.startsWith("/admin/")) {
            if (loggedUser == null) {
                if (isJsonRequest) {
                    resp.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                    resp.setContentType("application/json");
                    resp.getWriter().write("{\"success\":false,\"message\":\"Authentication required\"}");
                    return;
                }
                String target = URLEncoder.encode(path + (req.getQueryString() != null ? "?" + req.getQueryString() : ""), StandardCharsets.UTF_8);
                resp.sendRedirect(contextPath + "/login?error=login_required&redirect=" + target);
                return;
            }

            if (!loggedUser.isAdmin()) {
                if (isJsonRequest) {
                    resp.setStatus(HttpServletResponse.SC_FORBIDDEN);
                    resp.setContentType("application/json");
                    resp.getWriter().write("{\"success\":false,\"message\":\"Administrator role required\"}");
                    return;
                }
                resp.sendRedirect(contextPath + "/dashboard?error=1&msg=" +
                        URLEncoder.encode("Access denied: Administrator privileges are required.", StandardCharsets.UTF_8));
                return;
            }
        }

        // 2. Authentication check for protected member actions
        if (path.equals("/dashboard") || path.equals("/loans") || path.equals("/borrow") ||
            path.equals("/issue-request") || path.equals("/return")) {
            if (loggedUser == null) {
                if (isJsonRequest) {
                    resp.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                    resp.setContentType("application/json");
                    resp.getWriter().write("{\"success\":false,\"message\":\"Please sign in first\"}");
                    return;
                }
                String target = URLEncoder.encode(path + (req.getQueryString() != null ? "?" + req.getQueryString() : ""), StandardCharsets.UTF_8);
                resp.sendRedirect(contextPath + "/login?error=login_required&redirect=" + target);
                return;
            }
        }

        chain.doFilter(request, response);
    }

    @Override
    public void destroy() {
    }
}
