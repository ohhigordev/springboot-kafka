package io.github.ohhigordev.icompras.pedidos.service;

import io.github.ohhigordev.icompras.pedidos.client.ServicoBancarioClient;
import io.github.ohhigordev.icompras.pedidos.model.DadosPagamento;
import io.github.ohhigordev.icompras.pedidos.model.Pedidos;
import io.github.ohhigordev.icompras.pedidos.model.enums.StatusPedido;
import io.github.ohhigordev.icompras.pedidos.model.enums.TipoPagamento;
import io.github.ohhigordev.icompras.pedidos.model.exception.ItemNaoEncontradoException;
import io.github.ohhigordev.icompras.pedidos.repository.ItemPedidoRepository;
import io.github.ohhigordev.icompras.pedidos.repository.PedidoRepository;
import io.github.ohhigordev.icompras.pedidos.validator.PedidoValidator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
public class PedidoService {

    private final PedidoRepository repository;
    private final ItemPedidoRepository itemPedidoRepository;
    private final PedidoValidator validator;
    private final ServicoBancarioClient servicoBancarioClient;

    @Transactional
    public Pedidos criarPedido(Pedidos pedido){
        validator.validar(pedido);
        realizarPersistencia(pedido);
        enviarSolicitacaoPagamento(pedido);
        return pedido;
    }

    private void enviarSolicitacaoPagamento(Pedidos pedido) {
        var chavePagamento = servicoBancarioClient.solicitarPagamento(pedido);
        pedido.setChavePagamento(chavePagamento);
    }

    private void realizarPersistencia(Pedidos pedido) {
        repository.save(pedido);
        itemPedidoRepository.saveAll(pedido.getItens());
    }

    public void atualizarStatusPagamento(
            Long codigoPedido,
            String chavePagamento,
            boolean sucesso,
            String observacoes) {

        var pedidoEcontrado = repository
                .findByCodigoAndChavePagamento(codigoPedido, chavePagamento);
        if(pedidoEcontrado.isEmpty()){
            var msg = String.format("Pedido não econtrado para o código %d e chave pgmto %s",
                    codigoPedido, chavePagamento);
            log.error(msg);
        }

        Pedidos pedidos = pedidoEcontrado.get();

        if (sucesso){
            pedidos.setStatus(StatusPedido.PAGO);
        }else {
            pedidos.setStatus(StatusPedido.ERRO_PAGAMENTO);
            pedidos.setObservacao(observacoes);
        }

        repository.save(pedidos);

    }

    @Transactional
    public void adicionarNovoPagamento(
            Long codigoPedido, String dadosCartao, TipoPagamento tipo
    ){
        var pedidoEncontrado = repository.findById(codigoPedido);
        if(pedidoEncontrado.isEmpty()){
            throw new ItemNaoEncontradoException("Pedido não encontrado para o código informado!");
        }

        Pedidos pedidos = pedidoEncontrado.get();

        DadosPagamento dadosPagamento = new  DadosPagamento();
        dadosPagamento.setTipoPagamento(tipo);
        dadosPagamento.setDados(dadosCartao);

        pedidos.setDadosPagamento(dadosPagamento);
        pedidos.setStatus(StatusPedido.REALIZADO);
        pedidos.setObservacao("Novo pagamento realizado, aguardando o processamento.");

        String novaChavePagamento = servicoBancarioClient.solicitarPagamento(pedidos);
        pedidos.setChavePagamento(novaChavePagamento);

        repository.save(pedidos);

    }
}
