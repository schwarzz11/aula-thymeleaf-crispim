package com.finan.orcamento.controller;

import com.finan.orcamento.model.ClienteModel;
import com.finan.orcamento.model.OrcamentoModel;
import com.finan.orcamento.service.ClienteService;
import com.finan.orcamento.service.OrcamentoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Controller
@RequestMapping("/clientes")
public class ClienteController {

    @Autowired
    private ClienteService clienteService;

    @Autowired
    private OrcamentoService orcamentoService;

    @GetMapping
    public String getClientePage(@RequestParam(required = false) String nome, Model model, 
                                  @ModelAttribute("success") String success,
                                  @ModelAttribute("error") String error,
                                  @ModelAttribute("info") String info) {
        model.addAttribute("clienteModel", new ClienteModel());
        // Se tem busca, busca por nome, senão lista todos
        if (nome != null && !nome.trim().isEmpty()) {
            model.addAttribute("clientes", clienteService.buscarClientePorNome(nome.trim()));
        } else {
            // Lista todos para mostrar após salvar
            model.addAttribute("clientes", clienteService.buscarTodosClientes());
        }
        
        // Garantir que as mensagens flash estão no Model
        if (success != null && !success.isEmpty()) {
            model.addAttribute("success", success);
        }
        if (error != null && !error.isEmpty()) {
            model.addAttribute("error", error);
        }
        if (info != null && !info.isEmpty()) {
            model.addAttribute("info", info);
        }
        
        return "clientePage";
    }

    @PostMapping
    public String salvarOuAtualizar(@ModelAttribute ClienteModel clienteModel, RedirectAttributes redirectAttributes) {
        try {
            clienteService.cadastrarOuAtualizar(clienteModel);
            if (clienteModel.getId() != null) {
                redirectAttributes.addFlashAttribute("success", "Cliente atualizado com sucesso!");
            } else {
                redirectAttributes.addFlashAttribute("success", "Cliente cadastrado com sucesso!");
            }
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Erro ao salvar cliente: " + e.getMessage());
        }
        return "redirect:/clientes"; // Redireciona para listar todos
    }

    @GetMapping("/editar/{id}")
    public String editarCliente(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
        try {
            ClienteModel cliente = clienteService.buscaId(id);
            if (cliente == null) {
                redirectAttributes.addFlashAttribute("error", "Cliente não encontrado!");
                return "redirect:/clientes";
            }
            model.addAttribute("clienteModel", cliente);
            model.addAttribute("clientes", clienteService.buscarTodosClientes());
            redirectAttributes.addFlashAttribute("info", "Editando cliente: " + cliente.getNome());
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Erro ao carregar cliente: " + e.getMessage());
            return "redirect:/clientes";
        }
        return "clientePage";
    }

