package com.finan.orcamento.controller;

import com.finan.orcamento.model.OrcamentoModel;
import com.finan.orcamento.service.OrcamentoService;
import com.finan.orcamento.service.UsuarioService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/orcamentos")
public class OrcamentoController {

    @Autowired
    private OrcamentoService orcamentoService;

    @Autowired
    private UsuarioService usuarioService;

    @GetMapping
    public String getOrcamentoPage(Model model) {
        model.addAttribute("orcamentoModel", new OrcamentoModel());
        model.addAttribute("usuarios", usuarioService.buscarUsuario());
        model.addAttribute("orcamentos", orcamentoService.buscarCadastro());
        return "orcamentoPage";
    }

    @PostMapping
    public String salvarOuAtualizar(@ModelAttribute OrcamentoModel orcamentoModel) {
        orcamentoService.cadastrarOuAtualizar(orcamentoModel);
        return "redirect:/orcamentos";
    }

    @GetMapping("/editar/{id}")
    public String editarOrcamento(@PathVariable Long id, Model model) {
        OrcamentoModel orcamento = orcamentoService.buscaId(id);
        model.addAttribute("orcamentoModel", orcamento);
        model.addAttribute("usuarios", usuarioService.buscarUsuario());
        model.addAttribute("orcamentos", orcamentoService.buscarCadastro());
        return "orcamentoPage";
    }

    @GetMapping("/delete/{id}")
    public String deleteOrcamento(@PathVariable Long id) {
        orcamentoService.deletaOrcamento(id);
        return "redirect:/orcamentos";
    }
}
