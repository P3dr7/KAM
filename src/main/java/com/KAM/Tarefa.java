package com.KAM;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class Tarefa {
    private String id;
    private String descricao;
    private LocalDateTime dataInicio;
    private LocalDateTime dataFim; // Será preenchido ao concluir
    private String status;

    // A MUDANÇA PRINCIPAL: Agora a lista guarda o registro completo
    private List<RegistroAtribuicao> historicoDeAtribuicoes;

    public Tarefa(String descricao, Usuario usuarioInicial) {
        this.id = UUID.randomUUID().toString(); // Gerando ID automaticamente
        this.descricao = descricao;
        this.status = "Pendente";
        this.dataInicio = LocalDateTime.now();
        this.historicoDeAtribuicoes = new ArrayList<>();

        // Cria o primeiro registro de atribuição com a data de início da tarefa
        this.historicoDeAtribuicoes.add(new RegistroAtribuicao(usuarioInicial, this.dataInicio));
    }

    public void repassarPara(Usuario novoUsuario) {
        // Adiciona um novo registro com o novo usuário e a data/hora ATUAL
        this.historicoDeAtribuicoes.add(new RegistroAtribuicao(novoUsuario, LocalDateTime.now()));
    }

    public void concluirTarefa() {
        this.dataFim = LocalDateTime.now();
        this.status = "Concluída";
    }

    // Retorna o usuário que está atualmente com a tarefa (o último da lista)
    public Usuario getResponsavelAtual() {
        if (historicoDeAtribuicoes.isEmpty()) {
            return null;
        }
        return historicoDeAtribuicoes.get(historicoDeAtribuicoes.size() - 1).getUsuario();
    }

    // --- Getters ---
    public String getId() { return id; }
    public String getDescricao() { return descricao; }
    public LocalDateTime getDataInicio() { return dataInicio; }
    public LocalDateTime getDataFim() { return dataFim; }
    public String getStatus() { return status; }
    public List<RegistroAtribuicao> getHistoricoDeAtribuicoes() { return historicoDeAtribuicoes; }
}
