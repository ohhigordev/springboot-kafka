package io.github.ohhigordev.icompras.pedidos.controller.dto;

import io.github.ohhigordev.icompras.pedidos.model.enums.TipoPagamento;

public record AdicaoNovoPagamentoDTO(
      Long codigoPedido,
      String dados,
      TipoPagamento tipoPagamento
) { }
