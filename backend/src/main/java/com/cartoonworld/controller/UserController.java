package com.cartoonworld.controller;

import com.cartoonworld.common.Result;
import com.cartoonworld.dto.UserSummaryResponse;
import com.cartoonworld.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/users")
@CrossOrigin
public class UserController {

    @Autowired
    private UserService userService;

    @GetMapping("/admins")
    public Result<List<UserSummaryResponse>> getAdmins() {
        return Result.success(userService.getUsersByRole("ADMIN"));
    }

    @GetMapping("/regulars")
    public Result<List<UserSummaryResponse>> getRegularUsers() {
        return Result.success(userService.getUsersByRole("USER"));
    }
}


