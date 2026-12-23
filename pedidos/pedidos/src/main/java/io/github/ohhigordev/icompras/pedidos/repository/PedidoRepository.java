package io.github.ohhigordev.icompras.pedidos.repository;

import io.github.ohhigordev.icompras.pedidos.model.Pedidos;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface PedidoRepository extends JpaRepository<Pedidos, Long> {

    Optional<Pedidos> findByCodigoAndChavePagamento(Long codigo, String chavePagamento);
}
