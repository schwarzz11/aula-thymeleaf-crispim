package com.finan.orcamento.controller;

import com.finan.orcamento.model.UsuarioModel;
import com.finan.orcamento.service.UsuarioService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/usuarios")
public class UsuarioController {

    @Autowired
    private UsuarioService usuarioService;

    @GetMapping
    public String getUsuarioPage(@RequestParam(required = false) String nome, Model model) {
        model.addAttribute("usuarioModel", new UsuarioModel());
        // Busca por nome em vez de listar tudo
        if (nome != null && !nome.trim().isEmpty()) {
            model.addAttribute("usuarios", usuarioService.buscarUsuarioPorNome(nome.trim()));
        } else {
            // Lista todos para mostrar após salvar
            model.addAttribute("usuarios", usuarioService.buscarTodosUsuarios());
        }
        return "usuarioPage";
    }

    @PostMapping
    public String cadastraUsuario(@ModelAttribute UsuarioModel usuarioModel, RedirectAttributes redirectAttributes) {
        try {
            usuarioService.cadastrarUsuario(usuarioModel);
            redirectAttributes.addFlashAttribute("success", "Usuário cadastrado com sucesso!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Erro ao cadastrar usuário: " + e.getMessage());
        }
        return "redirect:/usuarios";
    }

    @GetMapping("/pesquisaid/{id}")
    @ResponseBody
    public ResponseEntity<UsuarioModel> buscarPorId(@PathVariable Long id) {
        UsuarioModel usuario = usuarioService.buscaId(id);
        return usuario != null ? ResponseEntity.ok(usuario) : ResponseEntity.notFound().build();
    }

    @GetMapping("/delete/{id}")
    public String deletarUsuario(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            usuarioService.deletaUsuario(id);
            redirectAttributes.addFlashAttribute("success", "Usuário excluído com sucesso!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Erro ao excluir usuário: " + e.getMessage());
        }
        return "redirect:/usuarios";
    }

    @GetMapping("/buscarpornome")
    @ResponseBody
    public ResponseEntity<List<UsuarioModel>> buscarPorNome(@RequestParam String nome) {
        List<UsuarioModel> usuarios = usuarioService.buscarUsuarioPorNome(nome);
        return ResponseEntity.ok(usuarios);
    }
}
