package com.oldfriends.Controller;

import com.oldfriends.Dto.Result;
import com.oldfriends.Entity.User;
import com.oldfriends.Repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/user")
@CrossOrigin(origins = "*")
@RequiredArgsConstructor
public class UserController {

    private final UserRepository userRepository;

    // 获取所有用户（测试用）
    @GetMapping("/list")
    public Result<List<User>> getUserList() {
        try {
            List<User> users = userRepository.findAll();
            return Result.success(users);
        } catch (Exception e) {
            return Result.error("获取用户列表失败: " + e.getMessage());
        }
    }

    // 根据ID获取用户
    @GetMapping("/get")
    public Result<User> getUserById(@RequestParam Long id) {
        try {
            User user = userRepository.findById(id).orElse(null);
            if (user == null) {
                return Result.error("用户不存在");
            }
            return Result.success(user);
        } catch (Exception e) {
            return Result.error("获取用户失败: " + e.getMessage());
        }
    }

    // 根据手机号获取用户
    @GetMapping("/find-by-phone")
    public Result<User> getUserByPhone(@RequestParam String phone) {
        try {
            User user = userRepository.findByPhone(phone).orElse(null);
            if (user == null) {
                return Result.error("用户不存在");
            }
            return Result.success(user);
        } catch (Exception e) {
            return Result.error("获取用户失败: " + e.getMessage());
        }
    }
}
