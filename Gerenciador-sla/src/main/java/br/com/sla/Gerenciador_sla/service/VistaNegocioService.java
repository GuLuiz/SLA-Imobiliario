package br.com.sla.Gerenciador_sla.service;

import java.net.URI;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

import br.com.sla.Gerenciador_sla.client.NegocioVistaDTO;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class VistaNegocioService {

    private final RestTemplate restTemplate = new RestTemplate();

    private static final String API_BASE = "https://everton-rest.vistahost.com.br";
    private static final String API_KEY = "199fda0ae566e2cad283aeaafc306acf";

    public List<NegocioVistaDTO> buscarAtualizados(
            Integer codigoPipe,
            LocalDateTime ultimaExecucao) {

        try {
            String filterJson = "{ \"UltimaAtualizacao\": [\">=\", \"" +
                    ultimaExecucao.toString() + "\"] }";

            String pesquisaJson = "{"
                    + "\"fields\":[\"Codigo\",\"CodigoPipe\",\"NomeNegocio\",\"NomeEtapa\",\"UltimaAtualizacao\"],"
                    + "\"filter\":" + filterJson + ","
                    + "\"order\":{\"UltimaAtualizacao\":\"asc\"}"
                    + "}";

            log.info(
                    "[VISTA] Buscando negocios | pipe={} | ultimaExecucao={}",
                    codigoPipe,
                    ultimaExecucao);

            URI uri = UriComponentsBuilder
                    .fromUriString(API_BASE + "/negocios/listar")
                    .queryParam("key", API_KEY)
                    .queryParam("codigo_pipe", codigoPipe)
                    .queryParam("pesquisa", pesquisaJson) // JSON cru
                    .build() // 👈 SEM true
                    .encode() // 👈 encode automático
                    .toUri();
            ResponseEntity<Map> response = restTemplate.getForEntity(uri, Map.class);

            log.info(
                    "[VISTA] Pesquisa JSON (pipe={}): {}",
                    codigoPipe,
                    pesquisaJson);
            log.info(
                    "[VISTA] URL chamada: {}",
                    uri);

            log.info(
                    "[VISTA] Retorno bruto pipe={}: {}",
                    codigoPipe,
                    response.getBody());

            return parseResponse(response.getBody());

        } catch (Exception e) {
            e.printStackTrace();
            return List.of();
        }
    }

    private List<NegocioVistaDTO> parseResponse(Map body) {
        if (body == null || body.isEmpty()) {
            return List.of();
        }
        if (body.containsKey("status") && "error".equalsIgnoreCase(body.get("status").toString())) {
            log.error("[VISTA] Erro na API: {}", body.get("message"));
            return List.of();
        }

        return body.values().stream()
                .filter(v -> v instanceof Map) // Garante que o valor é um objeto/registro
                .map(v -> {
                    Map<String, Object> r = (Map<String, Object>) v;
                    NegocioVistaDTO dto = new NegocioVistaDTO();

                    try {
                        dto.setCodigo(Long.valueOf(r.get("Codigo").toString()));
                        dto.setCodigoPipe(Integer.valueOf(r.get("CodigoPipe").toString()));
                        dto.setNomeNegocio(String.valueOf(r.get("NomeNegocio")));
                        dto.setNomeEtapa(String.valueOf(r.get("NomeEtapa")));
                        dto.setCorretor(
                                r.get("Corretor") != null ? r.get("Corretor").toString() : "Indisponível");

                        String dataStr = r.get("UltimaAtualizacao").toString();
                        dto.setUltimaAtualizacao(LocalDateTime.parse(dataStr.replace(" ", "T")));
                    } catch (Exception e) {
                        log.warn("[VISTA] Erro ao converter registro: {}", r);
                    }

                    return dto;
                })
                .filter(java.util.Objects::nonNull) // Remove registros que deram erro na conversão
                .toList();
    }

    public String buscarNomeEtapa(Long codigoNegocio) {

        for (int codigoPipe = 1; codigoPipe <= 4; codigoPipe++) {
            try {
                String pesquisaJson = "{\"fields\":[\"Codigo\",\"NomeEtapa\"]," +
                        "\"filter\":{\"Codigo\":[\"=\",\"" + codigoNegocio + "\"]}}";

                URI uri = UriComponentsBuilder
                        .fromUriString(API_BASE + "/negocios/listar")
                        .queryParam("key", API_KEY)
                        .queryParam("codigo_pipe", codigoPipe)
                        .queryParam("pesquisa", pesquisaJson) // JSON cru
                        .build() // 👈 SEM true
                        .encode() // 👈 encode automático
                        .toUri();

                ResponseEntity<Map> response = restTemplate.getForEntity(uri, Map.class);

                Map<?, ?> body = response.getBody();
                if (body == null || body.isEmpty())
                    continue;

                Object value = body.values().iterator().next();
                if (!(value instanceof Map))
                    continue;

                Map<?, ?> registro = (Map<?, ?>) value;

                Object nomeEtapa = registro.get("NomeEtapa");
                if (nomeEtapa != null) {
                    return nomeEtapa.toString();
                }

            } catch (Exception e) {
                // tenta próximo pipe
            }
        }
        return null;
    }

    public String buscarCorretorPorAtividade(Long codigoNegocio) {
        try {
            // Campos que você já usa no Power BI
            String pesquisaJson = "{\"fields\":[\"NomeCorretor\"]}";

            URI uri = UriComponentsBuilder
                    .fromUriString(API_BASE + "/negocios/atividades")
                    .queryParam("key", API_KEY)
                    .queryParam("codigo_negocio", codigoNegocio)
                    .queryParam("pesquisa", pesquisaJson)
                    .build()
                    .encode()
                    .toUri();

            ResponseEntity<Map> response = restTemplate.getForEntity(uri, Map.class);
            Map<String, Object> body = response.getBody();

            if (body == null || !body.containsKey("NomeCorretor")) {
                return "Não Atribuído";
            }

            // O Vista retorna uma lista de nomes. Vamos pegar o último (List.Last do seu M)
            Object nomeCorretorObj = body.get("NomeCorretor");

            if (nomeCorretorObj instanceof List<?> listaNomes) {
                return listaNomes.stream()
                        .map(String::valueOf)
                        .filter(n -> n != null && !n.trim().isEmpty() && !"null".equals(n))
                        .reduce((first, second) -> second) // Pega o último da lista
                        .orElse("Sem Corretor");
            } else {
                return String.valueOf(nomeCorretorObj);
            }

        } catch (Exception e) {
            log.error("[VISTA] Erro ao buscar corretor para o negócio {}: {}", codigoNegocio, e.getMessage());
            return "Erro ao buscar";
        }
    }
}