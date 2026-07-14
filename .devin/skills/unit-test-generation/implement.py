#!/usr/bin/env python3
"""
Unit Test Generation Implementation Script

This script provides a template and helper functions for generating
unit tests following the unit-test-generation skill guidelines.
"""

import os
import re
from typing import List, Dict

# Test template following the skill guidelines
TEST_TEMPLATE = """
package {package_name};

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.assertj.core.api.Assertions.*;

import {package_name}.{class_name};
import {package_name}.repository.{repository_name};
import {package_name}.mapper.{mapper_name};
import {package_name}.dto.{request_dto};
import {package_name}.dto.{response_dto};
import {package_name}.exception.{exception_class};

import java.util.Optional;

/**
 * Unit tests for {class_name}.
 * Generated using unit-test-generation skill.
 */
@ExtendWith(MockitoExtension.class)
class {class_name}Test {{
    
    @Mock
    private {repository_name} {repository_variable};
    
    @Mock
    private {mapper_name} {mapper_variable};
    
    @InjectMocks
    private {class_name} {class_variable};
    
    // Test data factory methods
    private {entity_type} createTestEntity() {{
        {entity_type} entity = new {entity_type}();
        entity.setId(1L);
        // Set other fields based on your entity structure
        return entity;
    }}
    
    private {request_dto} createTestRequest() {{
        {request_dto} request = new {request_dto}();
        // Set fields based on your DTO structure
        return request;
    }}
    
    // Success scenario tests
    @Test
    void should{operation}WhenValidRequestProvided() {{
        // Arrange
        {request_dto} request = createTestRequest();
        {entity_type} expectedEntity = createTestEntity();
        
        when({repository_variable}.{method}(any({entity_type}.class))).thenReturn(expectedEntity);
        
        // Act
        {response_type} result = {class_variable}.{method}(request);
        
        // Assert
        assertThat(result).isNotNull();
        verify({repository_variable}).{method}(any({entity_type}.class));
    }}
    
    // Not found scenario tests
    @Test
    void shouldThrowExceptionWhen{entity_type}NotFound() {{
        // Arrange
        Long id = 999L;
        when({repository_variable}.findById(id)).thenReturn(Optional.empty());
        
        // Act & Assert
        assertThatThrownBy(() -> {class_variable}.getById(id))
            .isInstanceOf({exception_class}.class)
            .hasMessageContaining("{entity_type} not found");
        
        verify({repository_variable}).findById(id);
    }}
    
    // Validation failure tests
    @Test
    void shouldThrowExceptionWhenInvalidRequest() {{
        // Arrange
        {request_dto} request = new {request_dto}();
        // Missing required fields
        
        // Act & Assert
        assertThatThrownBy(() -> {class_variable}.{method}(request))
            .isInstanceOf(ValidationException.class);
        
        verify({repository_variable}, never()).{method}(any({entity_type}.class));
    }}
}}
"""

def analyze_service_class(file_path: str) -> Dict:
    """
    Analyze a service class to extract information needed for test generation.
    
    Args:
        file_path: Path to the service class file
        
    Returns:
        Dictionary containing extracted information
    """
    with open(file_path, 'r') as f:
        content = f.read()
    
    # Extract package name
    package_match = re.search(r'package\s+([\w.]+);', content)
    package_name = package_match.group(1) if package_match else ''
    
    # Extract class name
    class_match = re.search(r'class\s+(\w+)', content)
    class_name = class_match.group(1) if class_match else ''
    
    # Extract dependencies (fields with @Autowired or constructor injection)
    dependencies = re.findall(r'private\s+(\w+)\s+(\w+);', content)
    
    # Extract methods
    methods = re.findall(r'public\s+(\w+(?:<[^>]+>)?)\s+(\w+)\s*\([^)]*\)', content)
    
    return {
        'package_name': package_name,
        'class_name': class_name,
        'dependencies': dependencies,
        'methods': methods,
        'file_content': content
    }

