package com.mangelos.mangelos_api.service;

import com.mangelos.mangelos_api.model.User;
import com.mangelos.mangelos_api.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder; // Importar

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any; // Para any(String.class), any(User.class)
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock // Mock del repositorio
    private UserRepository userRepositoryMock;

    @Mock // Mock del encriptador
    private PasswordEncoder passwordEncoderMock;

    @InjectMocks // Instancia real del servicio con los mocks inyectados
    private UserService userService;

    private User user1;
    private User user2;

    @BeforeEach
    void setUp() {
        user1 = new User();
        user1.setId(1L);
        user1.setNombre("Usuario Uno");
        user1.setEmail("uno@test.com");
        user1.setPassword("hashedPassword1"); // Simula contraseña ya encriptada en BD
        user1.setRol("cliente");
        user1.setEstado("activo");

        user2 = new User();
        user2.setId(2L);
        user2.setNombre("Usuario Dos");
        user2.setEmail("dos@test.com");
        user2.setPassword("hashedPassword2");
        user2.setRol("vendedor");
        user2.setEstado("activo");
    }

    // --- TEST 1: Probar getAllUsers ---
    @Test
    void whenGetAllUsers_thenReturnUserList() {
        // Arrange
        when(userRepositoryMock.findAll()).thenReturn(Arrays.asList(user1, user2));

        // Act
        List<User> users = userService.getAllUsers();

        // Assert
        assertNotNull(users);
        assertEquals(2, users.size());
        assertEquals("Usuario Uno", users.get(0).getNombre());
        verify(userRepositoryMock, times(1)).findAll();
    }

    // --- TEST 2: Probar createUser (verifica encriptación) ---
    @Test
    void givenNewUser_whenCreateUser_thenEncryptPasswordAndSave() {
        // Arrange
        User newUser = new User();
        newUser.setNombre("Nuevo Usuario");
        newUser.setEmail("nuevo@test.com");
        newUser.setPassword("plainPassword"); // Contraseña sin encriptar
        newUser.setRol("cliente");

        String encryptedPassword = "encryptedPassword123";

        // Configura el mock del encriptador: cuando se llame a encode() con "plainPassword", devuelve "encryptedPassword123"
        when(passwordEncoderMock.encode("plainPassword")).thenReturn(encryptedPassword);

        // Configura el mock del repo: cuando se llame a save() con CUALQUIER User, simula que lo guarda y le asigna ID
        when(userRepositoryMock.save(any(User.class))).thenAnswer(invocation -> {
            User u = invocation.getArgument(0);
            u.setId(3L); // Asigna un ID simulado
            return u;
        });

        // Act
        User savedUser = userService.createUser(newUser);

        // Assert
        assertNotNull(savedUser);
        assertNotNull(savedUser.getId());
        assertEquals(encryptedPassword, savedUser.getPassword()); // Verifica que la contraseña guardada sea la encriptada
        assertEquals("Nuevo Usuario", savedUser.getNombre());

        // Verifica que se llamó a encode() 1 vez con la contraseña original
        verify(passwordEncoderMock, times(1)).encode("plainPassword");
        // Verifica que se llamó a save() 1 vez
        verify(userRepositoryMock, times(1)).save(any(User.class));
    }

    // --- TEST 3: Probar deleteUser (cuando el usuario existe) ---
    @Test
    void givenExistingUserId_whenDeleteUser_thenReturnTrueAndDelete() {
        // Arrange
        Long userIdToDelete = 1L;
        // Simula que el usuario sí existe
        when(userRepositoryMock.existsById(userIdToDelete)).thenReturn(true);
        // No necesitamos mockear deleteById (es void), solo verificaremos que se llame

        // Act
        boolean result = userService.deleteUser(userIdToDelete);

        // Assert
        assertTrue(result); // Debe devolver true porque existía
        verify(userRepositoryMock, times(1)).existsById(userIdToDelete); // Verifica la comprobación
        verify(userRepositoryMock, times(1)).deleteById(userIdToDelete); // Verifica que se llamó a delete
    }

    // --- (Opcional) TEST 4: Probar deleteUser (cuando el usuario NO existe) ---
     @Test
     void givenNonExistingUserId_whenDeleteUser_thenReturnFalseAndNotDelete() {
         // Arrange
         Long userIdToDelete = 99L;
         // Simula que el usuario NO existe
         when(userRepositoryMock.existsById(userIdToDelete)).thenReturn(false);

         // Act
         boolean result = userService.deleteUser(userIdToDelete);

         // Assert
         assertFalse(result); // Debe devolver false porque no existía
         verify(userRepositoryMock, times(1)).existsById(userIdToDelete); // Verifica la comprobación
         verify(userRepositoryMock, never()).deleteById(userIdToDelete); // Verifica que NO se llamó a delete
     }
}