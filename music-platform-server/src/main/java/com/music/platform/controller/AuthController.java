package com.music.platform.controller;

import com.music.platform.common.result.R;
import com.music.platform.common.utils.UserContext;
import com.music.platform.dto.LoginDTO;
import com.music.platform.dto.RegisterDTO;
import com.music.platform.service.UserService;
import com.music.platform.vo.LoginVO;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final UserService userService;

    @PostMapping("/register")
    public R<LoginVO> register(@RequestBody RegisterDTO dto) {
        return R.ok(userService.register(dto));
    }

    @PostMapping("/login")
    public R<LoginVO> login(@RequestBody LoginDTO dto) {
        return R.ok(userService.login(dto));
    }

    @PostMapping("/logout")
    public R<Void> logout() {
        return R.ok();
    }

    @PostMapping("/refresh")
    public R<String> refreshToken(@RequestBody String refreshToken) {
        String token = refreshToken;
        if (token.startsWith("\"") && token.endsWith("\"")) {
            token = token.substring(1, token.length() - 1);
        }
        return R.ok(userService.refreshToken(token));
    }
}
