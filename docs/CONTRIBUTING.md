# Contributing to VoyageConnect

Thank you for your interest in contributing to VoyageConnect! This guide will help you get started with contributing to our platform.

## Table of Contents

1. [Getting Started](#getting-started)
2. [Development Workflow](#development-workflow)
3. [Code Standards](#code-standards)
4. [Testing Guidelines](#testing-guidelines)
5. [Documentation](#documentation)
6. [Pull Request Process](#pull-request-process)
7. [Code Review Process](#code-review-process)
8. [Release Process](#release-process)

## Getting Started

### Prerequisites

- **Java 21+** with Maven 3.8+
- **Git** for version control
- **Docker** and **Docker Compose** for local development
- **IDE** with Java support (IntelliJ IDEA recommended)

### Initial Setup

```bash
# Fork the repository
git clone https://github.com/YOUR_USERNAME/voyageconnect.git
cd voyageconnect

# Add upstream remote
git remote add upstream https://github.com/voyageconnect/voyageconnect.git

# Create development branch
git checkout -b develop
git pull upstream develop

# Set up development environment
cp .env.example .env
./scripts/docker-start.sh
```

### IDE Configuration

#### IntelliJ IDEA

1. **Import Project**: File → Open → Select `pom.xml`
2. **Code Style**: Import `code-style.xml` from project root
3. **Checkstyle**: Install Checkstyle plugin and configure with `checkstyle.xml`
4. **Live Templates**: Import live templates for faster coding

#### VS Code

1. **Extensions**: Install Extension Pack for Java
2. **Settings**: Configure Java 21 and Maven settings
3. **Code Style**: Use provided `.editorconfig` and `.vscode/settings.json`

## Development Workflow

### 1. Create Feature Branch

```bash
# Sync with upstream
git checkout develop
git pull upstream develop

# Create feature branch
git checkout -b feature/your-feature-name
```

### 2. Development Process

```bash
# Start development environment
./scripts/docker-start.sh

# Run tests locally
mvn clean test

# Run code quality checks
mvn checkstyle:check spotbugs:check pmd:check

# Build application
mvn clean package -DskipTests
```

### 3. Commit Guidelines

#### Commit Message Format

```
<type>(<scope>): <description>

[optional body]

[optional footer]
```

**Types:**
- `feat`: New feature
- `fix`: Bug fix
- `docs`: Documentation changes
- `style`: Code style changes
- `refactor`: Code refactoring
- `test`: Test additions/changes
- `chore`: Maintenance tasks

**Examples:**
```
feat(auth): add JWT token refresh mechanism

Implement automatic token refresh 5 minutes before expiration
to improve user experience and reduce login frequency.

Closes #123
```

```
fix(booking): resolve null pointer exception in price calculation

Fixes issue where discount calculation fails when
no discount is applied to the booking.

Fixes #456
```

### 4. Branch Naming Conventions

- `feature/feature-name`: New features
- `bugfix/bug-description`: Bug fixes
- `hotfix/critical-fix`: Urgent fixes
- `docs/documentation-updates`: Documentation changes
- `refactor/code-improvement`: Refactoring

## Code Standards

### Java Code Style

#### Naming Conventions

```java
// Classes: PascalCase
public class VoyageService {}

// Methods: camelCase
public void createVoyage() {}

// Variables: camelCase
private String voyageName;

// Constants: UPPER_SNAKE_CASE
public static final String DEFAULT_STATUS = "ACTIVE";

// Packages: lowercase
package com.voyageconnect.service.impl;
```

#### Method Organization

```java
public class VoyageService {
    
    // Public API methods first
    public Voyage createVoyage(VoyageDto dto) { ... }
    public Voyage updateVoyage(Long id, VoyageDto dto) { ... }
    
    // Private helper methods
    private void validateVoyageData(VoyageDto dto) { ... }
    private Voyage saveVoyage(Voyage voyage) { ... }
    
    // Static factory methods
    public static VoyageService of(VoyageRepository repository) { ... }
}
```

#### Exception Handling

```java
public class VoyageService {
    
    public Voyage createVoyage(VoyageDto dto) {
        try {
            validateVoyageData(dto);
            return saveVoyage(convertToEntity(dto));
        } catch (ValidationException e) {
            throw new BusinessException("Invalid voyage data", e);
        } catch (DataAccessException e) {
            throw new TechnicalException("Database error", e);
        }
    }
}
```

#### Documentation Standards

```java
/**
 * Service for managing voyage operations.
 * 
 * <p>This service provides CRUD operations for voyages, including
 * validation, business logic enforcement, and integration with
 * other services.</p>
 * 
 * @author VoyageConnect Team
 * @version 1.0.0
 * @since 1.0.0
 */
@Service
@Transactional
public class VoyageService {
    
    /**
     * Creates a new voyage with the provided data.
     * 
     * @param voyageDto the voyage data to create
     * @return the created voyage
     * @throws ValidationException if the voyage data is invalid
     * @throws BusinessException if business rules are violated
     */
    @Transactional
    public Voyage createVoyage(VoyageDto voyageDto) {
        // Implementation
    }
}
```

### Spring Boot Best Practices

#### Dependency Injection

```java
// ✅ Preferred: Constructor injection
@Service
public class VoyageService {
    private final VoyageRepository voyageRepository;
    private final DestinationService destinationService;
    
    public VoyageService(VoyageRepository voyageRepository, 
                        DestinationService destinationService) {
        this.voyageRepository = voyageRepository;
        this.destinationService = destinationService;
    }
}

// ❌ Avoid: Field injection
@Service
public class VoyageService {
    @Autowired
    private VoyageRepository voyageRepository;
}
```

#### Configuration Properties

```java
@ConfigurationProperties(prefix = "voyageconnect.booking")
@Component
public class BookingProperties {
    
    private int maxParticipants = 20;
    private Duration cancellationWindow = Duration.ofDays(7);
    
    // Getters and setters
}
```

#### Transaction Management

```java
@Service
@Transactional
public class BookingService {
    
    @Transactional(readOnly = true)
    public List<Booking> findBookingsByUser(User user) {
        return bookingRepository.findByUser(user);
    }
    
    @Transactional
    public Booking createBooking(BookingDto dto) {
        // Transactional operations
    }
    
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void logBookingActivity(Booking booking) {
        // Separate transaction
    }
}
```

## Testing Guidelines

### Test Structure

```
src/test/java/
├── unit/                    # Unit tests
│   └── com/voyageconnect/
│       ├── service/
│       ├── controller/
│       └── repository/
├── integration/             # Integration tests
│   └── com/voyageconnect/
└── e2e/                    # End-to-end tests
    └── com/voyageconnect/
```

### Unit Tests

```java
@ExtendWith(MockitoExtension.class)
class VoyageServiceTest {
    
    @Mock
    private VoyageRepository voyageRepository;
    
    @InjectMocks
    private VoyageServiceImpl voyageService;
    
    @Test
    @DisplayName("Should create voyage when valid data provided")
    void shouldCreateVoyage_WhenValidDataProvided() {
        // Given
        VoyageDto voyageDto = createValidVoyageDto();
        Voyage expectedVoyage = createExpectedVoyage();
        
        when(voyageRepository.save(any(Voyage.class)))
            .thenReturn(expectedVoyage);
        
        // When
        Voyage result = voyageService.createVoyage(voyageDto);
        
        // Then
        assertThat(result).isNotNull();
        assertThat(result.getTitle()).isEqualTo(expectedVoyage.getTitle());
        verify(voyageRepository).save(any(Voyage.class));
    }
    
    @Test
    @DisplayName("Should throw exception when invalid data provided")
    void shouldThrowException_WhenInvalidDataProvided() {
        // Given
        VoyageDto invalidDto = createInvalidVoyageDto();
        
        // When & Then
        assertThatThrownBy(() -> voyageService.createVoyage(invalidDto))
            .isInstanceOf(ValidationException.class)
            .hasMessage("Invalid voyage data");
    }
}
```

### Integration Tests

```java
@SpringBootTest
@Testcontainers
@Transactional
class VoyageIntegrationTest {
    
    @Container
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>(
        "postgres:15-alpine"
    );
    
    @Autowired
    private VoyageService voyageService;
    
    @Test
    void shouldCreateAndRetrieveVoyage() {
        // Given
        VoyageDto voyageDto = createValidVoyageDto();
        
        // When
        Voyage created = voyageService.createVoyage(voyageDto);
        Optional<Voyage> retrieved = voyageService.findById(created.getId());
        
        // Then
        assertThat(retrieved).isPresent();
        assertThat(retrieved.get().getTitle()).isEqualTo(voyageDto.getTitle());
    }
}
```

### Test Coverage Requirements

- **Minimum coverage**: 60% for new code
- **Target coverage**: 80% for critical components
- **Critical paths**: 100% coverage required

```bash
# Run tests with coverage
mvn clean test jacoco:report

# Check coverage report
open target/site/jacoco/index.html

# Enforce coverage threshold
mvn jacoco:check
```

## Documentation

### Code Documentation

- All public classes and methods must have JavaDoc
- Complex algorithms need inline comments
- Business rules should be documented

### API Documentation

- Use OpenAPI annotations for REST endpoints
- Document all request/response formats
- Include example requests and responses

```java
@RestController
@RequestMapping("/api/v1/voyages")
@Tag(name = "Voyage Management", description = "API for managing voyages")
public class VoyageController {
    
    @PostMapping
    @Operation(summary = "Create a new voyage")
    @ApiResponse(responseCode = "201", description = "Voyage created successfully")
    @ApiResponse(responseCode = "400", description = "Invalid input data")
    public ResponseEntity<VoyageDto> createVoyage(
        @Valid @RequestBody VoyageCreateDto dto) {
        // Implementation
    }
}
```

### README Updates

- Update README.md for new features
- Include installation and usage instructions
- Add troubleshooting sections for common issues

## Pull Request Process

### Before Submitting

1. **Code Quality**: Run all quality checks
2. **Tests**: Ensure all tests pass
3. **Documentation**: Update relevant documentation
4. **Changelog**: Add entry to CHANGELOG.md

```bash
# Pre-commit checks
mvn clean test checkstyle:check spotbugs:check pmd:check
```

### Pull Request Template

```markdown
## Description
Brief description of changes and motivation.

## Type of Change
- [ ] Bug fix
- [ ] New feature
- [ ] Breaking change
- [ ] Documentation update

## Testing
- [ ] Unit tests added/updated
- [ ] Integration tests added/updated
- [ ] Manual testing completed

## Checklist
- [ ] Code follows style guidelines
- [ ] Self-review completed
- [ ] Documentation updated
- [ ] Tests pass locally
- [ ] No breaking changes (or documented)

## Screenshots (if applicable)
Add screenshots for UI changes.

## Additional Notes
Any additional context or considerations.
```

### PR Requirements

- **Title**: Clear and descriptive
- **Description**: Detailed explanation of changes
- **Tests**: All tests must pass
- **Reviews**: At least one approval required
- **CI/CD**: All checks must pass

## Code Review Process

### Review Guidelines

1. **Functionality**: Does the code work as intended?
2. **Design**: Is the solution well-designed?
3. **Performance**: Are there performance implications?
4. **Security**: Are there security concerns?
5. **Testing**: Are tests comprehensive?
6. **Documentation**: Is documentation adequate?

### Review Checklist

- [ ] Code follows project standards
- [ ] Tests are comprehensive and passing
- [ ] Error handling is appropriate
- [ ] Security considerations are addressed
- [ ] Performance implications are considered
- [ ] Documentation is updated
- [ ] No breaking changes (or documented)

### Review Process

1. **Author**: Submit PR with description
2. **Reviewers**: Provide constructive feedback
3. **Author**: Address feedback promptly
4. **Maintainer**: Approve and merge when ready

## Release Process

### Version Management

- **Semantic Versioning**: MAJOR.MINOR.PATCH
- **Release Branches**: `release/x.y.z`
- **Hotfixes**: `hotfix/description`

### Release Checklist

1. **Code Quality**: All quality checks pass
2. **Tests**: Full test suite passes
3. **Documentation**: Updated and complete
4. **Changelog**: Updated with all changes
5. **Security**: Security scan passes
6. **Performance**: Performance tests pass

### Release Steps

```bash
# Create release branch
git checkout -b release/1.2.0

# Update version numbers
mvn versions:set -DnewVersion=1.2.0

# Run full test suite
mvn clean verify

# Tag release
git tag -a v1.2.0 -m "Release version 1.2.0"

# Merge to main
git checkout main
git merge release/1.2.0

# Deploy
./scripts/deploy.sh production
```

## Getting Help

### Resources

- **Documentation**: [Project Wiki](https://github.com/voyageconnect/voyageconnect/wiki)
- **Issues**: [GitHub Issues](https://github.com/voyageconnect/voyageconnect/issues)
- **Discussions**: [GitHub Discussions](https://github.com/voyageconnect/voyageconnect/discussions)

### Contact

- **Maintainers**: @voyageconnect/core-team
- **Email**: dev@voyageconnect.com
- **Slack**: #voyageconnect-dev

## Code of Conduct

Please read and follow our [Code of Conduct](CODE_OF_CONDUCT.md) to ensure a welcoming and inclusive environment for all contributors.

---

Thank you for contributing to VoyageConnect! Your contributions help make this project better for everyone. 🚀
