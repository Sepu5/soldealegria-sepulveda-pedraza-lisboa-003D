package com.soldealegria.auth_service.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.server.ResponseStatusException;

import com.soldealegria.auth_service.dto.AuthResponse;
import com.soldealegria.auth_service.dto.LoginRequest;
import com.soldealegria.auth_service.model.Usuario;
import com.soldealegria.auth_service.repository.UsuarioRepository;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UsuarioRepository usuarioRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtService jwtService;

    @InjectMocks
    private AuthService authService;

    @Test
    @DisplayName("Deberia registrar un usuario nuevo como CLIENTE con password encriptada")
    void registrarUsuarioNuevoTest() {
        Usuario usuario = crearUsuarioBase();

        when(usuarioRepository.existsByCorreo("usuario@soldealegria.cl")).thenReturn(false);
        when(passwordEncoder.encode("clave123")).thenReturn("password-encriptada");
        when(usuarioRepository.save(any(Usuario.class))).thenAnswer(invocation -> {
            Usuario guardado = invocation.getArgument(0);
            guardado.setIdUsuario(1L);
            return guardado;
        });

        Usuario resultado = authService.registrar(usuario);

        assertNotNull(resultado);
        assertEquals(1L, resultado.getIdUsuario());
        assertEquals("password-encriptada", resultado.getPassword());
        assertEquals("CLIENTE", resultado.getRol());
        verify(passwordEncoder, times(1)).encode("clave123");
        verify(usuarioRepository, times(1)).save(usuario);
    }

    @Test
    @DisplayName("Deberia rechazar registro cuando el correo ya existe")
    void registrarUsuarioDuplicadoTest() {
        Usuario usuario = crearUsuarioBase();

        when(usuarioRepository.existsByCorreo("usuario@soldealegria.cl")).thenReturn(true);

        ResponseStatusException ex = assertThrows(
                ResponseStatusException.class,
                () -> authService.registrar(usuario));

        assertEquals(HttpStatus.BAD_REQUEST, ex.getStatusCode());
        verify(usuarioRepository, never()).save(any(Usuario.class));
    }

    @Test
    @DisplayName("Deberia iniciar sesion y devolver token cuando las credenciales son correctas")
    void loginCorrectoTest() {
        Usuario usuario = crearUsuarioBase();
        usuario.setPassword("password-encriptada");
        LoginRequest request = new LoginRequest("usuario@soldealegria.cl", "clave123");

        when(usuarioRepository.findByCorreo("usuario@soldealegria.cl")).thenReturn(Optional.of(usuario));
        when(passwordEncoder.matches("clave123", "password-encriptada")).thenReturn(true);
        when(jwtService.generarToken("usuario@soldealegria.cl", "ADMIN")).thenReturn("token-generado");

        AuthResponse resultado = authService.login(request);

        assertEquals("token-generado", resultado.getToken());
        assertEquals("Bearer", resultado.getTipoToken());
        assertEquals("usuario@soldealegria.cl", resultado.getCorreo());
        assertEquals("ADMIN", resultado.getRol());
    }

    @Test
    @DisplayName("Deberia rechazar login si el usuario no existe")
    void loginUsuarioNoExistenteTest() {
        LoginRequest request = new LoginRequest("usuario@soldealegria.cl", "clave123");

        when(usuarioRepository.findByCorreo("usuario@soldealegria.cl")).thenReturn(Optional.empty());

        ResponseStatusException ex = assertThrows(
                ResponseStatusException.class,
                () -> authService.login(request));

        assertEquals(HttpStatus.UNAUTHORIZED, ex.getStatusCode());
        verify(jwtService, never()).generarToken(any(), any());
    }

    @Test
    @DisplayName("Deberia rechazar login si la password es incorrecta")
    void loginPasswordIncorrectaTest() {
        Usuario usuario = crearUsuarioBase();
        usuario.setPassword("password-encriptada");
        LoginRequest request = new LoginRequest("usuario@soldealegria.cl", "clave-incorrecta");

        when(usuarioRepository.findByCorreo("usuario@soldealegria.cl")).thenReturn(Optional.of(usuario));
        when(passwordEncoder.matches("clave-incorrecta", "password-encriptada")).thenReturn(false);

        ResponseStatusException ex = assertThrows(
                ResponseStatusException.class,
                () -> authService.login(request));

        assertEquals(HttpStatus.UNAUTHORIZED, ex.getStatusCode());
        verify(jwtService, never()).generarToken(any(), any());
    }

    private Usuario crearUsuarioBase() {
        Usuario usuario = new Usuario();
        usuario.setNombre("Leandro");
        usuario.setCorreo("usuario@soldealegria.cl");
        usuario.setPassword("clave123");
        usuario.setRol("ADMIN");
        return usuario;
    }
}
