package io.github.ohhigordev.icompras.pedidos.controller;

import io.github.ohhigordev.icompras.pedidos.controller.dto.AdicaoNovoPagamentoDTO;
import io.github.ohhigordev.icompras.pedidos.controller.dto.NovoPedidoDTO;
import io.github.ohhigordev.icompras.pedidos.controller.mappers.PedidoMapper;
import io.github.ohhigordev.icompras.pedidos.model.ErroResposta;
import io.github.ohhigordev.icompras.pedidos.model.exception.ItemNaoEncontradoException;
import io.github.ohhigordev.icompras.pedidos.model.exception.ValidationException;
import io.github.ohhigordev.icompras.pedidos.publisher.DetalhePedidoMapper;
import io.github.ohhigordev.icompras.pedidos.publisher.representation.DetalhePedidoRepresentation;
import io.github.ohhigordev.icompras.pedidos.service.PedidoService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("pedidos")
@RequiredArgsConstructor
public class PedidoController {


    private final PedidoService service;
    private final PedidoMapper mapper;
    private final DetalhePedidoMapper detalhePedidoMapper;

    @PostMapping
    public ResponseEntity criar(@RequestBody NovoPedidoDTO dto) {
        try {
            var pedido = mapper.map(dto);
            var novoPedido = service.criarPedido(pedido);
            return ResponseEntity.ok(novoPedido.getCodigo());
        }catch (ValidationException ex){
            var erro = new ErroResposta("Erro de validação: ", ex.getField(), ex.getMessage());
            return ResponseEntity.badRequest().body(erro);
        }

    }

    @PostMapping("/pagamentos")
    public ResponseEntity<Object> adicionarNovoPagamento(
            @RequestBody AdicaoNovoPagamentoDTO dto){
        try{
        service.adicionarNovoPagamento(
                dto.codigoPedido(),
                dto.dados(),
                dto.tipoPagamento());
        return ResponseEntity.noContent().build();
        }catch (ItemNaoEncontradoException e){
            var erro = new ErroResposta(
                    "Item não encontrado",
                    "codigoPedido",
                    e.getMessage()
            );
            return ResponseEntity.badRequest().body(erro);
        }
    }

    @GetMapping("{codigo}")
    public ResponseEntity<DetalhePedidoRepresentation> obterDetalhesPedido(
            @PathVariable("codigo") Long codigo
    ){
        return service
                .carregarDadosCompletosPedido(codigo)
                .map(detalhePedidoMapper::map)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }
}
