package com.finan.orcamento.controller;

import com.finan.orcamento.model.ClienteModel;
import com.finan.orcamento.service.ClienteService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model; // Certifique-se de usar este import
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@Controller
@RequestMapping("/clientes")
public class ClienteController {

    @Autowired
    private ClienteService clienteService;

    @GetMapping
    public String getClientePage(Model model) {
        // --- ESTAS DUAS LINHAS SÃO ESSENCIAIS PARA CORRIGIR O ERRO ---
        model.addAttribute("clienteModel", new ClienteModel()); // Adiciona um objeto vazio para o formulário de cadastro
        model.addAttribute("clientes", clienteService.buscarCliente()); // Adiciona a lista para a tabela
        return "clientePage";
    }

    @PostMapping
    public String salvarOuAtualizar(@ModelAttribute ClienteModel clienteModel) {
        clienteService.cadastrarOuAtualizar(clienteModel);
        return "redirect:/clientes"; // Redireciona para o @GetMapping acima, que vai recarregar os dados
    }

    @GetMapping("/editar/{id}")
    public String editarCliente(@PathVariable Long id, Model model) {
        ClienteModel cliente = clienteService.buscaId(id);

        // --- ESTAS DUAS LINHAS TAMBÉM SÃO ESSENCIAIS AQUI ---
        model.addAttribute("clienteModel", cliente); // Adiciona o cliente encontrado para popular o formulário
        model.addAttribute("clientes", clienteService.buscarCliente()); // Adiciona a lista para a tabela
        return "clientePage";
    }

    @GetMapping("/delete/{id}")
    public String deletarCliente(@PathVariable Long id) {
        clienteService.deletaCliente(id);
        return "redirect:/clientes";
    }

    // --- Endpoints de busca (não afetam a renderização da página) ---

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
}