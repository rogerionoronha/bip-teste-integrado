package com.example.backend;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;

@SpringBootApplication(scanBasePackages = {"com.example.backend"})
@EntityScan("com.example.ejb")
public class BackendApplication {

    private static final Logger logger = LoggerFactory.getLogger(BackendApplication.class);

    // @Autowired
    // private EjbModuleStarter ejbModuleStarter;

    public static void main(String[] args) {
        logger.info("🚀 Iniciando bip-teste-integrado-backend-module...");
        SpringApplication.run(BackendApplication.class, args);
    }

    @EventListener(ApplicationReadyEvent.class)
    public void onApplicationReady() {
        logger.info("✅ bip-teste-integrado-backend-module iniciado com sucesso!");
        logger.info("📡 APIs disponíveis em: http://localhost:8080/api/v1/beneficios");
        logger.info("🔍 Status do módulo EJB: http://localhost:8080/api/v1/beneficios/status");
        
        // if (ejbModuleStarter.isEjbModuleRunning()) {
        //     logger.info("✅ Módulo EJB está rodando (PID: {})", ejbModuleStarter.getEjbProcessId());
        // } else {
        //     logger.warn("⚠️ Módulo EJB não está rodando");
        // }
    }
}
