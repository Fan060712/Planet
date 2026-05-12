package com.planetlive.service;

import com.planetlive.dto.LoginDTO;
import com.planetlive.dto.RegisterDTO;
import com.planetlive.dto.UserUpdateDTO;
import com.planetlive.vo.TokenVO;
import com.planetlive.vo.UserVO;

public interface AuthService {
    TokenVO login(LoginDTO dto);

    void register(RegisterDTO dto);

    void logout();

    UserVO getCurrentUser();

    UserVO updateCurrentUser(UserUpdateDTO dto);
}
