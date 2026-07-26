package com.music.platform.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.music.platform.common.exception.BusinessException;
import com.music.platform.common.result.PageResult;
import com.music.platform.common.utils.JwtUtil;
import com.music.platform.common.utils.UserContext;
import com.music.platform.config.UploadConfig;
import com.music.platform.dto.LoginDTO;
import com.music.platform.dto.RegisterDTO;
import com.music.platform.dto.UserUpdateDTO;
import com.music.platform.entity.User;
import com.music.platform.mapper.UserMapper;
import com.music.platform.service.UserService;
import com.music.platform.vo.LoginVO;
import com.music.platform.vo.UserVO;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements UserService {

    private final JwtUtil jwtUtil;
    private final UploadConfig uploadConfig;

    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    @Override
    public LoginVO register(RegisterDTO dto) {
        long count = count(new LambdaQueryWrapper<User>().eq(User::getUsername, dto.getUsername()));
        if (count > 0) {
            throw new BusinessException("Username already exists");
        }
        User user = new User();
        user.setUsername(dto.getUsername());
        user.setPassword(passwordEncoder.encode(dto.getPassword()));
        user.setNickname(dto.getNickname());
        user.setRole(0);
        user.setStatus(1);
        save(user);
        return buildLoginVO(user);
    }

    @Override
    public LoginVO login(LoginDTO dto) {
        User user = getOne(new LambdaQueryWrapper<User>().eq(User::getUsername, dto.getUsername()));
        if (user == null || !passwordEncoder.matches(dto.getPassword(), user.getPassword())) {
            throw new BusinessException("Invalid username or password");
        }
        if (user.getStatus() == 0) {
            throw new BusinessException("Account has been disabled");
        }
        return buildLoginVO(user);
    }

    @Override
    public String refreshToken(String refreshToken) {
        if (!jwtUtil.validateToken(refreshToken)) {
            throw new BusinessException(401, "Refresh Token invalid or expired");
        }
        var claims = jwtUtil.parseToken(refreshToken);
        String type = claims.get("type", String.class);
        if (!"refresh".equals(type)) {
            throw new BusinessException(401, "Invalid token type");
        }
        Long userId = claims.get("userId", Long.class);
        User user = getById(userId);
        if (user == null || user.getStatus() == 0) {
            throw new BusinessException(401, "User not found or disabled");
        }
        return jwtUtil.generateAccessToken(user.getId(), user.getUsername(), user.getRole());
    }

    @Override
    public UserVO getUserVO(Long id) {
        User user = getById(id);
        if (user == null) {
            throw new BusinessException("User not found");
        }
        return toUserVO(user);
    }

    @Override
    public UserVO updateProfile(UserUpdateDTO dto) {
        Long userId = UserContext.getCurrentUserId();
        User user = getById(userId);
        if (dto.getNickname() != null) user.setNickname(dto.getNickname());
        if (dto.getBio() != null) user.setBio(dto.getBio());
        updateById(user);
        return toUserVO(user);
    }

    @Override
    public String uploadAvatar(byte[] fileData, String originalFilename) {
        Long userId = UserContext.getCurrentUserId();
        String ext = originalFilename.substring(originalFilename.lastIndexOf("."));
        String fileName = userId + "_" + System.currentTimeMillis() + ext;
        String basePath = uploadConfig.getLocalStoragePath();
        java.nio.file.Path dirPath = java.nio.file.Paths.get(basePath, "avatars");
        try {
            if (!java.nio.file.Files.exists(dirPath)) {
                java.nio.file.Files.createDirectories(dirPath);
            }
            java.nio.file.Path filePath = dirPath.resolve(fileName);
            java.nio.file.Files.write(filePath, fileData);
        } catch (java.io.IOException e) {
            throw new BusinessException("Failed to save avatar");
        }
        String url = "/api/uploads/avatars/" + fileName;
        User user = getById(userId);
        user.setAvatar(url);
        updateById(user);
        return url;
    }

    @Override
    public PageResult<UserVO> getUserList(int pageNum, int pageSize, String keyword) {
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        if (keyword != null && !keyword.isEmpty()) {
            wrapper.like(User::getUsername, keyword).or().like(User::getNickname, keyword);
        }
        wrapper.orderByDesc(User::getCreatedAt);
        var page = page(new com.baomidou.mybatisplus.extension.plugins.pagination.Page<>(pageNum, pageSize), wrapper);
        List<UserVO> list = page.getRecords().stream().map(this::toUserVO).collect(Collectors.toList());
        return new PageResult<>(page.getTotal(), pageNum, pageSize, list);
    }

    @Override
    public void updateUserStatus(Long userId, Integer status) {
        User user = getById(userId);
        if (user == null) throw new BusinessException("User not found");
        user.setStatus(status);
        updateById(user);
    }

    private LoginVO buildLoginVO(User user) {
        LoginVO vo = new LoginVO();
        vo.setId(user.getId());
        vo.setUsername(user.getUsername());
        vo.setNickname(user.getNickname());
        vo.setAvatar(user.getAvatar());
        vo.setRole(user.getRole());
        vo.setAccessToken(jwtUtil.generateAccessToken(user.getId(), user.getUsername(), user.getRole()));
        vo.setRefreshToken(jwtUtil.generateRefreshToken(user.getId()));
        return vo;
    }

    private UserVO toUserVO(User user) {
        UserVO vo = new UserVO();
        vo.setId(user.getId());
        vo.setUsername(user.getUsername());
        vo.setNickname(user.getNickname());
        vo.setAvatar(user.getAvatar());
        vo.setBio(user.getBio());
        vo.setRole(user.getRole());
        vo.setCreatedAt(user.getCreatedAt());
        return vo;
    }
}
