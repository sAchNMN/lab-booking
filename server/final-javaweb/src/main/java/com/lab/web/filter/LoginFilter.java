package com.lab.web.filter;

import com.lab.common.entity.User;

import javax.servlet.Filter;
import javax.servlet.FilterChain;
import javax.servlet.FilterConfig;
import javax.servlet.ServletException;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.util.Set;

/**
 * 登录拦截过滤器。
 * <p>
 * 对比 Spring Boot 版的 JwtInterceptor：
 * 这里是「有状态」方案，登录信息存在 HttpSession（服务端内存 + JSESSIONID Cookie）；
 * 那边是「无状态」方案，登录信息放在 JWT 里由客户端携带。
 * 答辩被问到"为什么换方案"时，这就是最好的回答。
 */
public class LoginFilter implements Filter {

    /** 无需登录即可访问的路径 */
    private static final Set<String> WHITE_LIST = Set.of("/login", "/css/", "/js/", "/images/");

    @Override
    public void init(FilterConfig filterConfig) {
    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse resp = (HttpServletResponse) response;

        String uri = req.getRequestURI();
        String contextPath = req.getContextPath();
        String path = uri.substring(contextPath.length());

        if (isWhiteListed(path)) {
            chain.doFilter(request, response);
            return;
        }

        HttpSession session = req.getSession(false);
        User loginUser = session == null ? null : (User) session.getAttribute("loginUser");

        if (loginUser == null) {
            // 注意：不能直接 forward 到登录页，否则地址栏还是原地址，刷新会重复提交
            resp.sendRedirect(contextPath + "/login");
            return;
        }

        chain.doFilter(request, response);
    }

    private boolean isWhiteListed(String path) {
        if (path.equals("/") || path.isEmpty()) {
            return true;
        }
        for (String prefix : WHITE_LIST) {
            if (path.equals(prefix) || path.startsWith(prefix)) {
                return true;
            }
        }
        return false;
    }

    @Override
    public void destroy() {
    }
}
