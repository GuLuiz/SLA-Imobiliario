package br.com.sla.Gerenciador_sla.service;

import java.time.Duration;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.Set;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import br.com.sla.Gerenciador_sla.client.NegocioVistaDTO;
import br.com.sla.Gerenciador_sla.entity.SlaNegocio;
import br.com.sla.Gerenciador_sla.repository.SlaNegocioRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class SlaSchedulerService {

    private final SlaNegocioRepository repository;
    private final VistaNegocioService vistaNegocioService;
    private final BotConversaService botConversaService;
    private final ControleIntegracaoService controleIntegracaoService;
    private final SlaNegocioService slaNegocioService;

    private static final Set<String> ETAPAS_OK = Set.of(
            "Ligação Conectada", "Qualificado", "Agendamento de Visita", 
            "Visita Realizada", "Proposta", "Fechamento");

    // 1. SINCRONIZAÇÃO: Busca leads novos no Vista
    @Scheduled(initialDelay = 5000, fixedDelay = 120000) // Roda 5s após ligar, depois a cada 2 min
    public void sincronizarVista() {
        log.info("[DEBUG] Iniciando sincronização com API Vista...");
        
        LocalDateTime ultimaExecucao = controleIntegracaoService.getUltimaExecucao();
        LocalDateTime maiorAtualizacao = ultimaExecucao;

        for (int pipe : List.of(1, 2, 3, 4)) {
            List<NegocioVistaDTO> negocios = vistaNegocioService.buscarAtualizados(pipe, ultimaExecucao);
            log.info("[DEBUG] Pipe {}: {} negócios encontrados na API", pipe, negocios.size());

            for (NegocioVistaDTO dto : negocios) {
                slaNegocioService.salvarOuAtualizar(dto);

                if (dto.getUltimaAtualizacao().isAfter(maiorAtualizacao)) {
                    maiorAtualizacao = dto.getUltimaAtualizacao();
                }
            }
        }
        controleIntegracaoService.atualizarUltimaExecucao(maiorAtualizacao);
    }

    // 2. VERIFICAÇÃO: Controla o tempo de SLA (5min, 20min, 1h)
    @Scheduled(initialDelay = 10000, fixedDelay = 60000) // Roda 10s após ligar, depois a cada 1 min
    public void verificarSla() {
        log.info("[DEBUG] Iniciando verificação de regras de SLA no Banco...");
        LocalDateTime agora = LocalDateTime.now();

        // Regra de Horário Comercial (09h às 18h)
        if (agora.getHour() < 9 || agora.getHour() >= 18) {
            log.info("[SLA] Fora do horário comercial. Notificações pausadas.");
            return;
        }

        List<SlaNegocio> negocios = repository.findByStatusSlaIn(List.of("PENDENTE", "ESTOURADO"));
        log.info("[DEBUG] Negócios pendentes encontrados no banco para processar: {}", negocios.size());

        for (SlaNegocio sla : negocios) {
            String etapaAtual = vistaNegocioService.buscarNomeEtapa(sla.getCodigoNegocio());
            
            if (etapaAtual != null && ETAPAS_OK.contains(etapaAtual)) {
                log.info("[SLA] Lead {} atendido (etapa: {})", sla.getCodigoNegocio(), etapaAtual);
                sla.setStatusSla("ATENDIDO");
                repository.save(sla);
                continue;
            }

            // Tempo desde que o sistema detectou o lead
            long minutos = Duration.between(sla.getCreatedAt(), agora).toMinutes();
            
            // Tratamento de nulo para evitar o erro de NullPointerException anterior
            int nivelAtual = (sla.getNivelNotificacao() == null) ? 0 : sla.getNivelNotificacao();

            processarEscalonamento(sla, minutos, agora, nivelAtual);

            sla.setUltimaVerificacao(agora);
            sla.setTotalVerificacoes((sla.getTotalVerificacoes() == null ? 0 : sla.getTotalVerificacoes()) + 1);
            repository.save(sla);
        }
    }

    private void processarEscalonamento(SlaNegocio sla, long minutos, LocalDateTime agora, int nivel) {
        // NIVEL 1: 5 minutos
        if (minutos >= 5 && nivel == 0) {
            log.warn("[SLA] 5 MINUTOS - Notificando corretor: {}", sla.getCorretor());
            botConversaService.notificarCorretor(sla);
            sla.setNivelNotificacao(1);
            sla.setDataUltimaNotificacao(agora);
        } 
        // NIVEL 2: 20 minutos (15 após o primeiro)
        else if (minutos >= 20 && nivel == 1) {
            log.warn("[SLA] 20 MINUTOS - Segundo aviso para: {}", sla.getCorretor());
            botConversaService.notificarCorretor(sla);
            sla.setNivelNotificacao(2);
            sla.setDataUltimaNotificacao(agora);
        } 
        // NIVEL 3: 80 minutos (1h após o segundo) - Avisa Gestor
        else if (minutos >= 80 && nivel == 2) {
            log.error("[SLA] 1 HORA - Escalonado para Gestor (Everton). Corretor: {}", sla.getCorretor());
            botConversaService.notificarCorretor(sla);
            botConversaService.notificarGestor(sla); 
            sla.setNivelNotificacao(3);
            sla.setStatusSla("ESTOURADO");
            sla.setDataUltimaNotificacao(agora);
            sla.setNotificadoGestor(true);
        }
    }
}