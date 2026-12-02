package com.lab.javaee.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.lab.common.constant.RoleConst;
import com.lab.common.dto.LoginDTO;
import com.lab.common.dto.RegisterDTO;
import com.lab.common.entity.User;
import com.lab.common.exception.BusinessException;
import com.lab.common.vo.LoginVO;
import com.lab.javaee.mapper.UserMapper;
import com.lab.javaee.security.JwtUtil;
import com.lab.javaee.security.UserContext;
import com.lab.javaee.service.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final UserMapper userMapper;
    private final JwtUtil jwtUtil;
    private final BCryptPasswordEncoder passwordEncoder;

    @Override
    public LoginVO login(LoginDTO dto) {
        if (dto.getUsername() == null || dto.getUsername().isBlank()) {
            throw new BusinessException("请输入用户名");
        }
        if (dto.getPassword() == null || dto.getPassword().isBlank()) {
            throw new BusinessException("请输入密码");
        }

        User user = userMapper.selectOne(new LambdaQueryWrapper<User>()
                .eq(User::getUsername, dto.getUsername().trim()));

        // 统一提示"用户名或密码错误"，避免暴露账号是否存在
        if (user == null || !passwordEncoder.matches(dto.getPassword(), user.getPassword())) {
            throw new BusinessException("用户名或密码错误");
        }
        if (user.getStatus() != null && user.getStatus() == 0) {
            throw new BusinessException("该账号已被禁用，请联系管理员");
        }

        LoginVO vo = new LoginVO();
        vo.setToken(jwtUtil.generate(user));
        vo.setId(user.getId());
        vo.setUsername(user.getUsername());
        vo.setRealName(user.getRealName());
        vo.setRole(user.getRole());
        vo.setRoleName(RoleConst.isAdmin(user.getRole()) ? "管理员" : "学生");
        vo.setStudentNo(user.getStudentNo());
        return vo;
    }

    @Override
    public void register(RegisterDTO dto) {
        if (dto.getUsername() == null || dto.getUsername().trim().length() < 3) {
            throw new BusinessException("用户名至少 3 个字符");
        }
        if (dto.getPassword() == null || dto.getPassword().length() < 6) {
            throw new BusinessException("密码至少 6 位");
        }
        Long count = userMapper.selectCount(new LambdaQueryWrapper<User>()
                .eq(User::getUsername, dto.getUsername().trim()));
        if (count != null && count > 0) {
            throw new BusinessException("用户名已存在");
        }

        User user = new User();
        user.setUsername(dto.getUsername().trim());
        user.setPassword(passwordEncoder.encode(dto.getPassword()));
        user.setRealName(dto.getRealName() == null ? dto.getUsername() : dto.getRealName());
        user.setPhone(dto.getPhone());
        user.setStudentNo(dto.getStudentNo());
        // 注册一律为学生，管理员只能由数据库或后台指定
        user.setRole(RoleConst.STUDENT);
        user.setStatus(1);
        user.setCreateTime(LocalDateTime.now());
        userMapper.insert(user);
    }

    @Override
    public User currentUser() {
        User user = userMapper.selectById(UserContext.userId());
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        return user;
    }
}
