package com.example.service;

import com.example.dto.CustomerRequest;
import com.example.dto.CustomerResponse;
import com.example.entity.Customer;
import com.example.exception.CustomerNotFoundException;
import com.example.exception.DuplicateEmailException;
import com.example.mapper.CustomerMapper;
import com.example.repository.CustomerRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.assertj.core.api.Assertions.*;

/**
 * Unit tests for CustomerService.
 * Generated using unit-test-generation skill.
 * Follows JUnit 5 + Mockito + AssertJ best practices.
 */
@ExtendWith(MockitoExtension.class)
class CustomerServiceTest {

    @Mock
    private CustomerRepository customerRepository;

    @Mock
    private CustomerMapper customerMapper;

    @InjectMocks
    private CustomerService customerService;

    // Test data factory methods
    private Customer createTestEntity() {
        Customer customer = new Customer();
        customer.setId(1L);
        customer.setEmail("test@example.com");
        customer.setName("Test Customer");
        customer.setPhone("1234567890");
        return customer;
    }

    private CustomerRequest createTestRequest() {
        CustomerRequest request = new CustomerRequest();
        request.setEmail("test@example.com");
        request.setName("Test Customer");
        request.setPhone("1234567890");
        return request;
    }

    private CustomerResponse createTestResponse() {
        CustomerResponse response = new CustomerResponse();
        response.setId(1L);
        response.setEmail("test@example.com");
        response.setName("Test Customer");
        response.setPhone("1234567890");
        return response;
    }

    // ==================== Create Customer Tests ====================

    @Test
    void shouldCreateCustomerWhenValidRequestProvided() {
        // Arrange
        CustomerRequest request = createTestRequest();
        Customer expectedCustomer = createTestEntity();
        CustomerResponse expectedResponse = createTestResponse();

        when(customerRepository.existsByEmail(request.getEmail())).thenReturn(false);
        when(customerMapper.toEntity(request)).thenReturn(expectedCustomer);
        when(customerRepository.save(any(Customer.class))).thenReturn(expectedCustomer);
        when(customerMapper.toResponse(expectedCustomer)).thenReturn(expectedResponse);

        // Act
        CustomerResponse result = customerService.createCustomer(request);

        // Assert
        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(expectedResponse.getId());
        assertThat(result.getEmail()).isEqualTo(expectedResponse.getEmail());
        assertThat(result.getName()).isEqualTo(expectedResponse.getName());
        
        verify(customerRepository).existsByEmail(request.getEmail());
        verify(customerMapper).toEntity(request);
        verify(customerRepository).save(any(Customer.class));
        verify(customerMapper).toResponse(expectedCustomer);
    }

    @Test
    void shouldThrowExceptionWhenDuplicateEmail() {
        // Arrange
        CustomerRequest request = createTestRequest();
        when(customerRepository.existsByEmail(request.getEmail())).thenReturn(true);

        // Act & Assert
        assertThatThrownBy(() -> customerService.createCustomer(request))
            .isInstanceOf(DuplicateEmailException.class)
            .hasMessageContaining("Customer with email " + request.getEmail() + " already exists");

        verify(customerRepository).existsByEmail(request.getEmail());
        verify(customerMapper, never()).toEntity(any(CustomerRequest.class));
        verify(customerRepository, never()).save(any(Customer.class));
    }

    // ==================== Get Customer By ID Tests ====================

    @Test
    void shouldReturnCustomerWhenCustomerExists() {
        // Arrange
        Long customerId = 1L;
        Customer expectedCustomer = createTestEntity();
        CustomerResponse expectedResponse = createTestResponse();

        when(customerRepository.findById(customerId)).thenReturn(Optional.of(expectedCustomer));
        when(customerMapper.toResponse(expectedCustomer)).thenReturn(expectedResponse);

        // Act
        CustomerResponse result = customerService.getCustomerById(customerId);

        // Assert
        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(customerId);
        assertThat(result.getEmail()).isEqualTo(expectedCustomer.getEmail());
        assertThat(result.getName()).isEqualTo(expectedCustomer.getName());

        verify(customerRepository).findById(customerId);
        verify(customerMapper).toResponse(expectedCustomer);
    }

