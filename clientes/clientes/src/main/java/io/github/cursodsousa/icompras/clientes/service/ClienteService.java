package io.github.cursodsousa.icompras.clientes.service;

import io.github.cursodsousa.icompras.clientes.model.Clientes;
import io.github.cursodsousa.icompras.clientes.repository.ClienteRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class ClienteService {


    private final ClienteRepository repository;


    public Clientes salvar(Clientes cliente) {
        return repository.save(cliente);
    }

    public Optional<Clientes> buscarPorCodigo(Long codigo) {
        return repository.findById(codigo);
    }
}
