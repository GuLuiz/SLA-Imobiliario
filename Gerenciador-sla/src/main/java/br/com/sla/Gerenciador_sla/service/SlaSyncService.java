package br.com.sla.Gerenciador_sla.service;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Service;

import br.com.sla.Gerenciador_sla.client.NegocioVistaDTO;
import br.com.sla.Gerenciador_sla.entity.SlaNegocio;
import br.com.sla.Gerenciador_sla.repository.SlaNegocioRepository;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class SlaSyncService {

    private final SlaNegocioRepository repository;

    public SlaSyncService(SlaNegocioRepository repository) {
        this.repository = repository;
    }

    public void sincronizar(List<NegocioVistaDTO> negocios) {

        LocalDateTime agora = LocalDateTime.now();

        for (NegocioVistaDTO dto : negocios) {

            Long codigo = dto.getCodigo().longValue(); // ⚠️ ESSENCIAL

            repository.findByCodigoNegocio(codigo)
                    .orElseGet(() -> {

                        log.info("[SYNC] Criando SLA para negocio {}", codigo);

                        SlaNegocio sla = new SlaNegocio();
                        sla.setCodigoNegocio(codigo);
                        sla.setCodigoPipe(dto.getCodigoPipe().longValue());
                        sla.setNomeNegocio(dto.getNomeNegocio());

                        sla.setDataEntradaQualificado(dto.getUltimaAtualizacao());
                        sla.setPrazoLimite(dto.getUltimaAtualizacao().plusMinutes(5));

                        sla.setStatusSla("PENDENTE");
                        sla.setUltimaVerificacao(agora);
                        sla.setTotalVerificacoes(0);

                        return repository.save(sla);
                    });
        }
    }

}