    @Test
    void shouldThrowExceptionWhenCustomerNotFound() {
        // Arrange
        Long customerId = 999L;
        when(customerRepository.findById(customerId)).thenReturn(Optional.empty());

        // Act & Assert
        assertThatThrownBy(() -> customerService.getCustomerById(customerId))
            .isInstanceOf(CustomerNotFoundException.class)
            .hasMessageContaining("Customer with id " + customerId + " not found");

        verify(customerRepository).findById(customerId);
        verify(customerMapper, never()).toResponse(any(Customer.class));
    }

    // ==================== Get All Customers Tests ====================

    @Test
    void shouldReturnAllCustomersWhenCustomersExist() {
        // Arrange
        Customer customer1 = createTestEntity();
        Customer customer2 = new Customer();
        customer2.setId(2L);
        customer2.setEmail("test2@example.com");
        customer2.setName("Test Customer 2");
        customer2.setPhone("0987654321");

        CustomerResponse response1 = createTestResponse();
        CustomerResponse response2 = new CustomerResponse();
        response2.setId(2L);
        response2.setEmail("test2@example.com");
        response2.setName("Test Customer 2");
        response2.setPhone("0987654321");

        List<Customer> customers = Arrays.asList(customer1, customer2);
        List<CustomerResponse> expectedResponses = Arrays.asList(response1, response2);

        when(customerRepository.findAll()).thenReturn(customers);
        when(customerMapper.toResponse(customer1)).thenReturn(response1);
        when(customerMapper.toResponse(customer2)).thenReturn(response2);

        // Act
        List<CustomerResponse> result = customerService.getAllCustomers();

        // Assert
        assertThat(result).isNotNull();
        assertThat(result).hasSize(2);
        assertThat(result).containsExactlyElementsOf(expectedResponses);

        verify(customerRepository).findAll();
        verify(customerMapper, times(2)).toResponse(any(Customer.class));
    }

    @Test
    void shouldReturnEmptyListWhenNoCustomersExist() {
        // Arrange
        when(customerRepository.findAll()).thenReturn(Arrays.asList());

        // Act
        List<CustomerResponse> result = customerService.getAllCustomers();

        // Assert
        assertThat(result).isNotNull();
        assertThat(result).isEmpty();

        verify(customerRepository).findAll();
        verify(customerMapper, never()).toResponse(any(Customer.class));
    }

    // ==================== Update Customer Tests ====================

    @Test
    void shouldUpdateCustomerWhenValidRequestProvided() {
        // Arrange
        Long customerId = 1L;
        CustomerRequest request = createTestRequest();
        Customer existingCustomer = createTestEntity();
        Customer updatedCustomer = createTestEntity();
        CustomerResponse expectedResponse = createTestResponse();

        when(customerRepository.findById(customerId)).thenReturn(Optional.of(existingCustomer));
        when(customerRepository.existsByEmail(request.getEmail())).thenReturn(false);
        when(customerRepository.save(any(Customer.class))).thenReturn(updatedCustomer);
        when(customerMapper.toResponse(updatedCustomer)).thenReturn(expectedResponse);

        // Act
        CustomerResponse result = customerService.updateCustomer(customerId, request);

        // Assert
        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(expectedResponse.getId());

        verify(customerRepository).findById(customerId);
        verify(customerMapper).updateEntityFromRequest(request, existingCustomer);
        verify(customerRepository).save(existingCustomer);
        verify(customerMapper).toResponse(updatedCustomer);
    }

