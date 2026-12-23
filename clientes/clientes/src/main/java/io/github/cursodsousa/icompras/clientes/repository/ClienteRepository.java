package io.github.cursodsousa.icompras.clientes.repository;

import io.github.cursodsousa.icompras.clientes.model.Clientes;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ClienteRepository extends JpaRepository<Clientes,Long> {
}
