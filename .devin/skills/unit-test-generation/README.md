# Unit Test Generation Skill - README

## Overview
This skill provides a comprehensive framework for generating high-quality unit tests for Java Spring Boot applications.

## Files Included
- `SKILL.md` - Complete skill guidelines and best practices
- `implement.py` - Implementation script for automated test generation
- `README.md` - This file

## How to Use This Skill

### 1. Manual Invocation
To invoke this skill directly:
```
@unit-test-generation
```
Or use the skill command:
```
skill invoke unit-test-generation
```

### 2. Prompt Pattern Invocation
Use any of these prompt patterns to trigger the skill:
- "generate unit tests for CustomerService"
- "create unit tests for OrderService using @unit-test-generation"
- "write unit tests for PaymentService following the unit-test-generation skill"
- "test ProductService with comprehensive unit tests"

### 3. Using the Implementation Script
The `implement.py` script provides automated test generation:

```bash
python implement.py src/main/java/com/example/service/CustomerService.java
```

This will:
- Analyze the service class
- Extract dependencies and methods
- Generate a test class following skill guidelines
- Save it to `src/test/java/com/example/service/CustomerServiceTest.java`

## Skill Features

### Test Framework Stack
- **JUnit 5** (Jupiter) for test framework
- **Mockito** for mocking dependencies
- **AssertJ** for fluent assertions

### Key Patterns
- **AAA Pattern**: Arrange-Act-Assert structure
- **Descriptive Naming**: `should<ExpectedBehavior>When<StateUnderTest>`
- **Test Data Factories**: Helper methods for creating test data
- **Comprehensive Coverage**: Success, failure, and edge cases

### What Gets Generated
For each service class, the skill generates tests for:
- CRUD operations (Create, Read, Update, Delete)
- Validation failures
- Business rule violations
- Not found scenarios
- Exception handling
- Repository interactions
- Mapper/converter interactions

## Example Output

### Input Service Class
```java
@Service
public class CustomerService {
    private final CustomerRepository repository;
    private final CustomerMapper mapper;
    
    public Customer createCustomer(CustomerRequest request) {
        // implementation
    }
    
    public Customer getCustomerById(Long id) {
        // implementation
    }
}
```

### Generated Test Class
```java
@ExtendWith(MockitoExtension.class)
class CustomerServiceTest {
    
    @Mock
    private CustomerRepository customerRepository;
    
    @Mock
    private CustomerMapper customerMapper;
    
    @InjectMocks
    private CustomerService customerService;
    
    private Customer createTestEntity() {
        Customer customer = new Customer();
        customer.setId(1L);
        customer.setName("Test Customer");
        return customer;
    }
    
    @Test
    void shouldCreateCustomerWhenValidRequestProvided() {
        // Arrange
        CustomerRequest request = createTestRequest();
        Customer expectedCustomer = createTestEntity();
        
        when(customerRepository.save(any(Customer.class))).thenReturn(expectedCustomer);
        
        // Act
        Customer result = customerService.createCustomer(request);
        
        // Assert
        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(expectedCustomer.getId());
        verify(customerRepository).save(any(Customer.class));
    }
    
    @Test
    void shouldThrowExceptionWhenCustomerNotFound() {
        // Arrange
        Long id = 999L;
        when(customerRepository.findById(id)).thenReturn(Optional.empty());
        
        // Act & Assert
        assertThatThrownBy(() -> customerService.getCustomerById(id))
            .isInstanceOf(CustomerNotFoundException.class)
            .hasMessageContaining("Customer not found");
        
        verify(customerRepository).findById(id);
    }
}
```

## Customization Guidelines

### After Generation
1. **Review test data factory methods** - Ensure they match your entity structure
2. **Add specific business logic tests** - Customize for your specific business rules
3. **Refine mock behaviors** - Adjust when() clauses based on actual implementation
4. **Add edge cases** - Include boundary conditions and specific scenarios
5. **Run and verify** - Execute tests and refine as needed

### Dependencies
Ensure your project has these dependencies:
```xml
<dependency>
    <groupId>org.junit.jupiter</groupId>
    <artifactId>junit-jupiter</artifactId>
    <scope>test</scope>
</dependency>
<dependency>
    <groupId>org.mockito</groupId>
    <artifactId>mockito-core</artifactId>
    <scope>test</scope>
</dependency>
<dependency>
    <groupId>org.mockito</groupId>
    <artifactId>mockito-junit-jupiter</artifactId>
    <scope>test</scope>
</dependency>
<dependency>
    <groupId>org.assertj</groupId>
    <artifactId>assertj-core</artifactId>
    <scope>test</scope>
</dependency>
```

## Quality Assurance

### Generated Tests Follow These Standards
✓ JUnit 5 with @ExtendWith(MockitoExtension.class)
✓ Proper @Mock and @InjectMocks usage
✓ Arrange-Act-Assert pattern
✓ Descriptive test method names
✓ Test data factory methods
✓ AssertJ assertions
✓ Mock verification
✓ Success and failure scenarios
✓ Independent test methods

### Testing Checklist
- [ ] All public methods have test coverage
- [ ] Both happy path and exception scenarios tested
- [ ] Mock interactions verified
- [ ] Assertions are specific and meaningful
- [ ] Test data factory methods implemented
- [ ] Tests are independent and isolated
- [ ] All tests pass

## Troubleshooting

### Common Issues
1. **Import errors**: Ensure all dependencies are in your pom.xml/build.gradle
2. **Mock mismatches**: Verify dependency names match your actual code
3. **Assertion failures**: Check if business logic matches test expectations
4. **Package structure**: Ensure test package mirrors production package

### Tips for Best Results
- Use consistent naming conventions in your code
- Keep methods focused and single-purpose
- Use DTOs for requests/responses
- Document business rules in code comments
- Run tests frequently during development

## Skill Limitations

### What This Skill Does
- Generates unit tests for service layer components
- Provides consistent test structure and patterns
- Reduces boilerplate code
- Ensures best practices adherence

### What This Skill Doesn't Do
- Generate integration tests
- Handle complex business logic automatically
- Replace human judgment for test scenarios
- Generate UI or end-to-end tests
- Handle performance testing

### Rule-Based Invocation Limitations
1. **Context Awareness**: Limited understanding of business context
2. **Complex Logic**: May not capture all business rule nuances
3. **Edge Cases**: Human review needed for comprehensive edge case coverage
4. **Mock Setup**: May need refinement based on actual dependencies
5. **Assertion Precision**: Business-specific assertions require human input

## Feedback and Improvement
To improve this skill:
1. Document successful patterns
2. Note common adjustments needed
3. Suggest additional test scenarios
4. Report any issues with generated code

## Version History
- v1.0 - Initial skill creation with comprehensive JUnit 5 + Mockito + AssertJ support