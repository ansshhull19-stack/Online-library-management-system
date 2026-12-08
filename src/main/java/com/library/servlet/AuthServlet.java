package com.library.servlet;

import com.library.exception.DuplicateRecordException;
import com.library.exception.ValidationException;
import com.library.model.User;
import com.library.service.AuthService;
import com.library.service.AuthServiceImpl;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

@WebServlet(name = "AuthServlet", urlPatterns = {"/login", "/register", "/logout"})
public class AuthServlet extends HttpServlet {

    private final AuthService authService = new AuthServiceImpl();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String servletPath = req.getServletPath();

        if ("/logout".equals(servletPath)) {
            handleLogout(req, resp);
            return;
        }

        HttpSession session = req.getSession(false);
        if (session != null && session.getAttribute("loggedUser") != null) {
            User logged = (User) session.getAttribute("loggedUser");
            resp.sendRedirect(req.getContextPath() + logged.getDashboardRoute());
            return;
        }

        if ("/register".equals(servletPath)) {
            req.getRequestDispatcher("/WEB-INF/views/register.jsp").forward(req, resp);
        } else {
            req.getRequestDispatcher("/WEB-INF/views/login.jsp").forward(req, resp);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String servletPath = req.getServletPath();

        if ("/login".equals(servletPath)) {
            handleLogin(req, resp);
        } else if ("/register".equals(servletPath)) {
            handleRegister(req, resp);
        } else if ("/logout".equals(servletPath)) {
            handleLogout(req, resp);
        }
    }

    private void handleLogin(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String username = req.getParameter("username");
        String password = req.getParameter("password");
        String redirect = req.getParameter("redirect");

        try {
            User user = authService.authenticate(username, password);
            if (user == null) {
                req.setAttribute("errorMessage", "Invalid username or password. Please try again.");
                req.setAttribute("username", username);
                req.getRequestDispatcher("/WEB-INF/views/login.jsp").forward(req, resp);
                return;
            }

            HttpSession oldSession = req.getSession(false);
            if (oldSession != null) {
                oldSession.invalidate();
            }
            HttpSession newSession = req.getSession(true);
            newSession.setAttribute("loggedUser", user);
            newSession.setMaxInactiveInterval(30 * 60);

            if (redirect != null && !redirect.trim().isEmpty() && redirect.startsWith("/") && !redirect.contains("://")) {
                resp.sendRedirect(req.getContextPath() + redirect);
            } else {
                resp.sendRedirect(req.getContextPath() + user.getDashboardRoute());
            }
        } catch (ValidationException e) {
            req.setAttribute("errorMessage", e.getMessage());
            req.setAttribute("username", username);
            req.getRequestDispatcher("/WEB-INF/views/login.jsp").forward(req, resp);
        }
    }

    private void handleRegister(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String fullName = req.getParameter("fullName");
        String username = req.getParameter("username");
        String email = req.getParameter("email");
        String phone = req.getParameter("phone");
        String password = req.getParameter("password");
        String confirmPassword = req.getParameter("confirmPassword");

        req.setAttribute("fullName", fullName);
        req.setAttribute("username", username);
        req.setAttribute("email", email);
        req.setAttribute("phone", phone);

        try {
            User newUser = authService.registerStudent(fullName, username, email, phone, password, confirmPassword);
            HttpSession session = req.getSession(true);
            session.setAttribute("loggedUser", newUser);
            session.setMaxInactiveInterval(30 * 60);
            resp.sendRedirect(req.getContextPath() + newUser.getDashboardRoute() + "?msg=" +
                    URLEncoder.encode("Welcome to LibraryHub, " + newUser.getFullName() + "! Your account is active.", StandardCharsets.UTF_8));
        } catch (ValidationException | DuplicateRecordException e) {
            req.setAttribute("errorMessage", e.getMessage());
            req.getRequestDispatcher("/WEB-INF/views/register.jsp").forward(req, resp);
        }
    }

    private void handleLogout(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        HttpSession session = req.getSession(false);
        if (session != null) {
            session.invalidate();
        }
        resp.sendRedirect(req.getContextPath() + "/login?msg=" +
                URLEncoder.encode("You have been logged out securely.", StandardCharsets.UTF_8));
    }
}
