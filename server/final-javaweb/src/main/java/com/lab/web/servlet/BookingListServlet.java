package com.lab.web.servlet;

import com.lab.common.constant.RoleConst;
import com.lab.common.entity.Booking;
import com.lab.common.entity.User;
import com.lab.web.dao.BookingDao;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.util.List;

/**
 * 预约列表 Servlet：管理员看全部，学生只看自己。
 */
@WebServlet(name = "bookingListServlet", urlPatterns = "/booking/list")
public class BookingListServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private final BookingDao bookingDao = new BookingDao();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        HttpSession session = req.getSession();
        User loginUser = (User) session.getAttribute("loginUser");

        List<Booking> bookings = RoleConst.isAdmin(loginUser.getRole())
                ? bookingDao.findAll()
                : bookingDao.findByUserId(loginUser.getId());

        req.setAttribute("bookings", bookings);
        req.getRequestDispatcher("/WEB-INF/views/booking-list.jsp").forward(req, resp);
    }
}
