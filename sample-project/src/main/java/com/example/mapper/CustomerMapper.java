package com.example.mapper;

import com.example.dto.CustomerRequest;
import com.example.dto.CustomerResponse;
import com.example.entity.Customer;
import org.springframework.stereotype.Component;

@Component
public interface CustomerMapper {
    Customer toEntity(CustomerRequest request);
    CustomerResponse toResponse(Customer customer);
    void updateEntityFromRequest(CustomerRequest request, Customer customer);
}