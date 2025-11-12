package com.finan.orcamento.controller;

import com.finan.orcamento.model.UsuarioModel;
import com.finan.orcamento.service.UsuarioService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/usuarios")
public class UsuarioController {

    @Autowired
    private UsuarioService usuarioService;

    @GetMapping
    public String getUsuarioPage(Model model) {
        model.addAttribute("usuarioModel", new UsuarioModel());
        model.addAttribute("usuarios", usuarioService.buscarUsuario());
        return "usuarioPage";
    }

    @PostMapping
    public String cadastraUsuario(@ModelAttribute UsuarioModel usuarioModel) {
        usuarioService.cadastrarUsuario(usuarioModel);
        return "redirect:/usuarios";
    }

    @GetMapping("/pesquisaid/{id}")
    @ResponseBody
    public ResponseEntity<UsuarioModel> buscarPorId(@PathVariable Long id) {
        UsuarioModel usuario = usuarioService.buscaId(id);
        return usuario != null ? ResponseEntity.ok(usuario) : ResponseEntity.notFound().build();
    }

    @GetMapping("/delete/{id}")
    public String deletarUsuario(@PathVariable Long id) {
        usuarioService.deletaUsuario(id);
        return "redirect:/usuarios";
    }
}
