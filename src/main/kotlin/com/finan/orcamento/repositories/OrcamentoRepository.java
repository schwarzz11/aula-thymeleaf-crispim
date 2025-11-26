package com.finan.orcamento.repositories;

import com.finan.orcamento.model.OrcamentoModel;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Repository
public interface OrcamentoRepository extends JpaRepository<OrcamentoModel, Long> {
    // Busca por descrição (para não listar tudo)
    List<OrcamentoModel> findByDescricaoContaining(String descricao);
    
    // Métodos para relatórios
    // Busca orçamentos de um cliente com valores entre x e y
    List<OrcamentoModel> findByClienteIdAndValorOrcamentoBetween(Long clienteId, BigDecimal valorMin, BigDecimal valorMax);
    
    // Busca orçamentos de um cliente com datas entre x e y
    List<OrcamentoModel> findByClienteIdAndDataOrcamentoBetween(Long clienteId, LocalDate dataInicio, LocalDate dataFim);
    
    // Busca todos os orçamentos de um cliente
    List<OrcamentoModel> findByClienteId(Long clienteId);
    
    // Métodos para relatórios de usuário/funcionário
    // Busca orçamentos de um usuário/funcionário com valores entre x e y
    List<OrcamentoModel> findByUsuarioIdAndValorOrcamentoBetween(Long usuarioId, BigDecimal valorMin, BigDecimal valorMax);
    
    // Busca orçamentos de um usuário/funcionário com datas entre x e y
    List<OrcamentoModel> findByUsuarioIdAndDataOrcamentoBetween(Long usuarioId, LocalDate dataInicio, LocalDate dataFim);
    
    // Busca todos os orçamentos de um usuário/funcionário
    List<OrcamentoModel> findByUsuarioId(Long usuarioId);
}
