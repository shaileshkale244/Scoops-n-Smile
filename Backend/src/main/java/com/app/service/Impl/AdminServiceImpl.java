package com.app.service.Impl;

import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.app.custom_exception.CustomException;
import com.app.dto.AdminDto;
import com.app.entities.Admin;
import com.app.repository.AdminRepository;
import com.app.service.AdminService;

@Service
@Transactional
public class AdminServiceImpl implements AdminService {

	@Autowired
	private AdminRepository adminRepository;
	@Autowired
	private PasswordEncoder encoder;

	@Override
	public AdminDto getAdminByEmail(String email) {
		Optional<Admin> optional = adminRepository.findByEmail(email);
		return optional.map(AdminDto::fromEntity)
				.orElseThrow(() -> new CustomException("Invalid email"));
	}

	@Override
	public AdminDto addNewAdmin(AdminDto adminDto) {
		Admin entity = adminDto.toEntity();
		entity.setPassword(encoder.encode(entity.getPassword()));
		Admin saved = adminRepository.save(entity);
		return AdminDto.fromEntity(saved);
	}

}
