package com.finan.orcamento.controller;

import com.finan.orcamento.model.OrcamentoModel;
import com.finan.orcamento.service.OrcamentoService;
import com.finan.orcamento.service.UsuarioService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/orcamentos")
public class OrcamentoController {

    @Autowired
    private OrcamentoService orcamentoService;

    @Autowired
    private UsuarioService usuarioService;

    @GetMapping
    public String getOrcamentoPage(@RequestParam(required = false) String descricao, Model model,
                                    @ModelAttribute("success") String success,
                                    @ModelAttribute("error") String error,
                                    @ModelAttribute("info") String info) {
        model.addAttribute("orcamentoModel", new OrcamentoModel());
        // Usuários são buscados via JavaScript na página por nome
        model.addAttribute("usuarios", java.util.List.of());
        // Clientes são buscados via JavaScript na página, não precisamos da lista completa
        model.addAttribute("clientes", java.util.List.of());
        // Se tem busca, busca por descrição, senão lista todos
        if (descricao != null && !descricao.trim().isEmpty()) {
            model.addAttribute("orcamentos", orcamentoService.buscarCadastroPorDescricao(descricao.trim()));
        } else {
            // Lista todos para mostrar após salvar
            model.addAttribute("orcamentos", orcamentoService.buscarTodosOrcamentos());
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
        
        return "orcamentoPage";
    }

    @PostMapping
    public String salvarOuAtualizar(@ModelAttribute OrcamentoModel orcamentoModel, RedirectAttributes redirectAttributes) {
        try {
            orcamentoModel.calcularIcms();
            orcamentoService.cadastrarOuAtualizar(orcamentoModel);
            if (orcamentoModel.getId() != null) {
                redirectAttributes.addFlashAttribute("success", "Orçamento atualizado com sucesso!");
            } else {
                redirectAttributes.addFlashAttribute("success", "Orçamento cadastrado com sucesso!");
            }
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Erro ao salvar orçamento: " + e.getMessage());
        }
        return "redirect:/orcamentos";
    }

    @GetMapping("/editar/{id}")
    public String editarOrcamento(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
        try {
            OrcamentoModel orcamento = orcamentoService.buscaId(id);
            if (orcamento == null) {
                redirectAttributes.addFlashAttribute("error", "Orçamento não encontrado!");
                return "redirect:/orcamentos";
            }
            model.addAttribute("orcamentoModel", orcamento);
            // Usuários e clientes são buscados via JavaScript na página
            model.addAttribute("usuarios", java.util.List.of());
            model.addAttribute("clientes", java.util.List.of());
            // Lista todos para mostrar na edição
            model.addAttribute("orcamentos", orcamentoService.buscarTodosOrcamentos());
            redirectAttributes.addFlashAttribute("info", "Editando orçamento #" + orcamento.getId());
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Erro ao carregar orçamento: " + e.getMessage());
            return "redirect:/orcamentos";
        }
        return "orcamentoPage";
    }

    @GetMapping("/delete/{id}")
    public String deleteOrcamento(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            orcamentoService.deletaOrcamento(id);
            redirectAttributes.addFlashAttribute("success", "Orçamento excluído com sucesso!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Erro ao excluir orçamento: " + e.getMessage());
        }
        return "redirect:/orcamentos";
    }

    @GetMapping("/buscarporDescricao")
    @ResponseBody
    public ResponseEntity<java.util.List<OrcamentoModel>> buscarPorDescricao(@RequestParam String descricao) {
        java.util.List<OrcamentoModel> orcamentos = orcamentoService.buscarCadastroPorDescricao(descricao);
        return ResponseEntity.ok(orcamentos);
    }
}