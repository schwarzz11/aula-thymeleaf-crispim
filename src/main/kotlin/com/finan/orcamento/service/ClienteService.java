package com.finan.orcamento.service;

import com.finan.orcamento.model.ClienteModel;
import com.finan.orcamento.repositories.ClienteRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List; // <-- VERIFIQUE ESTE IMPORT
import java.util.Optional; // <-- VERIFIQUE ESTE IMPORT

@Service
public class ClienteService {

    @Autowired
    private ClienteRepository clienteRepository;

    public List<ClienteModel> buscarCliente() {
        return clienteRepository.findAll();
    }

    public ClienteModel buscaId(Long id) {
        return clienteRepository.findById(id).orElse(null);
    }

    public ClienteModel cadastrarOuAtualizar(ClienteModel clienteModel) {
        return clienteRepository.save(clienteModel);
    }

    public void deletaCliente(Long id) {
        clienteRepository.deleteById(id);
    }

    // --- GARANTA QUE ESTES MÉTODOS ESTÃO AQUI ---

    /**
     * Busca clientes pelo nome (busca parcial).
     */
    public List<ClienteModel> buscarClientePorNome(String nome) {
        return clienteRepository.findByNomeContaining(nome);
    }

    /**
     * Busca um cliente pelo CPF (busca exata).
     */
    public Optional<ClienteModel> buscarClientePorCpf(String cpf) {
        return clienteRepository.findByCpf(cpf);
    }
}