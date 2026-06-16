package com.soldealegria.auth_service.controller;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.hateoas.CollectionModel;
import org.springframework.hateoas.EntityModel;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.lang.NonNull;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.soldealegria.auth_service.config.ErrorResponse;
import com.soldealegria.auth_service.dto.AuthResponse;
import com.soldealegria.auth_service.dto.LoginRequest;
import com.soldealegria.auth_service.dto.UsuarioResponse;
import com.soldealegria.auth_service.model.Usuario;
import com.soldealegria.auth_service.service.AuthService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/auth")
@Tag(name = "Auth", description = "Operaciones de registro, login y consulta de usuarios")
public class AuthController {

    @Autowired
    private AuthService authService;

    @Operation(summary = "Registrar usuario", description = "Registra un usuario con password encriptada")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "201", description = "Usuario registrado correctamente",
                     content = @Content(schema = @Schema(implementation = UsuarioResponse.class))),
        @ApiResponse(responseCode = "400", description = "Datos invalidos o correo duplicado",
                     content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    @PostMapping("/registrar")
    public ResponseEntity<EntityModel<UsuarioResponse>> registrar(@NonNull @Valid @RequestBody Usuario usuario) {
        Usuario nuevo = authService.registrar(usuario);
        return ResponseEntity.status(HttpStatus.CREATED).body(toModel(nuevo));
    }

    @Operation(summary = "Iniciar sesion", description = "Valida credenciales y devuelve un token JWT")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Login correcto",
                     content = @Content(schema = @Schema(implementation = AuthResponse.class))),
        @ApiResponse(responseCode = "400", description = "Datos invalidos",
                     content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
        @ApiResponse(responseCode = "401", description = "Credenciales invalidas",
                     content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@NonNull @Valid @RequestBody LoginRequest request) {
        return ResponseEntity.ok(authService.login(request));
    }

    @Operation(summary = "Listar usuarios", description = "Devuelve usuarios registrados sin exponer passwords")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Usuarios listados correctamente")
    })
    @GetMapping("/usuarios")
    public CollectionModel<EntityModel<UsuarioResponse>> listarUsuarios() {
        List<EntityModel<UsuarioResponse>> usuarios = authService.listarUsuarios().stream()
                .map(this::toModel)
                .collect(Collectors.toList());

        return CollectionModel.of(usuarios,
                linkTo(methodOn(AuthController.class).listarUsuarios()).withSelfRel());
    }

    @Operation(summary = "Buscar usuario por id", description = "Devuelve un usuario sin exponer su password")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Usuario encontrado",
                     content = @Content(schema = @Schema(implementation = UsuarioResponse.class))),
        @ApiResponse(responseCode = "404", description = "No se encontro usuario con ese id",
                     content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    @GetMapping("/usuarios/{id}")
    public EntityModel<UsuarioResponse> obtenerUsuario(@NonNull @PathVariable Long id) {
        return toModel(authService.obtenerPorId(id));
    }

    private EntityModel<UsuarioResponse> toModel(Usuario usuario) {
        UsuarioResponse response = UsuarioResponse.from(usuario);
        Long id = usuario.getIdUsuario();

        return EntityModel.of(response,
                linkTo(methodOn(AuthController.class).obtenerUsuario(id)).withSelfRel(),
                linkTo(methodOn(AuthController.class).listarUsuarios()).withRel("usuarios"));
    }
}