def generate_test_class(service_info: Dict, output_path: str) -> str:
    """
    Generate a test class based on service class analysis.
    
    Args:
        service_info: Dictionary containing service class information
        output_path: Path where the test file should be saved
        
    Returns:
        Generated test class content
    """
    # Extract information
    package_name = service_info['package_name']
    class_name = service_info['class_name']
    
    # Determine test package name (usually same as production package)
    test_package = package_name
    
    # Generate repository and mapper names based on conventions
    repository_name = f"{class_name.replace('Service', 'Repository')}"
    mapper_name = f"{class_name.replace('Service', 'Mapper')}"
    
    # Fill in the template
    test_content = TEST_TEMPLATE.format(
        package_name=test_package,
        class_name=class_name,
        class_variable=class_name[0].lower() + class_name[1:],
        repository_name=repository_name,
        repository_variable=repository_name[0].lower() + repository_name[1:],
        mapper_name=mapper_name,
        mapper_variable=mapper_name[0].lower() + mapper_name[1:],
        request_dto=f"{class_name.replace('Service', 'Request')}",
        response_dto=f"{class_name.replace('Service', 'Response')}",
        response_type=f"{class_name.replace('Service', 'Response')}",
        entity_type=class_name.replace('Service', ''),
        operation="Create",  # This should be customized based on actual methods
        method="create",     # This should be customized based on actual methods
        exception_class="EntityNotFoundException"
    )
    
    # Save to file
    with open(output_path, 'w') as f:
        f.write(test_content)
    
    return test_content

def create_test_file_path(service_file_path: str) -> str:
    """
    Generate the test file path based on service file path.
    
    Args:
        service_file_path: Path to the service class file
        
    Returns:
        Path where the test file should be created
    """
    # Replace src/main/java with src/test/java
    test_path = service_file_path.replace('src/main/java', 'src/test/java')
    
    # Add Test suffix to class name
    directory = os.path.dirname(test_path)
    filename = os.path.basename(test_path)
    test_filename = filename.replace('.java', 'Test.java')
    
    return os.path.join(directory, test_filename)

def print_usage():
    """Print usage instructions."""
    print("Unit Test Generation Implementation Script")
    print("=" * 50)
    print("\nUsage:")
    print("  python implement.py <service-class-file>")
    print("\nExample:")
    print("  python implement.py src/main/java/com/example/service/CustomerService.java")
    print("\nThis script will:")
    print("  1. Analyze the service class")
    print("  2. Extract dependencies and methods")
    print("  3. Generate a test class following skill guidelines")
    print("  4. Save it to the corresponding test directory")
    print("\nNote: The generated test is a template that should be")
    print("      reviewed and customized based on actual business logic.")

def main():
    """Main execution function."""
    import sys
    
    if len(sys.argv) < 2:
        print_usage()
        sys.exit(1)
    
    service_file = sys.argv[1]
    
    if not os.path.exists(service_file):
        print(f"Error: File not found: {service_file}")
        sys.exit(1)
    
    print(f"Analyzing service class: {service_file}")
    
    # Analyze the service class
    service_info = analyze_service_class(service_file)
    
    print(f"Class name: {service_info['class_name']}")
    print(f"Package: {service_info['package_name']}")
    print(f"Dependencies found: {len(service_info['dependencies'])}")
    print(f"Methods found: {len(service_info['methods'])}")
    
    # Generate test file path
    test_file_path = create_test_file_path(service_file)
    
    # Ensure directory exists
    os.makedirs(os.path.dirname(test_file_path), exist_ok=True)
    
    # Generate test class
    print(f"\nGenerating test class: {test_file_path}")
    test_content = generate_test_class(service_info, test_file_path)
    
    print(f"\nTest file generated successfully!")
    print(f"Location: {test_file_path}")
    print("\nNext steps:")
    print("  1. Review the generated test class")
    print("  2. Customize test data factory methods")
    print("  3. Add specific test cases for each method")
    print("  4. Run tests to verify they work")
    print("  5. Refine mock behaviors and assertions")

if __name__ == "__main__":
    main()