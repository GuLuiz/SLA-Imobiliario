package br.com.sla.Gerenciador_sla.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import br.com.sla.Gerenciador_sla.entity.ControleIntegracao;

public interface ControleIntegracaoRepository
        extends JpaRepository<ControleIntegracao, Long> {
}