package com.voyageconnect.service;

import com.voyageconnect.entity.Role;
import com.voyageconnect.entity.User;
import com.voyageconnect.exception.*;
import com.voyageconnect.repository.UserRepository;
import com.voyageconnect.repository.RoleRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDateTime;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * Tests unitaires pour UserService.
 * 
 * @author VoyageConnect Team
 * @version 1.0.0
 */
@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private RoleRepository roleRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UserServiceImpl userService;

    private User testUser;
    private Role clientRole;
    private Set<Role> roles;

    @BeforeEach
    void setUp() {
        // Créer un rôle de test
        clientRole = new Role();
        clientRole.setId(1L);
        clientRole.setName("CLIENT");
        clientRole.setDescription("Client role");
        clientRole.setIsActive(true);
        roles = new HashSet<>();
        roles.add(clientRole);

        // Créer un utilisateur de test
        testUser = new User();
        testUser.setId(1L);
        testUser.setUsername("testuser");
        testUser.setEmail("test@example.com");
        testUser.setPassword("encodedPassword");
        testUser.setFirstName("Test");
        testUser.setLastName("User");
        testUser.setPhoneNumber("+33612345678");
        testUser.setIsActive(true);
        testUser.setEmailVerified(true);
        testUser.setRoles(roles);
        testUser.setCreatedAt(LocalDateTime.now());
        testUser.setUpdatedAt(LocalDateTime.now());
    }

    @Test
    void createUser_ShouldReturnCreatedUser_WhenValidUser() {
        // Given
        User newUser = new User();
        newUser.setUsername("newuser");
        newUser.setEmail("newuser@example.com");
        newUser.setPassword("password123");
        newUser.setFirstName("New");
        newUser.setLastName("User");
        newUser.setPhoneNumber("+33687654321");

        when(userRepository.existsByUsername("newuser")).thenReturn(false);
        when(userRepository.existsByEmail("newuser@example.com")).thenReturn(false);
        when(roleRepository.findByName("CLIENT")).thenReturn(Optional.of(clientRole));
        when(passwordEncoder.encode("password123")).thenReturn("encodedPassword");
        when(userRepository.save(any(User.class))).thenReturn(testUser);

        // When
        User result = userService.createUser(newUser);

        // Then
        assertNotNull(result);
        assertEquals("testuser", result.getUsername());
        verify(userRepository).save(any(User.class));
        verify(passwordEncoder).encode("password123");
    }

    @Test
    void createUser_ShouldThrowDuplicateResourceException_WhenUsernameExists() {
        // Given
        User newUser = new User();
        newUser.setUsername("testuser");
        newUser.setEmail("newuser@example.com");

        when(userRepository.existsByUsername("testuser")).thenReturn(true);

        // When & Then
        DuplicateResourceException exception = assertThrows(
                DuplicateResourceException.class,
                () -> userService.createUser(newUser)
        );
        assertEquals("User", exception.getResourceName());
        assertEquals("username", exception.getFieldName());
        assertEquals("testuser", exception.getFieldValue());
    }

    @Test
    void createUser_ShouldThrowDuplicateResourceException_WhenEmailExists() {
        // Given
        User newUser = new User();
        newUser.setUsername("newuser");
        newUser.setEmail("test@example.com");

        when(userRepository.existsByUsername("newuser")).thenReturn(false);
        when(userRepository.existsByEmail("test@example.com")).thenReturn(true);

        // When & Then
        DuplicateResourceException exception = assertThrows(
                DuplicateResourceException.class,
                () -> userService.createUser(newUser)
        );
        assertEquals("User", exception.getResourceName());
        assertEquals("email", exception.getFieldName());
        assertEquals("test@example.com", exception.getFieldValue());
    }

    @Test
    void updateUser_ShouldReturnUpdatedUser_WhenValidUpdate() {
        // Given
        Long userId = 1L;
        User updateDetails = new User();
        updateDetails.setFirstName("Updated");
        updateDetails.setLastName("Name");
        updateDetails.setPhoneNumber("+33699999999");

        when(userRepository.findById(userId)).thenReturn(Optional.of(testUser));
        when(userRepository.save(testUser)).thenReturn(testUser);

        // When
        User result = userService.updateUser(userId, updateDetails);

        // Then
        assertNotNull(result);
        assertEquals("Updated", result.getFirstName());
        assertEquals("Name", result.getLastName());
        assertEquals("+33699999999", result.getPhoneNumber());
        verify(userRepository).save(testUser);
    }

    @Test
    void updateUser_ShouldThrowResourceNotFoundException_WhenUserNotFound() {
        // Given
        Long userId = 999L;
        User updateDetails = new User();

        when(userRepository.findById(userId)).thenReturn(Optional.empty());

        // When & Then
        ResourceNotFoundException exception = assertThrows(
                ResourceNotFoundException.class,
                () -> userService.updateUser(userId, updateDetails)
        );
        assertEquals("User", exception.getResourceName());
        assertEquals(userId, exception.getResourceId());
    }

    @Test
    void findUserById_ShouldReturnUser_WhenUserExists() {
        // Given
        Long userId = 1L;
        when(userRepository.findById(userId)).thenReturn(Optional.of(testUser));

        // When
        Optional<User> result = userService.findUserById(userId);

        // Then
        assertTrue(result.isPresent());
        assertEquals(testUser, result.get());
    }

    @Test
    void findUserById_ShouldReturnEmpty_WhenUserNotFound() {
        // Given
        Long userId = 999L;
        when(userRepository.findById(userId)).thenReturn(Optional.empty());

        // When
        Optional<User> result = userService.findUserById(userId);

        // Then
        assertFalse(result.isPresent());
    }

    @Test
    void findUserByUsername_ShouldReturnUser_WhenUserExists() {
        // Given
        String username = "testuser";
        when(userRepository.findByUsername(username)).thenReturn(Optional.of(testUser));

        // When
        Optional<User> result = userService.findUserByUsername(username);

        // Then
        assertTrue(result.isPresent());
        assertEquals(testUser, result.get());
    }

    @Test
    void findUserByEmail_ShouldReturnUser_WhenUserExists() {
        // Given
        String email = "test@example.com";
        when(userRepository.findByEmail(email)).thenReturn(Optional.of(testUser));

        // When
        Optional<User> result = userService.findUserByEmail(email);

        // Then
        assertTrue(result.isPresent());
        assertEquals(testUser, result.get());
    }

    @Test
    void findAllUsers_ShouldReturnPageOfUsers() {
        // Given
        Pageable pageable = PageRequest.of(0, 10);
        List<User> users = Arrays.asList(testUser);
        Page<User> userPage = new PageImpl<>(users, pageable, 1);

        when(userRepository.findAll(pageable)).thenReturn(userPage);

        // When
        Page<User> result = userService.findAllUsers(pageable);

        // Then
        assertNotNull(result);
        assertEquals(1, result.getContent().size());
        assertEquals(testUser, result.getContent().get(0));
    }

    @Test
    void deleteUser_ShouldDeleteUser_WhenUserExists() {
        // Given
        Long userId = 1L;
        when(userRepository.findById(userId)).thenReturn(Optional.of(testUser));
        doNothing().when(userRepository).delete(testUser);

        // When
        userService.deleteUser(userId);

        // Then
        verify(userRepository).delete(testUser);
    }

    @Test
    void deleteUser_ShouldThrowResourceNotFoundException_WhenUserNotFound() {
        // Given
        Long userId = 999L;
        when(userRepository.findById(userId)).thenReturn(Optional.empty());

        // When & Then
        ResourceNotFoundException exception = assertThrows(
                ResourceNotFoundException.class,
                () -> userService.deleteUser(userId)
        );
        assertEquals("User", exception.getResourceName());
        assertEquals(userId, exception.getResourceId());
    }

    @Test
    void changePassword_ShouldUpdatePassword_WhenValidRequest() {
        // Given
        Long userId = 1L;
        String currentPassword = "oldPassword";
        String newPassword = "newPassword123";

        when(userRepository.findById(userId)).thenReturn(Optional.of(testUser));
        when(passwordEncoder.matches(currentPassword, testUser.getPassword())).thenReturn(true);
        when(passwordEncoder.encode(newPassword)).thenReturn("newEncodedPassword");
        when(userRepository.save(testUser)).thenReturn(testUser);

        // When
        userService.changePassword(userId, currentPassword, newPassword);

        // Then
        verify(passwordEncoder).encode(newPassword);
        verify(userRepository).save(testUser);
    }

    @Test
    void changePassword_ShouldThrowBusinessRuleException_WhenCurrentPasswordIncorrect() {
        // Given
        Long userId = 1L;
        String currentPassword = "wrongPassword";
        String newPassword = "newPassword123";

        when(userRepository.findById(userId)).thenReturn(Optional.of(testUser));
        when(passwordEncoder.matches(currentPassword, testUser.getPassword())).thenReturn(false);

        // When & Then
        BusinessRuleException exception = assertThrows(
                BusinessRuleException.class,
                () -> userService.changePassword(userId, currentPassword, newPassword)
        );
        assertEquals("Le mot de passe actuel est incorrect", exception.getMessage());
    }

    @Test
    void activateUser_ShouldActivateUser_WhenUserExists() {
        // Given
        Long userId = 1L;
        testUser.setIsActive(false);
        when(userRepository.findById(userId)).thenReturn(Optional.of(testUser));
        when(userRepository.save(testUser)).thenReturn(testUser);

        // When
        User result = userService.activateUser(userId, true);

        // Then
        assertTrue(result.getIsActive());
        verify(userRepository).save(testUser);
    }

    @Test
    void searchUsers_ShouldReturnMatchingUsers() {
        // Given
        String searchTerm = "test";
        List<User> users = Arrays.asList(testUser);
        when(userRepository.searchUsers(searchTerm)).thenReturn(users);

        // When
        List<User> result = userService.searchUsers(searchTerm);

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(testUser, result.get(0));
    }

    @Test
    void isUsernameAvailable_ShouldReturnTrue_WhenUsernameNotExists() {
        // Given
        String username = "newuser";
        when(userRepository.existsByUsername(username)).thenReturn(false);

        // When
        boolean result = userService.isUsernameAvailable(username);

        // Then
        assertTrue(result);
    }

    @Test
    void isUsernameAvailable_ShouldReturnFalse_WhenUsernameExists() {
        // Given
        String username = "testuser";
        when(userRepository.existsByUsername(username)).thenReturn(true);

        // When
        boolean result = userService.isUsernameAvailable(username);

        // Then
        assertFalse(result);
    }

    @Test
    void isEmailAvailable_ShouldReturnTrue_WhenEmailNotExists() {
        // Given
        String email = "newuser@example.com";
        when(userRepository.existsByEmail(email)).thenReturn(false);

        // When
        boolean result = userService.isEmailAvailable(email);

        // Then
        assertTrue(result);
    }

    @Test
    void isEmailAvailable_ShouldReturnFalse_WhenEmailExists() {
        // Given
        String email = "test@example.com";
        when(userRepository.existsByEmail(email)).thenReturn(true);

        // When
        boolean result = userService.isEmailAvailable(email);

        // Then
        assertFalse(result);
    }

    @Test
    void addRoleToUser_ShouldAddRole_WhenUserAndRoleExist() {
        // Given
        Long userId = 1L;
        Long roleId = 2L;
        Role adminRole = new Role();
        adminRole.setId(roleId);
        adminRole.setName("ADMIN");

        when(userRepository.findById(userId)).thenReturn(Optional.of(testUser));
        when(roleRepository.findById(roleId)).thenReturn(Optional.of(adminRole));
        when(userRepository.save(testUser)).thenReturn(testUser);

        // When
        User result = userService.addRoleToUser(userId, roleId);

        // Then
        assertNotNull(result);
        assertTrue(result.getRoles().stream().anyMatch(r -> r.getId().equals(roleId)));
        verify(userRepository).save(testUser);
    }

    @Test
    void removeRoleFromUser_ShouldRemoveRole_WhenUserAndRoleExist() {
        // Given
        Long userId = 1L;
        Long roleId = 1L;

        when(userRepository.findById(userId)).thenReturn(Optional.of(testUser));
        when(userRepository.save(testUser)).thenReturn(testUser);

        // When
        User result = userService.removeRoleFromUser(userId, roleId);

        // Then
        assertNotNull(result);
        assertFalse(result.getRoles().stream().anyMatch(r -> r.getId().equals(roleId)));
        verify(userRepository).save(testUser);
    }
}
