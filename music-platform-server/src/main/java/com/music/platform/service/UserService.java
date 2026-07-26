package com.music.platform.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.music.platform.common.result.PageResult;
import com.music.platform.dto.LoginDTO;
import com.music.platform.dto.RegisterDTO;
import com.music.platform.dto.UserUpdateDTO;
import com.music.platform.entity.User;
import com.music.platform.vo.LoginVO;
import com.music.platform.vo.UserVO;

public interface UserService extends IService<User> {
    LoginVO register(RegisterDTO dto);
    LoginVO login(LoginDTO dto);
    String refreshToken(String refreshToken);
    UserVO getUserVO(Long id);
    UserVO updateProfile(UserUpdateDTO dto);
    String uploadAvatar(byte[] fileData, String originalFilename);
    PageResult<UserVO> getUserList(int pageNum, int pageSize, String keyword);
    void updateUserStatus(Long userId, Integer status);
}
