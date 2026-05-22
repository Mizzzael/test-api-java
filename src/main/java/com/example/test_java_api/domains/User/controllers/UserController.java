package com.example.test_java_api.domains.User.controllers;

import com.example.test_java_api.domains.User.services.UserService;
import org.springframework.data.domain.Page;
import com.example.test_java_api.domains.User.DTOs.UserFilter;
import com.example.test_java_api.domains.User.DTOs.UserResponse;
import com.example.test_java_api.domains.User.mappers.UserModelMapper;
import com.example.test_java_api.domains.User.models.User;
import com.example.test_java_api.infra.DTOs.ErrorResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequestMapping("/profile")
@RequiredArgsConstructor
@Tag(name = "Profile", description = "Dados do usuário autenticado")
@SecurityRequirement(name = "bearerAuth")
@Transactional
public class UserController {
    private final UserModelMapper userModelMapper;
    private final UserService userService;

    @GetMapping("/me")
    @Operation(
            summary = "Meu perfil",
            description = "Retorna os dados do usuário autenticado."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Dados retornados com sucesso"),
            @ApiResponse(responseCode = "401", description = "Não autorizado", content = @Content(
                    mediaType = "application/json",
                    schema = @Schema(implementation = ErrorResponse.class)
            ))
    })
    public ResponseEntity<UserResponse> getMe(@AuthenticationPrincipal User user) {
        UserResponse response = userModelMapper.toResponse(user);
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    @GetMapping("/users")
    @PreAuthorize("@userAuthorizationService.isManager(authentication)")
    @Operation(
            summary = "Lista de usuários;",
            description = "Retorna a lista com todos os usuário. Somente gerentes podem acessar esse endpoint."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Lista de usuários."),
            @ApiResponse(responseCode = "401", description = "Não autorizado", content = @Content(
                    mediaType = "application/json",
                    schema = @Schema(implementation = ErrorResponse.class)
            ))
    })
    public ResponseEntity<Page<UserResponse>> getAll(
            @ModelAttribute UserFilter filter,
            @Parameter(description = "Número da página (começa em 0)", example = "0")
            @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Quantidade de itens por página", example = "10")
            @RequestParam(defaultValue = "10") int size,
            @Parameter(description = "Campo para ordenação", example = "createdAt")
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @Parameter(description = "Direção da ordenação: asc ou desc", example = "desc")
            @RequestParam(defaultValue = "desc") String sortDir
    ) {
        Page<User> users = userService.findAll(filter, page, size, sortBy, sortDir);
        Page<UserResponse> response = userModelMapper.toPageResponse(users);
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }
}