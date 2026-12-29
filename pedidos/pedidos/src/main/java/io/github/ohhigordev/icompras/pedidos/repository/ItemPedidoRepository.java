package io.github.ohhigordev.icompras.pedidos.repository;

import io.github.ohhigordev.icompras.pedidos.model.ItemPedido;
import io.github.ohhigordev.icompras.pedidos.model.Pedidos;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ItemPedidoRepository extends JpaRepository<ItemPedido, Long> {

    List<ItemPedido> findByPedidos(Pedidos pedidos);
}
