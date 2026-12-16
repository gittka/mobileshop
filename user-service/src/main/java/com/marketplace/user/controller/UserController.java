package com.marketplace.user.controller;

import com.marketplace.common.dto.ApiResponse;
import com.marketplace.common.dto.PageResponse;
import com.marketplace.common.security.JwtUserDetails;
import com.marketplace.user.dto.AddressDto;
import com.marketplace.user.dto.UserPreferencesDto;
import com.marketplace.user.dto.UserProfileDto;
import com.marketplace.user.entity.Address;
import com.marketplace.user.service.AddressService;
import com.marketplace.user.service.UserPreferencesService;
import com.marketplace.user.service.UserProfileService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/users/me")
@RequiredArgsConstructor
@Tag(name = "User Profile", description = "Current user profile management")
public class UserController {

    private final UserProfileService profileService;
    private final AddressService addressService;
    private final UserPreferencesService preferencesService;

    // ==================== Profile Endpoints ====================

    @GetMapping("/profile")
    @Operation(summary = "Get current user profile")
    public ResponseEntity<ApiResponse<UserProfileDto>> getProfile(@AuthenticationPrincipal JwtUserDetails userDetails) {
        UserProfileDto profile = profileService.getProfile(userDetails.getUserId());
        return ResponseEntity.ok(ApiResponse.success(profile));
    }

    @PutMapping("/profile")
    @Operation(summary = "Create or update current user profile")
    public ResponseEntity<ApiResponse<UserProfileDto>> updateProfile(
            @AuthenticationPrincipal JwtUserDetails userDetails,
            @Valid @RequestBody UserProfileDto profileDto) {
        UserProfileDto updated = profileService.createOrUpdateProfile(userDetails.getUserId(), profileDto);
        return ResponseEntity.ok(ApiResponse.success(updated, "Profile updated successfully"));
    }

    @DeleteMapping("/profile")
    @Operation(summary = "Delete current user profile")
    public ResponseEntity<ApiResponse<Void>> deleteProfile(@AuthenticationPrincipal JwtUserDetails userDetails) {
        profileService.deleteProfile(userDetails.getUserId());
        return ResponseEntity.ok(ApiResponse.success(null, "Profile deleted successfully"));
    }

    // ==================== Address Endpoints ====================

    @GetMapping("/addresses")
    @Operation(summary = "Get all addresses for current user")
    public ResponseEntity<ApiResponse<List<AddressDto>>> getAllAddresses(@AuthenticationPrincipal JwtUserDetails userDetails) {
        List<AddressDto> addresses = addressService.getAllAddresses(userDetails.getUserId());
        return ResponseEntity.ok(ApiResponse.success(addresses));
    }

    @GetMapping("/addresses/type/{type}")
    @Operation(summary = "Get addresses by type")
    public ResponseEntity<ApiResponse<List<AddressDto>>> getAddressesByType(
            @AuthenticationPrincipal JwtUserDetails userDetails,
            @Parameter(description = "Address type: SHIPPING, BILLING, BOTH") @PathVariable Address.AddressType type) {
        List<AddressDto> addresses = addressService.getAddressesByType(userDetails.getUserId(), type);
        return ResponseEntity.ok(ApiResponse.success(addresses));
    }

    @GetMapping("/addresses/default")
    @Operation(summary = "Get default address by type")
    public ResponseEntity<ApiResponse<AddressDto>> getDefaultAddress(
            @AuthenticationPrincipal JwtUserDetails userDetails,
            @Parameter(description = "Address type: SHIPPING, BILLING, BOTH") @RequestParam Address.AddressType type) {
        AddressDto address = addressService.getDefaultAddress(userDetails.getUserId(), type);
        return ResponseEntity.ok(ApiResponse.success(address));
    }

    @GetMapping("/addresses/{addressId}")
    @Operation(summary = "Get address by ID")
    public ResponseEntity<ApiResponse<AddressDto>> getAddress(
            @AuthenticationPrincipal JwtUserDetails userDetails,
            @PathVariable UUID addressId) {
        AddressDto address = addressService.getAddress(userDetails.getUserId(), addressId);
        return ResponseEntity.ok(ApiResponse.success(address));
    }

    @PostMapping("/addresses")
    @Operation(summary = "Create new address")
    public ResponseEntity<ApiResponse<AddressDto>> createAddress(
            @AuthenticationPrincipal JwtUserDetails userDetails,
            @Valid @RequestBody AddressDto addressDto) {
        AddressDto created = addressService.createAddress(userDetails.getUserId(), addressDto);
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success(created, "Address created successfully"));
    }

    @PutMapping("/addresses/{addressId}")
    @Operation(summary = "Update address")
    public ResponseEntity<ApiResponse<AddressDto>> updateAddress(
            @AuthenticationPrincipal JwtUserDetails userDetails,
            @PathVariable UUID addressId,
            @Valid @RequestBody AddressDto addressDto) {
        AddressDto updated = addressService.updateAddress(userDetails.getUserId(), addressId, addressDto);
        return ResponseEntity.ok(ApiResponse.success(updated, "Address updated successfully"));
    }

    @DeleteMapping("/addresses/{addressId}")
    @Operation(summary = "Delete address")
    public ResponseEntity<ApiResponse<Void>> deleteAddress(
            @AuthenticationPrincipal JwtUserDetails userDetails,
            @PathVariable UUID addressId) {
        addressService.deleteAddress(userDetails.getUserId(), addressId);
        return ResponseEntity.ok(ApiResponse.success(null, "Address deleted successfully"));
    }

    @PutMapping("/addresses/{addressId}/default")
    @Operation(summary = "Set address as default")
    public ResponseEntity<ApiResponse<AddressDto>> setDefaultAddress(
            @AuthenticationPrincipal JwtUserDetails userDetails,
            @PathVariable UUID addressId) {
        AddressDto updated = addressService.setDefaultAddress(userDetails.getUserId(), addressId);
        return ResponseEntity.ok(ApiResponse.success(updated, "Default address set successfully"));
    }

    // ==================== Preferences Endpoints ====================

    @GetMapping("/preferences")
    @Operation(summary = "Get current user preferences")
    public ResponseEntity<ApiResponse<UserPreferencesDto>> getPreferences(@AuthenticationPrincipal JwtUserDetails userDetails) {
        UserPreferencesDto prefs = preferencesService.getPreferences(userDetails.getUserId());
        return ResponseEntity.ok(ApiResponse.success(prefs));
    }

    @PutMapping("/preferences")
    @Operation(summary = "Update current user preferences")
    public ResponseEntity<ApiResponse<UserPreferencesDto>> updatePreferences(
            @AuthenticationPrincipal JwtUserDetails userDetails,
            @Valid @RequestBody UserPreferencesDto prefsDto) {
        UserPreferencesDto updated = preferencesService.updatePreferences(userDetails.getUserId(), prefsDto);
        return ResponseEntity.ok(ApiResponse.success(updated, "Preferences updated successfully"));
    }

    @PostMapping("/preferences/reset")
    @Operation(summary = "Reset preferences to defaults")
    public ResponseEntity<ApiResponse<Void>> resetPreferences(@AuthenticationPrincipal JwtUserDetails userDetails) {
        preferencesService.resetToDefaults(userDetails.getUserId());
        return ResponseEntity.ok(ApiResponse.success(null, "Preferences reset to defaults"));
    }
}