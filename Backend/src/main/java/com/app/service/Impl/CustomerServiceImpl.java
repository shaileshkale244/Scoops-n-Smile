package com.app.service.Impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.app.custom_exception.CustomException;
import com.app.dto.CustomerDto;
import com.app.dto.PageResponse;
import com.app.entities.Customer;
import com.app.repository.CustomerRepository;
import com.app.service.CustomerService;

@Service
@Transactional
public class CustomerServiceImpl implements CustomerService {

	@Autowired
	private CustomerRepository customerRepository;

	@Autowired
	private PasswordEncoder encoder;

	@Override
	public PageResponse<CustomerDto> getAllCustomers(Pageable pageable) {
		Page<Customer> page = customerRepository.findAll(pageable);
		return PageResponse.of(page.map(CustomerDto::fromEntity));
	}

	@Override
	public CustomerDto getCustomerById(Long id) {
		Customer customer = customerRepository.findById(id)
				.orElseThrow(() -> new CustomException("Customer not found with id: " + id));
		return CustomerDto.fromEntity(customer);
	}

	@Override
	public CustomerDto getCustomerByEmail(String email) {
		Customer customer = customerRepository.findByEmail(email)
				.orElseThrow(() -> new CustomException("Customer not found with email: " + email));
		return CustomerDto.fromEntity(customer);
	}

	@Override
	public CustomerDto addNewCustomer(CustomerDto customerDto) {
		Customer customer = customerDto.toEntity();
		customer.setPassword(encoder.encode(customerDto.getPassword()));
		Customer saved = customerRepository.save(customer);
		return CustomerDto.fromEntity(saved);
	}

	@Override
	public CustomerDto updateCustomer(Long cid, CustomerDto customerDto) {
		Customer existing = customerRepository.findById(cid)
				.orElseThrow(() -> new CustomException("Customer not found with id: " + cid));

		existing.setName(customerDto.getName());
		existing.setPhone(customerDto.getPhone());
		existing.setAddress(customerDto.getAddress());
		// Email should not be changed for security
		// Password is not updated here - separate endpoint for that

		Customer saved = customerRepository.save(existing);
		return CustomerDto.fromEntity(saved);
	}

	@Override
	public String deleteCustomer(Long id) {
		if (!customerRepository.existsById(id)) {
			throw new CustomException("Customer not found with id: " + id);
		}
		customerRepository.deleteById(id);
		return "Customer deleted successfully";
	}

}
