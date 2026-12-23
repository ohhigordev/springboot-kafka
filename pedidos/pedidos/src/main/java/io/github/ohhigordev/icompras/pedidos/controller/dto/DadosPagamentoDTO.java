package io.github.ohhigordev.icompras.pedidos.controller.dto;

import io.github.ohhigordev.icompras.pedidos.model.enums.TipoPagamento;

public record DadosPagamentoDTO(
    String dados,
    TipoPagamento tipoPagamento
) { }
