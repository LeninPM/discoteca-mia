package com.miaclub.model.repository;

import com.miaclub.model.entity.TransaccionPago;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ITransaccionPagoRepository extends JpaRepository<TransaccionPago, Long> {

    /** ¿Comanda con pago registrado? */
    boolean existsByIdComanda(Long idComanda);
}
