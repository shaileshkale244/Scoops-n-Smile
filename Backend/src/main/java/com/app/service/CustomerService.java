package com.app.service;

import com.app.dto.CustomerDto;
import com.app.dto.PageResponse;
import org.springframework.data.domain.Pageable;

public interface CustomerService {
    PageResponse<CustomerDto> getAllCustomers(Pageable pageable);

    CustomerDto getCustomerById(Long id);

    CustomerDto getCustomerByEmail(String email);

    CustomerDto addNewCustomer(CustomerDto customerDto);

    CustomerDto updateCustomer(Long cid, CustomerDto customerDto);

    String deleteCustomer(Long id);
}
