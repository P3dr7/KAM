package com.KAM;
import java.time.LocalDateTime;
public class RegistroAtribuicao {
    private Usuario usuario;
    private LocalDateTime dataDeAtribuicao;

    public RegistroAtribuicao(Usuario usuario, LocalDateTime dataDeAtribuicao) {
        this.usuario = usuario;
        this.dataDeAtribuicao = dataDeAtribuicao;
    }

    public Usuario getUsuario() {
        return usuario;
    }

    public LocalDateTime getDataDeAtribuicao() {
        return dataDeAtribuicao;
    }

    @Override
    public String toString() {
        return "RegistroAtribuicao{" +
                "usuario=" + usuario.getNome() + // Usando o nome para clareza
                ", dataDeAtribuicao=" + dataDeAtribuicao +
                '}';
    }
}