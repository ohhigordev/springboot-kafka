package io.github.ohhigordev.icompras.pedidos.validator;

import feign.FeignException;
import io.github.ohhigordev.icompras.pedidos.client.ClientesClients;
import io.github.ohhigordev.icompras.pedidos.client.ProdutosClients;
import io.github.ohhigordev.icompras.pedidos.client.representation.ClientesRepresentation;
import io.github.ohhigordev.icompras.pedidos.client.representation.ProdutoRepresentation;
import io.github.ohhigordev.icompras.pedidos.model.ItemPedido;
import io.github.ohhigordev.icompras.pedidos.model.Pedidos;
import io.github.ohhigordev.icompras.pedidos.model.exception.ValidationException;
import lombok.AllArgsConstructor;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class PedidoValidator {

    private final ProdutosClients produtosClients;
    private final ClientesClients clientesClients;

    public void validar(Pedidos pedido){
        Long codigoCliente = pedido.getCodigoCliente();
        validarCliente(codigoCliente);
        pedido.getItens().forEach(this::validarItem);
    }

    private void validarCliente(Long codigoCliente){
        try {
            var response = clientesClients.obterDados(codigoCliente);
            ClientesRepresentation cliente = response.getBody();
            log.info("Cliente de código {} encontrado: {}", cliente.codigo(), cliente.nome());
        }catch (FeignException.NotFound ex){
            log.error("Cliente não encontrado");
            var message = String.format("Cliente de código %d não encontrado.", codigoCliente);
            throw new ValidationException("codigoCliente", message);
        }

    }

    private void validarItem(ItemPedido item){
        try{
            var response = produtosClients.obterDados(item.getCodigoProduto());
            ProdutoRepresentation produto = response.getBody();
            log.info("Produto de código {} encontrado: {}", produto.codigo(), produto.nome());
        }catch (FeignException.NotFound e){
            log.error("Produto não encontrado");
            var message = String.format("Porduto de código %d não encontrado.", item.getCodigoProduto());
            throw new ValidationException("codigoProduto", message);
        }
    }

}
