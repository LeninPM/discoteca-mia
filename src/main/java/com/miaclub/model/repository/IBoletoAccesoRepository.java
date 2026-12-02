package com.miaclub.model.repository;

import com.miaclub.model.entity.BoletoAcceso;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface IBoletoAccesoRepository extends JpaRepository<BoletoAcceso, Long> {

    Optional<BoletoAcceso> findByCodigoQR(String codigoQR);

    /** Registrar Ingreso de Aforo por DNI: el boleto vigente del cliente. */
    Optional<BoletoAcceso> findFirstByDniClienteAndEstado(String dniCliente, String estado);

    /** Actualizar Estado de Evento: boletos que se anulan si el evento se cancela. */
    List<BoletoAcceso> findByIdEventoAndEstado(Long idEvento, String estado);
}
