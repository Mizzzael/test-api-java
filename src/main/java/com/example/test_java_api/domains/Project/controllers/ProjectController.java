package com.example.test_java_api.domains.Project.controllers;

import com.example.test_java_api.domains.Project.DTOs.NewProject;
import com.example.test_java_api.domains.Project.DTOs.ProjectResponse;
import com.example.test_java_api.domains.Project.mappers.ProjectModelMapper;
import com.example.test_java_api.domains.Project.models.Project;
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
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/project")
@RequiredArgsConstructor
@Tag(name = "Projects", description = "Gerenciamento de projetos")
@SecurityRequirement(name = "bearerAuth")
public class ProjectController {
    private final ProjectService projectService;
    private final ProjectModelMapper projectModelMapper;

    @PostMapping()
    @PreAuthorize("@userAuthorizationService.isManager(authentication)")
    @Operation(
            summary = "Criar projeto",
            description = "Cria um novo projeto. Apenas gerentes podem executar essa ação."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Projeto criado com sucesso"),
            @ApiResponse(responseCode = "400", description = "Dados inválidos", content = @Content(
                    mediaType = "application/json",
                    schema = @Schema(implementation = ErrorResponse.class)
            )),
            @ApiResponse(responseCode = "401", description = "Não autorizado", content = @Content(
                    mediaType = "application/json",
                    schema = @Schema(implementation = ErrorResponse.class)
            )),
            @ApiResponse(responseCode = "403", description = "Apenas gerentes podem criar projetos", content = @Content(
                    mediaType = "application/json",
                    schema = @Schema(implementation = ErrorResponse.class)
            ))
    })
    public ResponseEntity<ProjectResponse> createProject(
            @RequestBody NewProject newProject
    ) {
        Project project = projectService.createProject(newProject);
        return ResponseEntity.status(HttpStatus.CREATED).body(projectModelMapper.projectToProjectResponse(project));
    }

    @PutMapping("/{id}")
    @PreAuthorize("@userAuthorizationService.isManager(authentication)")
    @Operation(
            summary = "Atualizar projeto",
            description = "Atualiza os dados de um projeto existente. Apenas gerentes podem executar essa ação."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Projeto atualizado com sucesso"),
            @ApiResponse(responseCode = "400", description = "Dados inválidos", content = @Content(
                    mediaType = "application/json",
                    schema = @Schema(implementation = ErrorResponse.class)
            )),
            @ApiResponse(responseCode = "401", description = "Não autorizado", content = @Content(
                    mediaType = "application/json",
                    schema = @Schema(implementation = ErrorResponse.class)
            )),
            @ApiResponse(responseCode = "403", description = "Apenas gerentes podem atualizar projetos", content = @Content(
                    mediaType = "application/json",
                    schema = @Schema(implementation = ErrorResponse.class)
            )),
            @ApiResponse(responseCode = "404", description = "Projeto não encontrado", content = @Content(
                    mediaType = "application/json",
                    schema = @Schema(implementation = ErrorResponse.class)
            ))
    })
    public ResponseEntity<ProjectResponse> updateProject(
            @RequestBody NewProject newProject,
            @Parameter(description = "ID do projeto", required = true)
            @PathVariable(name = "id") Long id
    ) {
        Project project = projectService.updateProject(id, newProject);
        return ResponseEntity.status(HttpStatus.OK).body(projectModelMapper.projectToProjectResponse(project));
    }

    @PatchMapping("/{id}/status/{status}")
    @PreAuthorize("@userAuthorizationService.isManager(authentication)")
    @Operation(
            summary = "Alterar status do projeto",
            description = "Altera o status de um projeto. O status deve seguir a ordem: Em análise → Análise realizada → Análise aprovada → Iniciado → Planejado → Em andamento → Encerrado. Apenas gerentes podem executar essa ação."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Status alterado com sucesso"),
            @ApiResponse(responseCode = "401", description = "Não autorizado", content = @Content(
                    mediaType = "application/json",
                    schema = @Schema(implementation = ErrorResponse.class)
            )),
            @ApiResponse(responseCode = "403", description = "Apenas gerentes podem alterar o status", content = @Content(
                    mediaType = "application/json",
                    schema = @Schema(implementation = ErrorResponse.class)
            )),
            @ApiResponse(responseCode = "404", description = "Projeto não encontrado", content = @Content(
                    mediaType = "application/json",
                    schema = @Schema(implementation = ErrorResponse.class)
            ))
    })
    public ResponseEntity<ProjectResponse> changeStatus(
            @Parameter(description = "ID do projeto", required = true)
            @PathVariable(name = "id") Long id,
            @Parameter(description = "Código do novo status (0=Em análise, 1=Análise realizada, 2=Análise aprovada, 3=Iniciado, 4=Planejado, 5=Em andamento, 6=Encerrado, 7=Cancelado)", required = true)
            @PathVariable(name = "status") int status
    ) {
        Project project = projectService.setProjectStatus(id, status);
        return ResponseEntity.status(HttpStatus.OK).body(projectModelMapper.projectToProjectResponse(project));
    }

    @PatchMapping("/{id}/cancel")
    @PreAuthorize("@userAuthorizationService.isManager(authentication)")
    @Operation(
            summary = "Cancelar projeto",
            description = "Cancela um projeto. Apenas gerentes podem executar essa ação."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Projeto cancelado com sucesso"),
            @ApiResponse(responseCode = "401", description = "Não autorizado", content = @Content(
                    mediaType = "application/json",
                    schema = @Schema(implementation = ErrorResponse.class)
            )),
            @ApiResponse(responseCode = "403", description = "Apenas gerentes podem cancelar projetos", content = @Content(
                    mediaType = "application/json",
                    schema = @Schema(implementation = ErrorResponse.class)
            )),
            @ApiResponse(responseCode = "404", description = "Projeto não encontrado", content = @Content(
                    mediaType = "application/json",
                    schema = @Schema(implementation = ErrorResponse.class)
            ))
    })
    public ResponseEntity<ProjectResponse> cancelProject(
            @Parameter(description = "ID do projeto", required = true)
            @PathVariable(name = "id") Long id
    ) {
        Project project = projectService.cancelProject(id);
        return ResponseEntity.status(HttpStatus.OK).body(projectModelMapper.projectToProjectResponse(project));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("@userAuthorizationService.isManager(authentication)")
    @Operation(
            summary = "Deletar projeto",
            description = "Realiza a exclusão lógica de um projeto. Projetos com status Iniciado, Em andamento ou Encerrado não podem ser deletados. Apenas gerentes podem executar essa ação."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Projeto deletado com sucesso"),
            @ApiResponse(responseCode = "401", description = "Não autorizado", content = @Content(
                    mediaType = "application/json",
                    schema = @Schema(implementation = ErrorResponse.class)
            )),
            @ApiResponse(responseCode = "403", description = "Projeto não pode ser deletado no status atual", content = @Content(
                    mediaType = "application/json",
                    schema = @Schema(implementation = ErrorResponse.class)
            )),
            @ApiResponse(responseCode = "404", description = "Projeto não encontrado", content = @Content(
                    mediaType = "application/json",
                    schema = @Schema(implementation = ErrorResponse.class)
            ))
    })
    public ResponseEntity<String> deleteProject(
            @Parameter(description = "ID do projeto", required = true)
            @PathVariable(name = "id") Long id
    ) {
        projectService.deleteProject(id);
        return ResponseEntity.status(HttpStatus.OK).body("success");
    }
}