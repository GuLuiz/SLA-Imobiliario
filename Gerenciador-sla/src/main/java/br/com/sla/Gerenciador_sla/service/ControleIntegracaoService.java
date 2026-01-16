package br.com.sla.Gerenciador_sla.service;

import java.time.LocalDateTime;

import org.springframework.stereotype.Service;

import br.com.sla.Gerenciador_sla.entity.ControleIntegracao;
import br.com.sla.Gerenciador_sla.repository.ControleIntegracaoRepository;

@Service
public class ControleIntegracaoService {

    private final ControleIntegracaoRepository repository;

    public ControleIntegracaoService(
            ControleIntegracaoRepository repository
    ) {
        this.repository = repository;
    }

    public LocalDateTime getUltimaExecucao() {

        return repository.findById(1L)
                .map(ControleIntegracao::getUltimaExecucao)
                .orElse(LocalDateTime.of(2026, 1, 1, 0, 0));
    }

    public void atualizarUltimaExecucao(LocalDateTime data) {

        ControleIntegracao controle =
                repository.findById(1L)
                        .orElseGet(() -> {
                            ControleIntegracao c = new ControleIntegracao();
                            c.setId(1L);
                            return c;
                        });

        controle.setUltimaExecucao(data);
        repository.save(controle);
    }
}
