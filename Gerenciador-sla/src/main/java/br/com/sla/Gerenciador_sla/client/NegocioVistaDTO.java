    package br.com.sla.Gerenciador_sla.client;
    import java.time.LocalDateTime;

    public class NegocioVistaDTO {

        private Long codigo;
        private Integer codigoPipe;
        private String nomeNegocio;
        private String nomeEtapa;
        private LocalDateTime ultimaAtualizacao;
        private String corretor;
        
        public String getCorretor() {
            return corretor;
        }
        public void setCorretor(String corretor) {
            this.corretor = corretor;
        }
        public Long getCodigo() {
            return codigo;
        }
        public void setCodigo(Long codigo) {
            this.codigo = codigo;
        }
        public Integer getCodigoPipe() {
            return codigoPipe;
        }
        public void setCodigoPipe(Integer codigoPipe) {
            this.codigoPipe = codigoPipe;
        }
        public String getNomeNegocio() {
            return nomeNegocio;
        }
        public void setNomeNegocio(String nomeNegocio) {
            this.nomeNegocio = nomeNegocio;
        }
        public String getNomeEtapa() {
            return nomeEtapa;
        }
        public void setNomeEtapa(String nomeEtapa) {
            this.nomeEtapa = nomeEtapa;
        }
        public LocalDateTime getUltimaAtualizacao() {
            return ultimaAtualizacao;
        }
        public void setUltimaAtualizacao(LocalDateTime ultimaAtualizacao) {
            this.ultimaAtualizacao = ultimaAtualizacao;
        }

        
    }