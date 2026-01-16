package br.com.sla.Gerenciador_sla.service;

import java.net.URI;
import java.util.List;
import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;


@Service
public class VistaAtividadeService {

    private final RestTemplate restTemplate = new RestTemplate();

    public boolean possuiLigacao(Long codigoNegocio) {

        try {
            String pesquisaJson =
                    "{\"fields\":[\"TipoAtividade\",\"Concluido\"]}";

            URI uri = UriComponentsBuilder
                    .fromUriString("https://everton-rest.vistahost.com.br/negocios/atividades")
                    .queryParam("key", "199fda0ae566e2cad283aeaafc306acf")
                    .queryParam("codigo_negocio", codigoNegocio)
                    .queryParam("pesquisa", pesquisaJson)
                    .build()
                    .encode()
                    .toUri();

            ResponseEntity<Map> response =
                    restTemplate.getForEntity(uri, Map.class);

            Map<String, Object> body = response.getBody();
            if (body == null) return false;

            List<?> tipos = (List<?>) body.get("TipoAtividade");
            List<?> concluidos = (List<?>) body.get("Concluido");

            if (tipos == null || concluidos == null) return false;

            int tamanho = Math.min(tipos.size(), concluidos.size());

            for (int i = 0; i < tamanho; i++) {
                String tipo = String.valueOf(tipos.get(i));
                String concluido = String.valueOf(concluidos.get(i));

                if ("Ligação".equalsIgnoreCase(tipo)
                        && "Sim".equalsIgnoreCase(concluido)) {
                    return true; // ✅ SLA ATENDIDO
                }
            }

            return false;

        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
}
