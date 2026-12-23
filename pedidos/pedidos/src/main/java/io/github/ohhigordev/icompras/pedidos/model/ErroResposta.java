package io.github.ohhigordev.icompras.pedidos.model;

public record ErroResposta(
      String message,
      String campo,
      String erro
) {
}
