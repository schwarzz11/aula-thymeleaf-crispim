package com.finan.orcamento.service;

import com.finan.orcamento.model.UsuarioModel;
import com.finan.orcamento.repositories.UsuarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class UsuarioService {

    @Autowired
    private UsuarioRepository usuarioRepository;

    /**
     * Busca todos os usuários.
     */
    public List<UsuarioModel> buscarTodosUsuarios() {
        return usuarioRepository.findAll();
    }

    /**
     * Busca usuários pelo nome (busca parcial).
     * Substitui o método buscarUsuario() que usava findAll().
     */
    public List<UsuarioModel> buscarUsuarioPorNome(String nome) {
        if (nome == null || nome.trim().isEmpty()) {
            return List.of();
        }
        return usuarioRepository.findByNomeUsuarioContaining(nome);
    }

    public UsuarioModel buscaId(Long id) { return usuarioRepository.findById(id).orElse(null); }

    public UsuarioModel cadastrarUsuario(UsuarioModel usuarioModel) {
        return usuarioRepository.save(usuarioModel);
    }

    public void deletaUsuario(Long id) {
        usuarioRepository.deleteById(id);
    }
}
