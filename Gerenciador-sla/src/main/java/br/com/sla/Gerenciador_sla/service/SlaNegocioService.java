package br.com.sla.Gerenciador_sla.service;

import java.time.LocalDateTime;

import org.springframework.stereotype.Service;

import br.com.sla.Gerenciador_sla.client.NegocioVistaDTO;
import br.com.sla.Gerenciador_sla.entity.SlaNegocio;
import br.com.sla.Gerenciador_sla.repository.SlaNegocioRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class SlaNegocioService {

    private final SlaNegocioRepository repository;
    private final VistaNegocioService vistaNegocioService;

    public void salvarOuAtualizar(NegocioVistaDTO dto) {
        repository.findByCodigoNegocio(dto.getCodigo())
                .ifPresentOrElse(
                    existente -> atualizarExistente(existente, dto),
                    () -> criarNovo(dto)
                );
    }

    private void criarNovo(NegocioVistaDTO dto) {
        SlaNegocio sla = new SlaNegocio();
        String nomeCorretor = vistaNegocioService.buscarCorretorPorAtividade(dto.getCodigo());
        sla.setCodigoNegocio(dto.getCodigo());
        sla.setCodigoPipe(dto.getCodigoPipe().longValue());
        sla.setNomeNegocio(dto.getNomeNegocio());
        sla.setEtapaAtual(dto.getNomeEtapa());
        sla.setCorretor(dto.getCorretor());
        sla.setUltimaAtualizacao(dto.getUltimaAtualizacao());

        // REGRA: O prazo começa agora (prevenindo estouro imediato)
        sla.setDataEntradaQualificado(LocalDateTime.now());
        sla.setPrazoLimite(LocalDateTime.now().plusMinutes(5));
        
        sla.setStatusSla("PENDENTE");
        sla.setNivelNotificacao(0);
        sla.setTotalVerificacoes(0);
        sla.setUltimaVerificacao(LocalDateTime.now());
        sla.setCorretor(nomeCorretor);

        repository.save(sla);
        log.info("[SLA] Novo negócio criado - codigo={} | corretor={}", dto.getCodigo(), dto.getCorretor());
    }

    private void atualizarExistente(SlaNegocio n, NegocioVistaDTO dto) {
        if (!dto.getUltimaAtualizacao().isAfter(n.getUltimaAtualizacao())) return;
        n.setEtapaAtual(dto.getNomeEtapa());
        n.setUltimaAtualizacao(dto.getUltimaAtualizacao());
        repository.save(n);
    }
}