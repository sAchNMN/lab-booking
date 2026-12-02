package com.lab.web.servlet;

import com.lab.common.entity.User;
import com.lab.web.dao.UserDao;
import com.lab.web.util.PasswordUtil;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;

/**
 * 登录 Servlet。
 * <p>
 * 生命周期考点：Tomcat 默认在第一次请求时创建实例并调用 init()，
 * 之后所有请求复用同一个实例（单例），所以不要在 Servlet 里放可变成员变量。
 * 本例中的 userDao 是无状态的，因此可以安全地作为成员存在。
 */
@WebServlet(name = "loginServlet", urlPatterns = "/login")
public class LoginServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private final UserDao userDao = new UserDao();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        HttpSession session = req.getSession(false);
        if (session != null && session.getAttribute("loginUser") != null) {
            resp.sendRedirect(req.getContextPath() + "/device/list");
            return;
        }
        req.getRequestDispatcher("/WEB-INF/views/login.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String username = req.getParameter("username");
        String password = req.getParameter("password");

        if (username == null || username.isBlank() || password == null || password.isBlank()) {
            req.setAttribute("error", "请输入用户名和密码");
            req.getRequestDispatcher("/WEB-INF/views/login.jsp").forward(req, resp);
            return;
        }

        User user = userDao.findByUsername(username.trim());
        if (user == null || !PasswordUtil.matches(password, user.getPassword())) {
            req.setAttribute("error", "用户名或密码错误");
            req.setAttribute("username", username);
            req.getRequestDispatcher("/WEB-INF/views/login.jsp").forward(req, resp);
            return;
        }
        if (user.getStatus() != null && user.getStatus() == 0) {
            req.setAttribute("error", "该账号已被禁用");
            req.getRequestDispatcher("/WEB-INF/views/login.jsp").forward(req, resp);
            return;
        }

        // 登录成功：写入 Session，并重置 sessionId 防止会话固定攻击
        HttpSession old = req.getSession(false);
        if (old != null) {
            old.invalidate();
        }
        HttpSession session = req.getSession(true);
        user.setPassword(null);
        session.setAttribute("loginUser", user);

        resp.sendRedirect(req.getContextPath() + "/device/list");
    }
}
