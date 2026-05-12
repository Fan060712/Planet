package com.planetlive.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.planetlive.common.exception.BusinessException;
import com.planetlive.dto.LoginDTO;
import com.planetlive.dto.RegisterDTO;
import com.planetlive.dto.UserUpdateDTO;
import com.planetlive.entity.User;
import com.planetlive.mapper.UserMapper;
import com.planetlive.security.JwtTokenProvider;
import com.planetlive.security.LoginUser;
import com.planetlive.service.AuthService;
import com.planetlive.vo.TokenVO;
import com.planetlive.vo.UserVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider jwtTokenProvider;
    private final AuthenticationManager authenticationManager;

    @Override
    public TokenVO login(LoginDTO dto) {
        UsernamePasswordAuthenticationToken token =
                new UsernamePasswordAuthenticationToken(dto.getUsername(), dto.getPassword());
        Authentication auth = authenticationManager.authenticate(token);
        LoginUser lu = (LoginUser) auth.getPrincipal();
        String jwt = jwtTokenProvider.generateToken(lu.getUserId(), lu.getUsername());
        UserVO vo = BeanUtil.copyProperties(lu, UserVO.class);
        vo.setId(lu.getUserId());
        return new TokenVO(jwt, jwtTokenProvider.getExpirationTime() / 1000, vo);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void register(RegisterDTO dto) {
        if (!dto.getPassword().equals(dto.getConfirmPassword())) {
            throw new BusinessException("两次输入的密码不一致");
        }
        Long c = userMapper.selectCount(new LambdaQueryWrapper<User>().eq(User::getUsername, dto.getUsername()));
        if (c > 0) {
            throw new BusinessException("用户名已存在");
        }
        if (StrUtil.isNotBlank(dto.getEmail())) {
            c = userMapper.selectCount(new LambdaQueryWrapper<User>().eq(User::getEmail, dto.getEmail()));
            if (c > 0) {
                throw new BusinessException("邮箱已被注册");
            }
        }
        User u = new User();
        u.setUsername(dto.getUsername());
        u.setPassword(passwordEncoder.encode(dto.getPassword()));
        u.setNickname(StrUtil.isNotBlank(dto.getNickname()) ? dto.getNickname() : dto.getUsername());
        u.setEmail(dto.getEmail());
        u.setStatus(1);
        userMapper.insert(u);
        log.info("注册成功: {}", u.getUsername());
    }

    @Override
    public void logout() {
        SecurityContextHolder.clearContext();
    }

    @Override
    public UserVO getCurrentUser() {
        LoginUser lu = currentLoginUser();
        UserVO vo = BeanUtil.copyProperties(lu, UserVO.class);
        vo.setId(lu.getUserId());
        return vo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public UserVO updateCurrentUser(UserUpdateDTO dto) {
        LoginUser lu = currentLoginUser();
        User u = userMapper.selectById(lu.getUserId());
        if (u == null) {
            throw new BusinessException("用户不存在");
        }
        if (StrUtil.isNotBlank(dto.getNickname())) {
            u.setNickname(dto.getNickname());
        }
        if (StrUtil.isNotBlank(dto.getEmail())) {
            Long c = userMapper.selectCount(
                    new LambdaQueryWrapper<User>().eq(User::getEmail, dto.getEmail()).ne(User::getId, u.getId()));
            if (c > 0) {
                throw new BusinessException("邮箱已被使用");
            }
            u.setEmail(dto.getEmail());
        }
        if (StrUtil.isNotBlank(dto.getAvatar())) {
            u.setAvatar(dto.getAvatar());
        }
        userMapper.updateById(u);
        return getCurrentUser();
    }

    private LoginUser currentLoginUser() {
        Authentication a = SecurityContextHolder.getContext().getAuthentication();
        if (a == null || !(a.getPrincipal() instanceof LoginUser lu)) {
            throw new BusinessException("未登录");
        }
        return lu;
    }
}
