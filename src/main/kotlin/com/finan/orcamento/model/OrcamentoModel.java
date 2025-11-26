package com.finan.orcamento.model;

import com.finan.orcamento.model.enums.IcmsEstados;
import jakarta.persistence.*;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Objects;

@Entity
@Table(name="orcamento")
public class OrcamentoModel implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    private IcmsEstados icmsEstados;

    @Column(name="valor_orcamento")
    private BigDecimal valorOrcamento;

    @Column(name="valor_icms")
    private BigDecimal valorICMS;

    @Column(columnDefinition = "TEXT")
    private String descricao;

    @Column(name="data_orcamento")
    private LocalDate dataOrcamento;

    @ManyToOne
    @JoinColumn(name="usuario_id", referencedColumnName="id")
    private UsuarioModel usuario;

    // --- NOVA LINHA ADICIONADA ---
    @ManyToOne
    @JoinColumn(name="cliente_id", referencedColumnName="id")
    private ClienteModel cliente;

    public void calcularIcms() {
        if (this.icmsEstados != null && this.valorOrcamento != null) {
            this.valorICMS = this.icmsEstados.getStrategy().calcular(this.valorOrcamento);
        }
    }

    public OrcamentoModel() {}

    // Getters e Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public IcmsEstados getIcmsEstados() { return icmsEstados; }
    public void setIcmsEstados(IcmsEstados icmsEstados) { this.icmsEstados = icmsEstados; }

    public BigDecimal getValorOrcamento() { return valorOrcamento; }
    public void setValorOrcamento(BigDecimal valorOrcamento) { this.valorOrcamento = valorOrcamento; }

    public BigDecimal getValorICMS() { return valorICMS; }
    public void setValorICMS(BigDecimal valorICMS) { this.valorICMS = valorICMS; }

    public String getDescricao() { return descricao; }
    public void setDescricao(String descricao) { this.descricao = descricao; }

    public LocalDate getDataOrcamento() { return dataOrcamento; }
    public void setDataOrcamento(LocalDate dataOrcamento) { this.dataOrcamento = dataOrcamento; }

    public UsuarioModel getUsuario() { return usuario; }
    public void setUsuario(UsuarioModel usuario) { this.usuario = usuario; }

    public ClienteModel getCliente() { return cliente; }
    public void setCliente(ClienteModel cliente) { this.cliente = cliente; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof OrcamentoModel that)) return false;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() { return Objects.hash(id); }
}