---
name: unit-test-generation
description: Generate comprehensive unit tests for Java Spring Boot applications
argument-hint: "[service-class-name]"
subagent: true
allowed-tools:
  - read
  - grep
  - glob
  - write
  - edit
permissions:
  allow:
    - Read(**)
    - Write(src/test/**)
triggers:
  - user
  - model
---

# Unit Test Generation Skill

## Overview
This skill generates comprehensive, maintainable unit tests for Java Spring Boot applications following industry best practices and consistent patterns.

## Usage
Invoke this skill when you need to generate unit tests for a service class:
- `/unit-test-generation CustomerService`
- `generate unit tests for CustomerService using @unit-test-generation`
- `create unit tests for $ARGUMENTS`

## Trigger Patterns
- "generate unit tests for [Class Name]"
- "create unit tests for [Class Name]"
- "test [Class Name] with unit tests"
- "write unit tests for [Class Name] service"
- "@unit-test-generation [Class Name]"

## Test Generation Guidelines

### 1. Test Structure & Framework
- **Framework**: JUnit 5 (Jupiter)
- **Mocking Framework**: Mockito
- **Assertions**: AssertJ
- **Extension**: `@ExtendWith(MockitoExtension.class)`

### 2. Class-Level Annotations
```java
@ExtendWith(MockitoExtension.class)
class ClassNameTest {
    // test methods
}
```

### 3. Dependency Setup
- Use `@Mock` for all dependencies (repositories, mappers, external services)
- Use `@InjectMocks` for the class under test
- Order: mocks first, then injectMocks

```java
@Mock
private DependencyRepository dependencyRepository;

@Mock
private AnotherDependencyMapper anotherDependencyMapper;

@InjectMocks
private ClassName className;
```

### 4. Test Method Naming
Follow the pattern: `should<ExpectedBehavior>When<StateUnderTest>`

Examples:
- `shouldCreateCustomerWhenValidRequestProvided`
- `shouldThrowExceptionWhenDuplicateEmail`
- `shouldUpdateCustomerWhenCustomerExists`
- `shouldReturnNotFoundWhenCustomerDoesNotExist`

### 5. Test Method Structure (AAA Pattern)
Every test method must follow Arrange-Act-Assert structure:

```java
@Test
void shouldCreateCustomerWhenValidRequestProvided() {
    // Arrange - Set up test data and mock behaviors
    CustomerRequest request = createTestRequest();
    Customer expectedCustomer = createTestEntity();
    
    when(dependencyRepository.save(any(Customer.class))).thenReturn(expectedCustomer);
    
    // Act - Execute the method being tested
    Customer result = className.createCustomer(request);
    
    // Assert - Verify the outcome
    assertThat(result).isNotNull();
    assertThat(result.getId()).isEqualTo(expectedCustomer.getId());
    verify(dependencyRepository).save(any(Customer.class));
}
```

### 6. Test Data Factory Methods
Create private helper methods for generating test data:

```java
private Customer createTestEntity() {
    Customer customer = new Customer();
    customer.setId(1L);
    customer.setName("Test Customer");
    customer.setEmail("test@example.com");
    // set other fields
    return customer;
}

private CustomerRequest createTestRequest() {
    CustomerRequest request = new CustomerRequest();
    request.setName("Test Customer");
    request.setEmail("test@example.com");
    // set other fields
    return request;
}
```

### 7. Assertion Best Practices
- Use AssertJ assertions: `assertThat()`, `assertThatThrownBy()`
- Be specific about what is being asserted
- Assert meaningful fields, not just non-null
- Use descriptive assertion messages

```java
// Good
assertThat(result.getId()).isEqualTo(expectedId);
assertThat(result.getEmail()).isEqualTo(expectedEmail);

// Avoid
assertThat(result).isNotNull();
```

### 8. Exception Testing
Use `assertThatThrownBy` for exception scenarios:

```java
@Test
void shouldThrowExceptionWhenDuplicateEmail() {
    // Arrange
    CustomerRequest request = createTestRequest();
    when(dependencyRepository.existsByEmail(request.getEmail())).thenReturn(true);
    
    // Act & Assert
    assertThatThrownBy(() -> className.createCustomer(request))
        .isInstanceOf(DuplicateEmailException.class)
        .hasMessageContaining("Email already exists");
    
    verify(dependencyRepository, never()).save(any(Customer.class));
}
```

### 9. Verification Best Practices
- Verify mock interactions after assertions
- Use `verify()` to ensure methods were called
- Use `never()` for methods that shouldn't be called
- Use argument matchers (`any()`, `eq()`) appropriately

```java
verify(dependencyRepository).save(any(Customer.class));
verify(dependencyRepository, never()).deleteById(anyLong());
verify(mapper).toEntity(eq(request));
```

### 10. Test Coverage Requirements
For each service class, generate tests for:

#### CRUD Operations:
- **Create**: Success case, validation failures, duplicate scenarios
- **Read**: By ID (found, not found), by other criteria, list all
- **Update**: Success case, not found, business rule violations
- **Delete**: Success case, not found, constraint violations

#### Business Logic:
- Happy path scenarios
- Validation failures
- Business rule violations
- Edge cases and boundary conditions
- Exception scenarios

#### Integration Points:
- Repository interactions
- Mapper/converter interactions
- External service calls (mocked)

### 11. Test Organization
Group related tests using nested classes if needed:

```java
@ExtendWith(MockitoExtension.class)
class CustomerServiceTest {
    
    @Nested
    class CreateCustomerTests {
        // All create-related tests
    }
    
    @Nested
    class UpdateCustomerTests {
        // All update-related tests
    }
}
```

### 12. Common Test Scenarios

#### Success Scenario:
```java
@Test
void shouldReturnCustomerWhenCustomerExists() {
    // Arrange
    Long customerId = 1L;
    Customer expectedCustomer = createTestEntity();
    when(repository.findById(customerId)).thenReturn(Optional.of(expectedCustomer));
    
    // Act
    Customer result = service.getCustomerById(customerId);
    
    // Assert
    assertThat(result).isNotNull();
    assertThat(result.getId()).isEqualTo(customerId);
    verify(repository).findById(customerId);
}
```

#### Not Found Scenario:
```java
@Test
void shouldThrowExceptionWhenCustomerNotFound() {
    // Arrange
    Long customerId = 999L;
    when(repository.findById(customerId)).thenReturn(Optional.empty());
    
    // Act & Assert
    assertThatThrownBy(() -> service.getCustomerById(customerId))
        .isInstanceOf(CustomerNotFoundException.class)
        .hasMessageContaining("Customer not found");
    
    verify(repository).findById(customerId);
}
```

#### Validation Failure:
```java
@Test
void shouldThrowExceptionWhenInvalidRequest() {
    // Arrange
    CustomerRequest request = new CustomerRequest(); // Missing required fields
    
    // Act & Assert
    assertThatThrownBy(() -> service.createCustomer(request))
        .isInstanceOf(ValidationException.class);
    
    verify(repository, never()).save(any(Customer.class));
}
```

## Task Instructions

When this skill is invoked with a service class name:

1. **Locate the Service Class**: Find the service class file in `src/main/java`
2. **Analyze the Class**: Extract dependencies, methods, and business logic
3. **Generate Test Class**: Create a comprehensive test file in `src/test/java` following all guidelines below
4. **Follow Best Practices**: Ensure all generated tests adhere to the quality standards

## Implementation Notes

### File Location:
- Place test files in: `src/test/java/com/[package]/[Class]Test.java`
- Mirror the production package structure

### Dependencies to Include:
```java
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.assertj.core.api.Assertions.*;
```

### Mock Configuration:
- Use `when().thenReturn()` for stubbing
- Use `doThrow().when()` for exception stubbing
- Use `@Captor` for complex argument capturing if needed

## Quality Checklist
Each generated test must:
- [ ] Follow JUnit 5 + Mockito + AssertJ stack
- [ ] Use `@ExtendWith(MockitoExtension.class)`
- [ ] Have proper `@Mock` and `@InjectMocks` setup
- [ ] Follow AAA pattern (Arrange-Act-Assert)
- [ ] Use descriptive test method names
- [ ] Include test data factory methods
- [ ] Test both success and failure scenarios
- [ ] Verify mock interactions
- [ ] Use AssertJ assertions with specific conditions
- [ ] Be independent (no inter-test dependencies)

## Limitations & Considerations
- This skill focuses on unit testing service layer components
- Integration tests require different approach
- Tests are generated based on visible code structure
- Complex business logic may require human review and adjustment
- Mock behaviors may need refinement based on actual implementation