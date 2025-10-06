package com.example.backend;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.io.File;
import java.io.IOException;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

/**
 * Componente responsável por iniciar automaticamente o módulo EJB
 * quando o Spring Boot for iniciado
 */
// @Component
// @Order(1) // Executar primeiro
public class EjbModuleStarter implements CommandLineRunner {

    private static final Logger logger = LoggerFactory.getLogger(EjbModuleStarter.class);
    
    private Process ejbProcess;
    private ScheduledExecutorService scheduler;

    @Override
    public void run(String... args) throws Exception {
        logger.info("🚀 Iniciando execução automática do módulo EJB...");
        
        try {
            startEjbModule();
            logger.info("✅ Módulo EJB iniciado com sucesso!");
        } catch (Exception e) {
            logger.error("❌ Erro ao iniciar módulo EJB: {}", e.getMessage(), e);
            // Não falhar a aplicação se o EJB não conseguir iniciar
        }
    }

    private void startEjbModule() throws IOException, InterruptedException {
        // Caminho para o diretório do ejb-module
        String ejbModulePath = "../ejb-module";
        File ejbModuleDir = new File(ejbModulePath);
        
        if (!ejbModuleDir.exists()) {
            logger.warn("⚠️ Diretório do ejb-module não encontrado: {}", ejbModulePath);
            return;
        }

        // Verificar se o script run-ejb-module.sh existe
        File scriptFile = new File(ejbModuleDir, "run-ejb-module.sh");
        if (!scriptFile.exists()) {
            logger.warn("⚠️ Script run-ejb-module.sh não encontrado em: {}", scriptFile.getAbsolutePath());
            return;
        }

        // Tornar o script executável
        scriptFile.setExecutable(true);

        logger.info("🔄 Iniciando módulo EJB em background...");
        logger.info("   Diretório: {}", ejbModuleDir.getAbsolutePath());
        logger.info("   Script: {}", scriptFile.getAbsolutePath());

        // Executar o script em background
        ProcessBuilder processBuilder = new ProcessBuilder("./run-ejb-module.sh");
        processBuilder.directory(ejbModuleDir);
        processBuilder.redirectErrorStream(true);
        
        ejbProcess = processBuilder.start();

        // Configurar shutdown hook para finalizar o processo EJB quando o Spring Boot parar
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            logger.info("🛑 Finalizando módulo EJB...");
            if (ejbProcess != null && ejbProcess.isAlive()) {
                ejbProcess.destroy();
                try {
                    ejbProcess.waitFor(10, TimeUnit.SECONDS);
                } catch (InterruptedException e) {
                    logger.warn("Timeout ao finalizar módulo EJB, forçando finalização...");
                    ejbProcess.destroyForcibly();
                }
            }
            if (scheduler != null) {
                scheduler.shutdown();
            }
        }));

        // Verificar se o processo iniciou corretamente
        scheduler = Executors.newScheduledThreadPool(1);
        scheduler.schedule(() -> {
            if (ejbProcess != null && ejbProcess.isAlive()) {
                logger.info("✅ Módulo EJB está rodando (PID: {})", ejbProcess.pid());
            } else {
                logger.error("❌ Módulo EJB falhou ao iniciar");
            }
        }, 5, TimeUnit.SECONDS);
    }

    /**
     * Verifica se o módulo EJB está rodando
     */
    public boolean isEjbModuleRunning() {
        return ejbProcess != null && ejbProcess.isAlive();
    }

    /**
     * Obtém o PID do processo EJB
     */
    public long getEjbProcessId() {
        return ejbProcess != null ? ejbProcess.pid() : -1;
    }
}
