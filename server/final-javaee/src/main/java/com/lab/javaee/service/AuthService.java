package com.lab.javaee.service;

import com.lab.common.dto.LoginDTO;
import com.lab.common.dto.RegisterDTO;
import com.lab.common.entity.User;
import com.lab.common.vo.LoginVO;

public interface AuthService {

    LoginVO login(LoginDTO dto);

    void register(RegisterDTO dto);

    User currentUser();
}