    @GetMapping("/delete/{id}")
    public String deletarCliente(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            clienteService.deletaCliente(id);
            redirectAttributes.addFlashAttribute("success", "Cliente excluído com sucesso!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Erro ao excluir cliente: " + e.getMessage());
        }
        return "redirect:/clientes";
    }

    @GetMapping("/buscarpornome")
    @ResponseBody
    public ResponseEntity<List<ClienteModel>> buscarPorNome(@RequestParam String nome) {
        List<ClienteModel> clientes = clienteService.buscarClientePorNome(nome);
        return ResponseEntity.ok(clientes);
    }

    @GetMapping("/buscarporcpf")
    @ResponseBody
    public ResponseEntity<ClienteModel> buscarPorCpf(@RequestParam String cpf) {
        Optional<ClienteModel> cliente = clienteService.buscarClientePorCpf(cpf);
        return cliente.map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/relatorio/valores")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> buscarRelatorioPorValores(
            @RequestParam Long clienteId,
            @RequestParam BigDecimal valorMin,
            @RequestParam BigDecimal valorMax) {
        
        List<OrcamentoModel> orcamentos = orcamentoService.buscarPorClienteEValor(clienteId, valorMin, valorMax);
        BigDecimal totalGasto = orcamentos.stream()
                .map(o -> {
                    BigDecimal valorBase = o.getValorOrcamento() != null ? o.getValorOrcamento() : BigDecimal.ZERO;
                    BigDecimal valorIcms = o.getValorICMS() != null ? o.getValorICMS() : BigDecimal.ZERO;
                    return valorBase.add(valorIcms);
                })
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        
        Map<String, Object> resultado = new HashMap<>();
        resultado.put("orcamentos", orcamentos);
        resultado.put("totalGasto", totalGasto);
        resultado.put("quantidade", orcamentos.size());
        
        return ResponseEntity.ok(resultado);
    }

    @GetMapping("/relatorio/datas")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> buscarRelatorioPorDatas(
            @RequestParam Long clienteId,
            @RequestParam String dataInicio,
            @RequestParam String dataFim) {
        
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        LocalDate inicio = LocalDate.parse(dataInicio, formatter);
        LocalDate fim = LocalDate.parse(dataFim, formatter);
        
        List<OrcamentoModel> orcamentos = orcamentoService.buscarPorClienteEData(clienteId, inicio, fim);
        BigDecimal totalGasto = orcamentos.stream()
                .map(o -> {
                    BigDecimal valorBase = o.getValorOrcamento() != null ? o.getValorOrcamento() : BigDecimal.ZERO;
                    BigDecimal valorIcms = o.getValorICMS() != null ? o.getValorICMS() : BigDecimal.ZERO;
                    return valorBase.add(valorIcms);
                })
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        
        Map<String, Object> resultado = new HashMap<>();
        resultado.put("orcamentos", orcamentos);
        resultado.put("totalGasto", totalGasto);
        resultado.put("quantidade", orcamentos.size());
        
        return ResponseEntity.ok(resultado);
    }

    @GetMapping("/relatorio/usuario/valores")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> buscarRelatorioUsuarioPorValores(
            @RequestParam Long usuarioId,
            @RequestParam BigDecimal valorMin,
            @RequestParam BigDecimal valorMax) {
        
        List<OrcamentoModel> orcamentos = orcamentoService.buscarPorUsuarioEValor(usuarioId, valorMin, valorMax);
        BigDecimal totalGasto = orcamentos.stream()
                .map(o -> {
                    BigDecimal valorBase = o.getValorOrcamento() != null ? o.getValorOrcamento() : BigDecimal.ZERO;
                    BigDecimal valorIcms = o.getValorICMS() != null ? o.getValorICMS() : BigDecimal.ZERO;
                    return valorBase.add(valorIcms);
                })
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        
        Map<String, Object> resultado = new HashMap<>();
        resultado.put("orcamentos", orcamentos);
        resultado.put("totalGasto", totalGasto);
        resultado.put("quantidade", orcamentos.size());
        
        return ResponseEntity.ok(resultado);
    }

    @GetMapping("/relatorio/usuario/datas")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> buscarRelatorioUsuarioPorDatas(
            @RequestParam Long usuarioId,
            @RequestParam String dataInicio,
            @RequestParam String dataFim) {
        
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        LocalDate inicio = LocalDate.parse(dataInicio, formatter);
        LocalDate fim = LocalDate.parse(dataFim, formatter);
        
        List<OrcamentoModel> orcamentos = orcamentoService.buscarPorUsuarioEData(usuarioId, inicio, fim);
        BigDecimal totalGasto = orcamentos.stream()
                .map(o -> {
                    BigDecimal valorBase = o.getValorOrcamento() != null ? o.getValorOrcamento() : BigDecimal.ZERO;
                    BigDecimal valorIcms = o.getValorICMS() != null ? o.getValorICMS() : BigDecimal.ZERO;
                    return valorBase.add(valorIcms);
                })
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        
        Map<String, Object> resultado = new HashMap<>();
        resultado.put("orcamentos", orcamentos);
        resultado.put("totalGasto", totalGasto);
        resultado.put("quantidade", orcamentos.size());
        
        return ResponseEntity.ok(resultado);
    }
}
