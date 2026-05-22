package com.example.test_java_api.domains.Project.controllers;

import com.example.test_java_api.domains.Project.DTOs.ProjectFilter;
import com.example.test_java_api.domains.Project.DTOs.ProjectReportResponse;
import com.example.test_java_api.domains.Project.DTOs.ProjectResponse;
import com.example.test_java_api.domains.Project.mappers.ProjectModelMapper;
import com.example.test_java_api.domains.Project.services.ProjectReportService;
import com.example.test_java_api.domains.Project.services.ProjectService;
import com.example.test_java_api.infra.DTOs.ErrorResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/projects")
@RequiredArgsConstructor
@Tag(name = "Projects", description = "Listagem de projetos")
@SecurityRequirement(name = "bearerAuth")
public class ProjectsController {
    private final ProjectService projectService;
    private final ProjectModelMapper projectModelMapper;
    private final ProjectReportService projectReportService;

    @GetMapping()
    @Operation(
            summary = "Listar projetos",
            description = "Retorna uma lista paginada de projetos com suporte a filtros."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Lista retornada com sucesso"),
            @ApiResponse(responseCode = "401", description = "Não autorizado", content = @Content(
                    mediaType = "application/json",
                    schema = @Schema(implementation = ErrorResponse.class)
            ))
    })
    public ResponseEntity<Page<ProjectResponse>> findAll(
            @ModelAttribute ProjectFilter filter,
            @Parameter(description = "Número da página (começa em 0)", example = "0")
            @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Quantidade de itens por página", example = "10")
            @RequestParam(defaultValue = "10") int size,
            @Parameter(description = "Campo para ordenação", example = "createdAt")
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @Parameter(description = "Direção da ordenação: asc ou desc", example = "desc")
            @RequestParam(defaultValue = "desc") String sortDir
    ) {
        return ResponseEntity.status(HttpStatus.OK).body(projectModelMapper.pageProjectToPageProjectResponse(projectService.findAll(filter, page, size, sortBy, sortDir)));
    }

    @GetMapping("/report")
    @PreAuthorize("@userAuthorizationService.isManager(authentication)")
    @Operation(
            summary = "Relatório de projetos",
            description = "Retorna relatório com quantidade por status, total orçado, média de duração e total de membros únicos."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Relatório gerado com sucesso"),
            @ApiResponse(responseCode = "401", description = "Não autorizado", content = @Content(
                    mediaType = "application/json",
                    schema = @Schema(implementation = ErrorResponse.class)
            )),
            @ApiResponse(responseCode = "403", description = "Apenas gerentes podem acessar o relatório", content = @Content(
                    mediaType = "application/json",
                    schema = @Schema(implementation = ErrorResponse.class)
            ))
    })
    public ResponseEntity<ProjectReportResponse> getReport() {
        return ResponseEntity.ok(projectReportService.generateReport());
    }
}