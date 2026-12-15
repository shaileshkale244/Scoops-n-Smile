package com.app.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.app.dto.AdminDto;
import com.app.dto.ApiResponse;
import com.app.service.AdminService;

@RestController
@RequestMapping("/api/v1/admin")
public class AdminController {

	@Autowired
	private AdminService adminService;

	@PostMapping
	public ResponseEntity<ApiResponse<AdminDto>> addAdmin(@Validated @RequestBody AdminDto adminDto) {
		try {
			AdminDto newAdmin = adminService.addNewAdmin(adminDto);
			return ResponseEntity
					.status(201)
					.body(ApiResponse.created(newAdmin, "Admin created successfully"));
		} catch (RuntimeException e) {
			return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
		}
	}
}
