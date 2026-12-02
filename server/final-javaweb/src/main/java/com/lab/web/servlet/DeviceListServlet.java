package com.lab.web.servlet;

import com.lab.common.entity.Device;
import com.lab.web.dao.DeviceDao;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;

/**
 * 设备列表 Servlet：查询 + 转发到 JSP 渲染。
 * 这里体现典型的 MVC：Servlet 做控制器（取数据），JSP 只做视图。
 */
@WebServlet(name = "deviceListServlet", urlPatterns = "/device/list")
public class DeviceListServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private final DeviceDao deviceDao = new DeviceDao();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String keyword = req.getParameter("keyword");
        List<Device> devices = deviceDao.findAll(keyword);

        req.setAttribute("devices", devices);
        req.setAttribute("keyword", keyword == null ? "" : keyword);
        req.getRequestDispatcher("/WEB-INF/views/device-list.jsp").forward(req, resp);
    }
}
