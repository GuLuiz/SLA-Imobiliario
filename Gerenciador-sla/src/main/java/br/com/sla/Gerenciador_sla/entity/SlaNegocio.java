package br.com.sla.Gerenciador_sla.entity;

import java.time.LocalDateTime;
import org.hibernate.annotations.CreationTimestamp;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "sla_negocio")
@Getter @Setter
public class SlaNegocio {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true)
    private Long codigoNegocio;

    private Long codigoPipe;
    private String nomeNegocio;
    private String corretor;

    private Integer nivelNotificacao = 0;
    private LocalDateTime dataUltimaNotificacao;

    private String etapaAtual;
    private LocalDateTime ultimaAtualizacao;

    private LocalDateTime dataEntradaQualificado;
    private LocalDateTime prazoLimite;

    private String statusSla;
    private LocalDateTime dataPrimeiraLigacao;

    @CreationTimestamp
    @Column(updatable = false)
    private LocalDateTime createdAt;

    private Boolean notificadoCorretor = false;
    private Boolean notificadoGestor = false;

    @Column(nullable = false)
    private Integer totalVerificacoes = 0;

    private LocalDateTime ultimaVerificacao;
}