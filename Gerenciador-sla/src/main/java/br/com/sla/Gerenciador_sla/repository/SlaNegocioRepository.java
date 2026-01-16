package br.com.sla.Gerenciador_sla.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import br.com.sla.Gerenciador_sla.entity.SlaNegocio;

public interface SlaNegocioRepository extends JpaRepository<SlaNegocio, Long> {

    Optional<SlaNegocio> findByCodigoNegocio(Long codigoNegocio);

    List<SlaNegocio> findByStatusSlaIn(List<String> status);

}
