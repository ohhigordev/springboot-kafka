package io.github.ohhigordev.icompras.pedidos.publisher;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.github.ohhigordev.icompras.pedidos.model.Pedidos;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class PagamentoPublisher {

    private final DetalhePedidoMapper mapper;
    private final ObjectMapper objectMapper;
    private final KafkaTemplate<String, String> kafkaTemplate;

    @Value("${icompras.config.kafka.topics.pedidos-pagos}")
    private String topico;

    public void publicar(Pedidos pedidos){
        log.info("Publicando pedido pago {}", pedidos.getCodigo());

        try{
            var representation = mapper.map(pedidos);
            var json = objectMapper.writeValueAsString(representation);
            kafkaTemplate.send(topico, "dados", json);
        }catch (JsonProcessingException e){
            log.error("Erro ao processar o json", e);
        } catch (RuntimeException e){
            log.error("Erro técnico ao publicar no tópico de pedidos", e);
        }
    }

}
