package com.finan.orcamento.service;

import com.finan.orcamento.model.OrcamentoModel;
import com.finan.orcamento.repositories.OrcamentoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class OrcamentoService {

    @Autowired
    private OrcamentoRepository orcamentoRepository;

    public List<OrcamentoModel> buscarCadastro() {
        return orcamentoRepository.findAll();
    }

    public OrcamentoModel buscaId(Long id) {
        return orcamentoRepository.findById(id).orElse(null);
    }

    public void cadastrarOuAtualizar(OrcamentoModel orcamentoModel) {
        orcamentoRepository.save(orcamentoModel);
    }

    public void deletaOrcamento(Long id) {
        orcamentoRepository.deleteById(id);
    }
}
