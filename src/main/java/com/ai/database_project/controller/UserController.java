package com.ai.database_project.controller;

import com.ai.database_project.dto.UpdateRoleRequest;
import com.ai.database_project.dto.UpdateUserRequest;
import com.ai.database_project.dto.UserResponse;
import com.ai.database_project.serivce.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/admin")
@RequiredArgsConstructor
public class UserController {
    private final UserService userService;

    // Get all users with pagination
    @GetMapping("/getUsers")
    public Page<UserResponse> getAllUsers(
            @PageableDefault(size = 10) Pageable pageable) {

        return userService.getAllUsers(pageable);
    }

    // Get user by ID
    @GetMapping("/getUser/{id}")
    public UserResponse getUserById(@PathVariable Long id) {

        return userService.getUserById(id);
    }

    // Update user details
    @PutMapping("/updateUser/{id}")
    public UserResponse updateUser(
            @PathVariable Long id,
            @Valid @RequestBody UpdateUserRequest request) {

        return userService.updateUser(id, request);
    }

    // Update user role
    @PatchMapping("/updateRole/{id}/role")
    public UserResponse updateUserRole(
            @PathVariable Long id,
            @Valid @RequestBody UpdateRoleRequest request) {

        return userService.updateUserRole(id, request);
    }

    // Delete user
    @DeleteMapping("/deleteUser/{id}")
    public String deleteUser(@PathVariable Long id) {

        userService.deleteUser(id);

        return "User deleted successfully";
    }
}