    @Test
    void shouldThrowExceptionWhenUpdatingNonExistentCustomer() {
        // Arrange
        Long customerId = 999L;
        CustomerRequest request = createTestRequest();
        when(customerRepository.findById(customerId)).thenReturn(Optional.empty());

        // Act & Assert
        assertThatThrownBy(() -> customerService.updateCustomer(customerId, request))
            .isInstanceOf(CustomerNotFoundException.class)
            .hasMessageContaining("Customer with id " + customerId + " not found");

        verify(customerRepository).findById(customerId);
        verify(customerMapper, never()).updateEntityFromRequest(any(CustomerRequest.class), any(Customer.class));
        verify(customerRepository, never()).save(any(Customer.class));
    }

    @Test
    void shouldThrowExceptionWhenUpdatingWithDuplicateEmail() {
        // Arrange
        Long customerId = 1L;
        CustomerRequest request = createTestRequest();
        Customer existingCustomer = createTestEntity();
        existingCustomer.setEmail("old@example.com"); // Different email

        when(customerRepository.findById(customerId)).thenReturn(Optional.of(existingCustomer));
        when(customerRepository.existsByEmail(request.getEmail())).thenReturn(true);

        // Act & Assert
        assertThatThrownBy(() -> customerService.updateCustomer(customerId, request))
            .isInstanceOf(DuplicateEmailException.class)
            .hasMessageContaining("Customer with email " + request.getEmail() + " already exists");

        verify(customerRepository).findById(customerId);
        verify(customerRepository).existsByEmail(request.getEmail());
        verify(customerMapper, never()).updateEntityFromRequest(any(CustomerRequest.class), any(Customer.class));
        verify(customerRepository, never()).save(any(Customer.class));
    }

    // ==================== Delete Customer Tests ====================

    @Test
    void shouldDeleteCustomerWhenCustomerExists() {
        // Arrange
        Long customerId = 1L;
        when(customerRepository.existsById(customerId)).thenReturn(true);
        doNothing().when(customerRepository).deleteById(customerId);

        // Act
        customerService.deleteCustomer(customerId);

        // Assert
        verify(customerRepository).existsById(customerId);
        verify(customerRepository).deleteById(customerId);
    }

    @Test
    void shouldThrowExceptionWhenDeletingNonExistentCustomer() {
        // Arrange
        Long customerId = 999L;
        when(customerRepository.existsById(customerId)).thenReturn(false);

        // Act & Assert
        assertThatThrownBy(() -> customerService.deleteCustomer(customerId))
            .isInstanceOf(CustomerNotFoundException.class)
            .hasMessageContaining("Customer with id " + customerId + " not found");

        verify(customerRepository).existsById(customerId);
        verify(customerRepository, never()).deleteById(anyLong());
    }

    // ==================== Get Customer By Email Tests ====================

    @Test
    void shouldReturnCustomerWhenEmailExists() {
        // Arrange
        String email = "test@example.com";
        Customer expectedCustomer = createTestEntity();
        CustomerResponse expectedResponse = createTestResponse();

        when(customerRepository.findByEmail(email)).thenReturn(Optional.of(expectedCustomer));
        when(customerMapper.toResponse(expectedCustomer)).thenReturn(expectedResponse);

        // Act
        CustomerResponse result = customerService.getCustomerByEmail(email);

        // Assert
        assertThat(result).isNotNull();
        assertThat(result.getEmail()).isEqualTo(email);
        assertThat(result.getName()).isEqualTo(expectedCustomer.getName());

        verify(customerRepository).findByEmail(email);
        verify(customerMapper).toResponse(expectedCustomer);
    }

    @Test
    void shouldThrowExceptionWhenEmailNotFound() {
        // Arrange
        String email = "nonexistent@example.com";
        when(customerRepository.findByEmail(email)).thenReturn(Optional.empty());

        // Act & Assert
        assertThatThrownBy(() -> customerService.getCustomerByEmail(email))
            .isInstanceOf(CustomerNotFoundException.class)
            .hasMessageContaining("Customer with email " + email + " not found");

        verify(customerRepository).findByEmail(email);
        verify(customerMapper, never()).toResponse(any(Customer.class));
    }
}