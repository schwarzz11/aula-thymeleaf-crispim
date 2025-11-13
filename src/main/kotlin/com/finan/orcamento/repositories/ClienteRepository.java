package com.finan.orcamento.repositories;

import com.finan.orcamento.model.ClienteModel;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ClienteRepository extends JpaRepository<ClienteModel, Long> {

    // Métodos de busca adicionados conforme solicitado:

    /**
     * Busca clientes cujo nome contenha a string fornecida.
     * @param nome A string de busca para o nome.
     * @return Uma lista de ClienteModel que correspondem.
     */
    List<ClienteModel> findByNomeContaining(String nome);

    /**
     * Busca um cliente pelo seu CPF exato.
     * @param cpf O CPF a ser buscado.
     * @return Um Optional contendo o ClienteModel se encontrado.
     */
    Optional<ClienteModel> findByCpf(String cpf);
}