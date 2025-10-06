package com.example.backend;

import com.example.ejb.Beneficio;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/v1/beneficios")
@CrossOrigin(origins = "*")
@Tag(name = "Benefícios", description = "API para gerenciamento de benefícios com integração EJB")
public class BeneficioController {

    @Autowired
    private BeneficioService beneficioService;

    @Operation(
        summary = "Verificar status do módulo EJB",
        description = "Verifica se o módulo EJB está disponível e funcionando corretamente"
    )
    @ApiResponses(value = {
        @ApiResponse(
            responseCode = "200",
            description = "Status verificado com sucesso",
            content = @Content(
                mediaType = MediaType.APPLICATION_JSON_VALUE,
                schema = @Schema(implementation = StatusResponse.class),
                examples = @ExampleObject(
                    name = "Módulo EJB Online",
                    value = "{\"component\":\"bip-teste-integrado-backend-module\",\"status\":\"ONLINE\",\"message\":\"Módulo EJB disponível\"}"
                )
            )
        ),
        @ApiResponse(
            responseCode = "500",
            description = "Erro interno do servidor",
            content = @Content(
                mediaType = MediaType.APPLICATION_JSON_VALUE,
                schema = @Schema(implementation = StatusResponse.class),
                examples = @ExampleObject(
                    name = "Erro",
                    value = "{\"component\":\"bip-teste-integrado-backend-module\",\"status\":\"ERROR\",\"message\":\"Erro ao verificar status\"}"
                )
            )
        )
    })
    @GetMapping("/status")
    public ResponseEntity<Object> status() {
        try {
            boolean ejbAvailable = beneficioService.isEjbModuleAvailable();
            return ResponseEntity.ok()
                .body(new StatusResponse(
                    "bip-teste-integrado-backend-module",
                    ejbAvailable ? "ONLINE" : "OFFLINE",
                    ejbAvailable ? "Módulo EJB disponível" : "Módulo EJB não disponível"
                ));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(new StatusResponse(
                    "bip-teste-integrado-backend-module",
                    "ERROR",
                    "Erro ao verificar status: " + e.getMessage()
                ));
        }
    }

