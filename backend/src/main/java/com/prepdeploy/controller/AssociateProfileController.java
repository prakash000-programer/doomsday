package com.prepdeploy.controller;

import com.prepdeploy.dto.associate.AssociateApiResponse;
import com.prepdeploy.dto.associate.AssociateProfileRequest;
import com.prepdeploy.dto.associate.AssociateProfileResponse;
import com.prepdeploy.dto.associate.AssociateProfileUpdateRequest;
import com.prepdeploy.dto.associate.SelectAccountRequest;
import com.prepdeploy.service.AssociateProfileService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * REST endpoints for associate profile lifecycle and target client account selection.
 */
@RestController
@RequestMapping("/api/v1/associates")
public class AssociateProfileController {

    private final AssociateProfileService associateProfileService;

    public AssociateProfileController(AssociateProfileService associateProfileService) {
        this.associateProfileService = associateProfileService;
    }

    @PostMapping
    public ResponseEntity<AssociateApiResponse<AssociateProfileResponse>> createProfile(
        @Valid @RequestBody AssociateProfileRequest request
    ) {
        AssociateProfileResponse created = associateProfileService.createProfile(request);
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(AssociateApiResponse.ok("Associate profile created successfully.", created));
    }

    @GetMapping
    public ResponseEntity<AssociateApiResponse<List<AssociateProfileResponse>>> getAllProfiles() {
        List<AssociateProfileResponse> profiles = associateProfileService.getAllProfiles();
        return ResponseEntity.ok(
            AssociateApiResponse.ok("Associate profiles retrieved successfully.", profiles)
        );
    }

    @GetMapping("/{id}")
    public ResponseEntity<AssociateApiResponse<AssociateProfileResponse>> getProfileById(
        @PathVariable Long id
    ) {
        AssociateProfileResponse profile = associateProfileService.getProfileById(id);
        return ResponseEntity.ok(
            AssociateApiResponse.ok("Associate profile retrieved successfully.", profile)
        );
    }

    @GetMapping("/by-user/{userId}")
    public ResponseEntity<AssociateApiResponse<AssociateProfileResponse>> getProfileByUserId(
        @PathVariable Long userId
    ) {
        AssociateProfileResponse profile = associateProfileService.getProfileByUserId(userId);
        return ResponseEntity.ok(
            AssociateApiResponse.ok("Associate profile retrieved successfully.", profile)
        );
    }

    @PutMapping("/{id}")
    public ResponseEntity<AssociateApiResponse<AssociateProfileResponse>> updateProfile(
        @PathVariable Long id,
        @Valid @RequestBody AssociateProfileUpdateRequest request
    ) {
        AssociateProfileResponse updated = associateProfileService.updateProfile(id, request);
        return ResponseEntity.ok(
            AssociateApiResponse.ok("Associate profile updated successfully.", updated)
        );
    }

    @PutMapping("/{id}/account")
    public ResponseEntity<AssociateApiResponse<AssociateProfileResponse>> selectClientAccount(
        @PathVariable Long id,
        @RequestBody(required = false) SelectAccountRequest request
    ) {
        Long accountId = request != null ? request.getAccountId() : null;
        AssociateProfileResponse updated = associateProfileService.selectClientAccount(id, accountId);
        return ResponseEntity.ok(
            AssociateApiResponse.ok("Client account selection updated successfully.", updated)
        );
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<AssociateApiResponse<Void>> deleteProfile(@PathVariable Long id) {
        associateProfileService.deleteProfile(id);
        return ResponseEntity.ok(
            AssociateApiResponse.ok("Associate profile deleted successfully.", null)
        );
    }
}
