package com.finan.orcamento.service;

import com.finan.orcamento.model.ClienteModel;
import com.finan.orcamento.model.OrcamentoModel;
import com.finan.orcamento.model.UsuarioModel;
import com.finan.orcamento.repositories.OrcamentoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Service
public class OrcamentoService {

    @Autowired
    private OrcamentoRepository orcamentoRepository;

    @Autowired
    private UsuarioService usuarioService;

    @Autowired
    private ClienteService clienteService;

    /**
     * Busca todos os orçamentos.
     */
    public List<OrcamentoModel> buscarTodosOrcamentos() {
        return orcamentoRepository.findAll();
    }

    /**
     * Busca orçamentos por descrição (busca parcial).
     */
    public List<OrcamentoModel> buscarCadastroPorDescricao(String descricao) {
        if (descricao == null || descricao.trim().isEmpty()) {
            return List.of();
        }
        return orcamentoRepository.findByDescricaoContaining(descricao);
    }

    // Métodos para relatórios
    public List<OrcamentoModel> buscarPorClienteEValor(Long clienteId, BigDecimal valorMin, BigDecimal valorMax) {
        return orcamentoRepository.findByClienteIdAndValorOrcamentoBetween(clienteId, valorMin, valorMax);
    }

    public List<OrcamentoModel> buscarPorClienteEData(Long clienteId, LocalDate dataInicio, LocalDate dataFim) {
        return orcamentoRepository.findByClienteIdAndDataOrcamentoBetween(clienteId, dataInicio, dataFim);
    }

    public List<OrcamentoModel> buscarPorCliente(Long clienteId) {
        return orcamentoRepository.findByClienteId(clienteId);
    }

    // Métodos para relatórios de usuário/funcionário
    public List<OrcamentoModel> buscarPorUsuarioEValor(Long usuarioId, BigDecimal valorMin, BigDecimal valorMax) {
        return orcamentoRepository.findByUsuarioIdAndValorOrcamentoBetween(usuarioId, valorMin, valorMax);
    }

    public List<OrcamentoModel> buscarPorUsuarioEData(Long usuarioId, LocalDate dataInicio, LocalDate dataFim) {
        return orcamentoRepository.findByUsuarioIdAndDataOrcamentoBetween(usuarioId, dataInicio, dataFim);
    }

    public List<OrcamentoModel> buscarPorUsuario(Long usuarioId) {
        return orcamentoRepository.findByUsuarioId(usuarioId);
    }

    public OrcamentoModel buscaId(Long id) {
        return orcamentoRepository.findById(id).orElse(null);
    }

    @Transactional
    public void cadastrarOuAtualizar(OrcamentoModel orcamentoModel) {
        // Se não tiver data, define como data atual
        if (orcamentoModel.getDataOrcamento() == null) {
            orcamentoModel.setDataOrcamento(LocalDate.now());
        }

        // Carrega as entidades relacionadas do banco de dados
        // para evitar erro de "transient instance"
        if (orcamentoModel.getUsuario() != null && orcamentoModel.getUsuario().getId() != null) {
            UsuarioModel usuario = usuarioService.buscaId(orcamentoModel.getUsuario().getId());
            if (usuario != null) {
                orcamentoModel.setUsuario(usuario);
            } else {
                orcamentoModel.setUsuario(null); // Remove se não encontrar
            }
        } else {
            orcamentoModel.setUsuario(null); // Garante que seja null se não tiver ID
        }

        if (orcamentoModel.getCliente() != null && orcamentoModel.getCliente().getId() != null) {
            ClienteModel cliente = clienteService.buscaId(orcamentoModel.getCliente().getId());
            if (cliente != null) {
                orcamentoModel.setCliente(cliente);
            } else {
                orcamentoModel.setCliente(null); // Remove se não encontrar
            }
        } else {
            orcamentoModel.setCliente(null); // Garante que seja null se não tiver ID
        }

        // Calcula o ICMS antes de salvar
        orcamentoModel.calcularIcms();

        orcamentoRepository.save(orcamentoModel);
    }

    public void deletaOrcamento(Long id) {
        orcamentoRepository.deleteById(id);
    }
}