    @Operation(
        summary = "Listar todos os benefícios",
        description = "Retorna uma lista de todos os benefícios ativos no sistema"
    )
    @ApiResponses(value = {
        @ApiResponse(
            responseCode = "200",
            description = "Lista de benefícios retornada com sucesso",
            content = @Content(
                mediaType = MediaType.APPLICATION_JSON_VALUE,
                schema = @Schema(implementation = Beneficio.class),
                examples = @ExampleObject(
                    name = "Lista de Benefícios",
                    value = "[{\"id\":1,\"nome\":\"Salário\",\"descricao\":\"Salário mensal\",\"valor\":5000.00,\"ativo\":true,\"version\":0},{\"id\":2,\"nome\":\"Aluguel\",\"descricao\":\"Despesa de moradia\",\"valor\":1500.00,\"ativo\":true,\"version\":0}]"
                )
            )
        ),
        @ApiResponse(
            responseCode = "500",
            description = "Erro interno do servidor"
        )
    })
    @GetMapping
    public ResponseEntity<List<Beneficio>> list() {
        try {
            List<Beneficio> beneficios = beneficioService.findAll();
            return ResponseEntity.ok(beneficios);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @Operation(
        summary = "Buscar benefício por ID",
        description = "Retorna um benefício específico baseado no ID fornecido"
    )
    @ApiResponses(value = {
        @ApiResponse(
            responseCode = "200",
            description = "Benefício encontrado com sucesso",
            content = @Content(
                mediaType = MediaType.APPLICATION_JSON_VALUE,
                schema = @Schema(implementation = Beneficio.class),
                examples = @ExampleObject(
                    name = "Benefício Encontrado",
                    value = "{\"id\":1,\"nome\":\"Salário\",\"descricao\":\"Salário mensal\",\"valor\":5000.00,\"ativo\":true,\"version\":0}"
                )
            )
        ),
        @ApiResponse(
            responseCode = "404",
            description = "Benefício não encontrado"
        ),
        @ApiResponse(
            responseCode = "500",
            description = "Erro interno do servidor"
        )
    })
    @GetMapping("/{id}")
    public ResponseEntity<Beneficio> getById(
            @Parameter(description = "ID do benefício a ser buscado", required = true, example = "1")
            @PathVariable Long id) {
        try {
            Optional<Beneficio> beneficio = beneficioService.findById(id);
            return beneficio.map(ResponseEntity::ok)
                          .orElse(ResponseEntity.notFound().build());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @Operation(
        summary = "Criar novo benefício",
        description = "Cria um novo benefício no sistema com os dados fornecidos"
    )
    @ApiResponses(value = {
        @ApiResponse(
            responseCode = "201",
            description = "Benefício criado com sucesso",
            content = @Content(
                mediaType = MediaType.APPLICATION_JSON_VALUE,
                schema = @Schema(implementation = Beneficio.class),
                examples = @ExampleObject(
                    name = "Benefício Criado",
                    value = "{\"id\":1,\"nome\":\"Salário\",\"descricao\":\"Salário mensal\",\"valor\":5000.00,\"ativo\":true,\"version\":0}"
                )
            )
        ),
        @ApiResponse(
            responseCode = "400",
            description = "Dados inválidos fornecidos",
            content = @Content(
                mediaType = MediaType.APPLICATION_JSON_VALUE,
                examples = @ExampleObject(
                    name = "Erro de Validação",
                    value = "{\"error\":\"Nome do benefício é obrigatório\"}"
                )
            )
        ),
        @ApiResponse(
            responseCode = "500",
            description = "Erro interno do servidor"
        )
    })
    @PostMapping
    public ResponseEntity<Beneficio> create(
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                description = "Dados do benefício a ser criado",
                required = true,
                content = @Content(
                    mediaType = MediaType.APPLICATION_JSON_VALUE,
                    schema = @Schema(implementation = Beneficio.class),
                    examples = @ExampleObject(
                        name = "Exemplo de Benefício",
                        value = "{\"nome\":\"Salário\",\"descricao\":\"Salário mensal\",\"valor\":5000.00,\"ativo\":true}"
                    )
                )
            )
            @RequestBody Beneficio beneficio) {
        try {
            Beneficio created = beneficioService.create(beneficio);
            return ResponseEntity.status(HttpStatus.CREATED).body(created);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @Operation(
        summary = "Atualizar benefício existente",
        description = "Atualiza um benefício existente com os novos dados fornecidos"
    )
    @ApiResponses(value = {
        @ApiResponse(
            responseCode = "200",
            description = "Benefício atualizado com sucesso",
            content = @Content(
                mediaType = MediaType.APPLICATION_JSON_VALUE,
                schema = @Schema(implementation = Beneficio.class),
                examples = @ExampleObject(
                    name = "Benefício Atualizado",
                    value = "{\"id\":1,\"nome\":\"Salário Atualizado\",\"descricao\":\"Salário mensal com aumento\",\"valor\":5500.00,\"ativo\":true,\"version\":1}"
                )
            )
        ),
        @ApiResponse(
            responseCode = "400",
            description = "Dados inválidos fornecidos"
        ),
        @ApiResponse(
            responseCode = "404",
            description = "Benefício não encontrado"
        ),
        @ApiResponse(
            responseCode = "500",
            description = "Erro interno do servidor"
        )
    })
    @PutMapping("/{id}")
    public ResponseEntity<Beneficio> update(
            @Parameter(description = "ID do benefício a ser atualizado", required = true, example = "1")
            @PathVariable Long id,
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                description = "Novos dados do benefício",
                required = true,
                content = @Content(
                    mediaType = MediaType.APPLICATION_JSON_VALUE,
                    schema = @Schema(implementation = Beneficio.class),
                    examples = @ExampleObject(
                        name = "Exemplo de Atualização",
                        value = "{\"nome\":\"Salário Atualizado\",\"descricao\":\"Salário mensal com aumento\",\"valor\":5500.00,\"ativo\":true}"
                    )
                )
            )
            @RequestBody Beneficio beneficio) {
        try {
            Beneficio updated = beneficioService.update(id, beneficio);
            return ResponseEntity.ok(updated);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @Operation(
        summary = "Deletar benefício",
        description = "Remove um benefício do sistema (soft delete - marca como inativo)"
    )
    @ApiResponses(value = {
        @ApiResponse(
            responseCode = "204",
            description = "Benefício deletado com sucesso"
        ),
        @ApiResponse(
            responseCode = "404",
            description = "Benefício não encontrado"
        ),
        @ApiResponse(
            responseCode = "500",
            description = "Erro interno do servidor"
        )
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(
            @Parameter(description = "ID do benefício a ser deletado", required = true, example = "1")
            @PathVariable Long id) {
        try {
            beneficioService.delete(id);
            return ResponseEntity.noContent().build();
        } catch (IllegalArgumentException e) {
            return ResponseEntity.notFound().build();
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @Operation(
        summary = "Transferir valor entre benefícios",
        description = "Transfere um valor específico de um benefício para outro, com validações de saldo e concorrência"
    )
    @ApiResponses(value = {
        @ApiResponse(
            responseCode = "200",
            description = "Transferência realizada com sucesso",
            content = @Content(
                mediaType = MediaType.APPLICATION_JSON_VALUE,
                examples = @ExampleObject(
                    name = "Transferência Bem-sucedida",
                    value = "\"Transferência realizada com sucesso\""
                )
            )
        ),
        @ApiResponse(
            responseCode = "400",
            description = "Dados inválidos ou regras de negócio violadas",
            content = @Content(
                mediaType = MediaType.APPLICATION_JSON_VALUE,
                examples = {
                    @ExampleObject(
                        name = "Saldo Insuficiente",
                        value = "\"Saldo insuficiente. Saldo atual: 100.00, Valor solicitado: 200.00\""
                    ),
                    @ExampleObject(
                        name = "Benefício Inativo",
                        value = "\"Benefício origem está inativo: 1\""
                    ),
                    @ExampleObject(
                        name = "Valor Inválido",
                        value = "\"Valor deve ser maior que zero\""
                    ),
                    @ExampleObject(
                        name = "Mesmo Benefício",
                        value = "\"Não é possível transferir para o mesmo benefício\""
                    )
                }
            )
        ),
        @ApiResponse(
            responseCode = "500",
            description = "Erro interno do servidor"
        )
    })
    @PostMapping("/transfer")
    public ResponseEntity<String> transfer(
            @Parameter(description = "ID do benefício origem", required = true, example = "1")
            @RequestParam Long fromId,
            @Parameter(description = "ID do benefício destino", required = true, example = "2")
            @RequestParam Long toId,
            @Parameter(description = "Valor a ser transferido", required = true, example = "100.00")
            @RequestParam BigDecimal amount) {
        try {
            beneficioService.transfer(fromId, toId, amount);
            return ResponseEntity.ok("Transferência realizada com sucesso");
        } catch (IllegalArgumentException | IllegalStateException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                               .body("Erro interno do servidor");
        }
    }

    /**
     * Classe para resposta de status
     */
    @Schema(description = "Resposta de status do sistema")
    public static class StatusResponse {
        @Schema(description = "Nome do componente", example = "bip-teste-integrado-backend-module")
        private String component;
        
        @Schema(description = "Status do componente", example = "ONLINE", allowableValues = {"ONLINE", "OFFLINE", "ERROR"})
        private String status;
        
        @Schema(description = "Mensagem descritiva do status", example = "Módulo EJB disponível")
        private String message;

        public StatusResponse(String component, String status, String message) {
            this.component = component;
            this.status = status;
            this.message = message;
        }

        public String getComponent() {
            return component;
        }

        public void setComponent(String component) {
            this.component = component;
        }

        public String getStatus() {
            return status;
        }

        public void setStatus(String status) {
            this.status = status;
        }

        public String getMessage() {
            return message;
        }

        public void setMessage(String message) {
            this.message = message;
        }
    }
}
