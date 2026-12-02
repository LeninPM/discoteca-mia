package com.miaclub.model.repository;

import com.miaclub.model.entity.BoletoAcceso;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface IBoletoAccesoRepository extends JpaRepository<BoletoAcceso, Long> {

    Optional<BoletoAcceso> findByCodigoQR(String codigoQR);

    /**
     * Registrar Ingreso de Aforo por DNI: boletos vigentes del cliente para eventos que no han pasado,
     * el más próximo primero (si tiene boletos de dos eventos, se usa el de la fecha más cercana).
     */
    @Query("""
            select b from BoletoAcceso b, EventoTematico e
            where b.idEvento = e.idEvento and b.dniCliente = :dni and b.estado = 'Vigente' and e.fecha >= :hoy
            order by e.fecha, b.idBoleto""")
    List<BoletoAcceso> buscarVigentesPorDni(@Param("dni") String dni, @Param("hoy") LocalDate hoy);

    /** Actualizar Estado de Evento: boletos que se anulan si el evento se cancela. */
    List<BoletoAcceso> findByIdEventoAndEstado(Long idEvento, String estado);
}
