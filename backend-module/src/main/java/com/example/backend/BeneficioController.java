package com.example.backend;

import com.example.ejb.Beneficio;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/v1/beneficios")
@CrossOrigin(origins = "*")
public class BeneficioController {

    @Autowired
    private BeneficioService beneficioService;

    /**
     * Endpoint de status para verificar conectividade com o módulo EJB
     */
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

    @GetMapping
    public ResponseEntity<List<Beneficio>> list() {
        try {
            List<Beneficio> beneficios = beneficioService.findAll();
            return ResponseEntity.ok(beneficios);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<Beneficio> getById(@PathVariable Long id) {
        try {
            Optional<Beneficio> beneficio = beneficioService.findById(id);
            return beneficio.map(ResponseEntity::ok)
                          .orElse(ResponseEntity.notFound().build());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @PostMapping
    public ResponseEntity<Beneficio> create(@RequestBody Beneficio beneficio) {
        try {
            Beneficio created = beneficioService.create(beneficio);
            return ResponseEntity.status(HttpStatus.CREATED).body(created);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<Beneficio> update(@PathVariable Long id, @RequestBody Beneficio beneficio) {
        try {
            Beneficio updated = beneficioService.update(id, beneficio);
            return ResponseEntity.ok(updated);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        try {
            beneficioService.delete(id);
            return ResponseEntity.noContent().build();
        } catch (IllegalArgumentException e) {
            return ResponseEntity.notFound().build();
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @PostMapping("/transfer")
    public ResponseEntity<String> transfer(@RequestParam Long fromId, 
                                         @RequestParam Long toId, 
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
    public static class StatusResponse {
        private String component;
        private String status;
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
