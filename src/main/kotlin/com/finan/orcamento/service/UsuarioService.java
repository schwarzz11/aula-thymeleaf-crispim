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

    public List<UsuarioModel> buscarUsuario() { return usuarioRepository.findAll(); }

    public UsuarioModel buscaId(Long id) { return usuarioRepository.findById(id).orElse(null); }

    public UsuarioModel cadastrarUsuario(UsuarioModel usuarioModel) {
        return usuarioRepository.save(usuarioModel);
    }

    public void deletaUsuario(Long id) {
        usuarioRepository.deleteById(id);
    }
}
