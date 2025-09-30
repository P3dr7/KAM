package com.KAM;

import java.util.UUID;

public class Usuario {
    private String id;
    private String nome;

    public Usuario(String nome) {
        this.id = UUID.randomUUID().toString(); // Gera um ID único
        this.nome = nome;
    }

    // Seus Getters e Setters
    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    // Método útil para imprimir o objeto de forma legível
    @Override
    public String toString() {
        return "Usuario{" +
                "id='" + id + '\'' +
                ", nome='" + nome + '\'' +
                '}';
    }
}