package com.health.auth.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.health.auth.mapper.UserMapper;
import com.health.auth.service.AuthService;
import com.health.common.constant.RedisConstant;
import com.health.common.dto.LoginDTO;
import com.health.common.dto.LoginResult;
import com.health.common.dto.RegisterDTO;
import com.health.common.dto.UserInfoDTO;
import com.health.common.entity.User;
import com.health.common.exception.BusinessException;
import com.health.common.utils.JwtUtil;
import com.health.common.utils.RedisUtil;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.concurrent.TimeUnit;

@Service
public class AuthServiceImpl implements AuthService {

    private static final Logger log = LoggerFactory.getLogger(AuthServiceImpl.class);

    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    private final RedisUtil redisUtil;

    public AuthServiceImpl(UserMapper userMapper, PasswordEncoder passwordEncoder,
                          JwtUtil jwtUtil, RedisUtil redisUtil) {
        this.userMapper = userMapper;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtil = jwtUtil;
        this.redisUtil = redisUtil;
    }

    @Override
    public LoginResult login(LoginDTO loginDTO) {
        String cacheKey = RedisConstant.USER_PREFIX + loginDTO.getUsername();
        User user = redisUtil.get(cacheKey, User.class);

        if (user == null) {
            user = userMapper.selectOne(new LambdaQueryWrapper<User>()
                    .eq(User::getUsername, loginDTO.getUsername()));
            if (user != null) {
                redisUtil.set(cacheKey, user, RedisConstant.DEFAULT_EXPIRE_MINUTES, TimeUnit.MINUTES);
            }
        }

        if (user == null) throw new BusinessException("用户名或密码错误");
        if (user.getStatus() == 0) throw new BusinessException("账号已被禁用");
        if (!passwordEncoder.matches(loginDTO.getPassword(), user.getPassword()))
            throw new BusinessException("用户名或密码错误");

        String token = jwtUtil.generateToken(user.getId(), user.getUsername());
        redisUtil.set(RedisConstant.TOKEN_PREFIX + user.getId(), token,
                RedisConstant.TOKEN_EXPIRE_MINUTES, TimeUnit.MINUTES);

        LoginResult result = new LoginResult();
        result.setToken(token);
        result.setUserId(user.getId());
        result.setUsername(user.getUsername());
        result.setRealName(user.getRealName());
        result.setAvatar(user.getAvatar());
        return result;
    }

    @Override
    public void register(RegisterDTO registerDTO) {
        Long count = userMapper.selectCount(new LambdaQueryWrapper<User>()
                .eq(User::getUsername, registerDTO.getUsername()));
        if (count > 0) throw new BusinessException("用户名已存在");

        User user = new User();
        user.setUsername(registerDTO.getUsername());
        user.setPassword(passwordEncoder.encode(registerDTO.getPassword()));
        user.setRealName(registerDTO.getRealName());
        user.setPhone(registerDTO.getPhone());
        user.setEmail(registerDTO.getEmail());
        user.setStatus(1);
        userMapper.insert(user);
        log.info("用户注册成功: {}", user.getUsername());
    }

    @Override
    public void logout(String token) {
        if (token != null && jwtUtil.validateToken(token)) {
            Long userId = jwtUtil.getUserIdFromToken(token);
            redisUtil.delete(RedisConstant.TOKEN_PREFIX + userId);
            log.info("用户退出登录: {}", userId);
        }
    }

    @Override
    public UserInfoDTO getUserInfo(Long userId) {
        String cacheKey = RedisConstant.USER_PREFIX + "id:" + userId;
        User user = redisUtil.get(cacheKey, User.class);
        if (user == null) {
            user = userMapper.selectById(userId);
            if (user != null) redisUtil.set(cacheKey, user, RedisConstant.DEFAULT_EXPIRE_MINUTES, TimeUnit.MINUTES);
        }
        if (user == null) throw new BusinessException("用户不存在");

        UserInfoDTO dto = new UserInfoDTO();
        dto.setId(user.getId());
        dto.setUsername(user.getUsername());
        dto.setRealName(user.getRealName());
        dto.setPhone(user.getPhone());
        dto.setEmail(user.getEmail());
        dto.setAvatar(user.getAvatar());
        return dto;
    }

    @Override
    public String refreshToken(String oldToken) {
        if (!jwtUtil.validateToken(oldToken))
            throw new BusinessException(401, "Token已过期，请重新登录");
        Long userId = jwtUtil.getUserIdFromToken(oldToken);
        User user = userMapper.selectById(userId);
        if (user == null) throw new BusinessException("用户不存在");
        String newToken = jwtUtil.generateToken(user.getId(), user.getUsername());
        redisUtil.set(RedisConstant.TOKEN_PREFIX + userId, newToken,
                RedisConstant.TOKEN_EXPIRE_MINUTES, TimeUnit.MINUTES);
        return newToken;
    }
}
