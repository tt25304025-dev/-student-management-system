package com.thushan.studentmanagement.filter;

import com.thushan.studentmanagement.model.User;
import com.thushan.studentmanagement.util.AppUtil;
import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.FilterConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.Set;

/**
 * Role check for STAFF users. Admin-only pages are listed below.
 */
public class AuthorizationFilter implements Filter {

    // paths that only ADMIN can open
    private static final Set<String> ADMIN_ONLY_PATHS = Set.of(
            "/students/delete",
            "/teachers",
            "/teachers/add",
            "/teachers/edit",
            "/teachers/delete",
            "/teachers/view",
            "/courses/add",
            "/courses/edit",
            "/courses/delete",
            "/enrollments",
            "/enrollments/add",
            "/enrollments/edit",
            "/enrollments/delete",
            "/enrollments/view",
            "/results/delete",
            "/reports"
    );

    @Override
    public void init(FilterConfig filterConfig) {
    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest httpRequest = (HttpServletRequest) request;
        HttpServletResponse httpResponse = (HttpServletResponse) response;
        String path = httpRequest.getRequestURI().substring(httpRequest.getContextPath().length());

        User user = AppUtil.getLoggedUser(httpRequest);
        if (user != null && user.isStaff() && isAdminOnly(path, httpRequest.getMethod())) {
            httpResponse.sendRedirect(httpRequest.getContextPath() + "/access-denied");
            return;
        }

        chain.doFilter(request, response);
    }

    private boolean isAdminOnly(String path, String method) {
        if (ADMIN_ONLY_PATHS.contains(path)) {
            return true;
        }
        // staff can view courses, but should not POST to /courses
        return "/courses".equals(path) && "POST".equalsIgnoreCase(method);
    }

    @Override
    public void destroy() {
    }
}
