package io.github.ohhigordev.icompras.pedidos.config;

import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableFeignClients(basePackages = "io.github.ohhigordev.icompras.pedidos.client")
public class ClientsConfig {

}
