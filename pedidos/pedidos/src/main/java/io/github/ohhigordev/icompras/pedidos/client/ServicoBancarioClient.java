package io.github.ohhigordev.icompras.pedidos.client;

import io.github.ohhigordev.icompras.pedidos.model.Pedidos;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
@Slf4j
public class ServicoBancarioClient {

    public String solicitarPagamento(Pedidos pedido){
        log.info("Solicitando código do pedido: {}", pedido.getCodigo());
        return UUID.randomUUID().toString();
    }

}
