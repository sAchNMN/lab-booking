package com.lab.javaee.security;

/**
 * 当前请求的登录用户上下文。
 * <p>
 * 面试/答辩常问：ThreadLocal 会不会内存泄漏？
 * 答：Tomcat 线程池复用线程，必须在 afterCompletion 里 remove()，
 * 否则上一个请求的用户信息会串到下一个请求。
 */
public final class UserContext {

    private static final ThreadLocal<LoginUser> HOLDER = new ThreadLocal<>();

    private UserContext() {
    }

    public static void set(LoginUser user) {
        HOLDER.set(user);
    }

    public static LoginUser get() {
        return HOLDER.get();
    }

    public static LoginUser require() {
        LoginUser user = HOLDER.get();
        if (user == null) {
            throw new IllegalStateException("未登录");
        }
        return user;
    }

    public static Long userId() {
        return require().getId();
    }

    public static boolean isAdmin() {
        LoginUser user = HOLDER.get();
        return user != null && user.getRole() != null && user.getRole() == 1;
    }

    public static void clear() {
        HOLDER.remove();
    }
}
