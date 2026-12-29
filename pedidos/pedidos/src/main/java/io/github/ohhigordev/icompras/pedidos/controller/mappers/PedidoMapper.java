package io.github.ohhigordev.icompras.pedidos.controller.mappers;

import io.github.ohhigordev.icompras.pedidos.controller.dto.NovoPedidoDTO;
import io.github.ohhigordev.icompras.pedidos.model.Pedidos;
import io.github.ohhigordev.icompras.pedidos.model.enums.StatusPedido;
import org.mapstruct.AfterMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Mapper(componentModel = "spring", uses = {ItemPedidoMapper.class})
public interface PedidoMapper {

    @Mapping(source = "dadosPagamento", target = "dadosPagamento")
    Pedidos map(NovoPedidoDTO dto);

    @AfterMapping
    default void afterMapping(@MappingTarget Pedidos pedidos) {
        pedidos.setStatus(StatusPedido.REALIZADO);
        pedidos.setDataPedido(LocalDateTime.now());

        var total = calcularTotal(pedidos);
        pedidos.setTotal(total);

        if (pedidos.getItens() != null) {
            pedidos.getItens().forEach(item -> item.setPedidos(pedidos));
        }
    }

    private static BigDecimal calcularTotal(Pedidos pedidos) {
        if (pedidos.getItens() == null || pedidos.getItens().isEmpty()) {
            return BigDecimal.ZERO;
        }
        return pedidos.getItens().stream().map(item -> {
            var preco = item.getValorUnitario() != null ? item.getValorUnitario() : BigDecimal.ZERO;
            var qtd = item.getQuantidade() != null ? BigDecimal.valueOf(item.getQuantidade()) : BigDecimal.ZERO;
            return preco.multiply(qtd);
        }).reduce(BigDecimal.ZERO, BigDecimal::add);
    }

}
