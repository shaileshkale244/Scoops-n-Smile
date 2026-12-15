package com.app.service;

import org.springframework.data.domain.Pageable;

import com.app.dto.AdminDto;
import com.app.dto.PageResponse;

public interface AdminService {

	AdminDto getAdminByEmail(String email);

	AdminDto addNewAdmin(AdminDto adminDto);
}