package com.ratana.jobseekapi.controller;

import com.ratana.jobseekapi.dto.response.ApiResponse;
import com.ratana.jobseekapi.dto.response.UserResponse;
import com.ratana.jobseekapi.enums.Role;
import com.ratana.jobseekapi.service.UserService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/users")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
public class UserController {

    private final UserService userService;

    /**
     * Any authenticated user can get their own profile
     */
    @GetMapping("/me")
    public ResponseEntity<ApiResponse<UserResponse>> getCurrentUser(
            @AuthenticationPrincipal UserDetails userDetails
    ) {
        UserResponse user = userService.getCurrentUser(userDetails.getUsername());
        return ResponseEntity.ok(ApiResponse.success(user));
    }

    /**
     * Only BUSINESS_OWNER can see all users
     */
    @GetMapping
    @PreAuthorize("hasRole('BUSINESS_OWNER')")
    public ResponseEntity<ApiResponse<List<UserResponse>>> getAllUsers() {
        List<UserResponse> users = userService.getAllUsers();
        return ResponseEntity.ok(ApiResponse.success(users));
    }

    /**
     * Only BUSINESS_OWNER can get user by ID
     */
    @GetMapping("/{id}")
    @PreAuthorize("hasRole('BUSINESS_OWNER')")
    public ResponseEntity<ApiResponse<UserResponse>> getUserById(@PathVariable Long id) {
        UserResponse user = userService.getUserById(id);
        return ResponseEntity.ok(ApiResponse.success(user));
    }

    /**
     * Any authenticated user can see business owners (e.g. for listing stores)
     */
    @GetMapping("/business-owners")
    public ResponseEntity<ApiResponse<List<UserResponse>>> getBusinessOwners() {
        List<UserResponse> owners = userService.getUsersByRole(Role.BUSINESS_OWNER);
        return ResponseEntity.ok(ApiResponse.success(owners));
    }

    /**
     * Any authenticated user can see all regular users
     */
    @GetMapping("/customers")
    @PreAuthorize("hasRole('BUSINESS_OWNER')")
    public ResponseEntity<ApiResponse<List<UserResponse>>> getCustomers() {
        List<UserResponse> customers = userService.getUsersByRole(Role.USER);
        return ResponseEntity.ok(ApiResponse.success(customers));
    }
}
