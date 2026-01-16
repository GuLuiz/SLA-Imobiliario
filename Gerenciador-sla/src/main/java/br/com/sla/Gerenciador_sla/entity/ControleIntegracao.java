package br.com.sla.Gerenciador_sla.entity;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "integracao_controle")
@Getter
@Setter
public class ControleIntegracao {

    @Id
    private Long id;

    @Column(name = "ultima_execucao", nullable = false)
    private LocalDateTime ultimaExecucao;

}
