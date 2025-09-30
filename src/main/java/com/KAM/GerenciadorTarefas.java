package com.KAM;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;


public class GerenciadorTarefas {

    // Usamos Mapas para encontrar usuários e tarefas por ID rapidamente.
    private final Map<String, Tarefa> tarefas;
    private final Map<String, Usuario> usuarios;

    public GerenciadorTarefas() {
        this.tarefas = new HashMap<>();
        this.usuarios = new HashMap<>();
    }

    // --- MÉTODOS DE GERENCIAMENTO ---

    public void adicionarUsuario(Usuario usuario) {
        this.usuarios.put(usuario.getId(), usuario);
    }

    public Tarefa criarTarefa(String descricao, Usuario usuarioInicial) {
        Tarefa novaTarefa = new Tarefa(descricao, usuarioInicial);
        this.tarefas.put(novaTarefa.getId(), novaTarefa);
        System.out.println("INFO: Tarefa '" + descricao + "' criada e atribuída a " + usuarioInicial.getNome());
        return novaTarefa;
    }

    public void repassarTarefa(String idTarefa, Usuario novoResponsavel) {
        Tarefa tarefa = tarefas.get(idTarefa);
        if (tarefa != null) {
            Usuario responsavelAntigo = tarefa.getResponsavelAtual();
            tarefa.repassarPara(novoResponsavel);
            System.out.println("INFO: Tarefa '" + tarefa.getDescricao() + "' repassada de " + responsavelAntigo.getNome() + " para " + novoResponsavel.getNome());
        } else {
            System.out.println("ERRO: Tarefa com ID " + idTarefa + " não encontrada.");
        }
    }

    public void concluirTarefa(String idTarefa) {
        Tarefa tarefa = tarefas.get(idTarefa);
        if (tarefa != null) {
            tarefa.concluirTarefa();
            System.out.println("INFO: Tarefa '" + tarefa.getDescricao() + "' concluída por " + tarefa.getResponsavelAtual().getNome());
        } else {
            System.out.println("ERRO: Tarefa com ID " + idTarefa + " não encontrada.");
        }
    }

    // --- MÉTODOS DE CÁLCULO DE MÉTRICAS ---

    /**
     * Calcula o Lead Time de uma tarefa (Tempo total do início ao fim).
     */
    public Duration calcularLeadTime(Tarefa tarefa) {
        if (tarefa.getStatus().equals("Concluída")) {
            return Duration.between(tarefa.getDataInicio(), tarefa.getDataFim());
        }
        // Retorna zero se a tarefa não foi concluída
        return Duration.ZERO;
    }

    /**
     * Calcula o tempo que cada usuário passou com uma tarefa específica.
     * Retorna um Mapa associando cada Usuário à sua Duração na tarefa.
     */
    public Map<Usuario, Duration> calcularTempoPorUsuarioNaTarefa(Tarefa tarefa) {
        Map<Usuario, Duration> tempoPorUsuario = new HashMap<>();
        List<RegistroAtribuicao> historico = tarefa.getHistoricoDeAtribuicoes();

        if (historico.isEmpty()) {
            return tempoPorUsuario;
        }

        // Itera pelo histórico para calcular o tempo de cada um
        for (int i = 0; i < historico.size(); i++) {
            RegistroAtribuicao atual = historico.get(i);
            LocalDateTime inicio = atual.getDataDeAtribuicao();
            LocalDateTime fim;

            if (i + 1 < historico.size()) {
                // Se não for o último, o tempo termina quando o próximo assume
                RegistroAtribuicao proximo = historico.get(i + 1);
                fim = proximo.getDataDeAtribuicao();
            } else {
                // Se for o último, o tempo termina quando a tarefa é concluída
                fim = tarefa.getDataFim();
            }

            if (fim != null) {
                Duration duracao = Duration.between(inicio, fim);
                // Acumula o tempo caso um usuário tenha recebido a tarefa mais de uma vez
                tempoPorUsuario.merge(atual.getUsuario(), duracao, Duration::plus);
            }
        }
        return tempoPorUsuario;
    }

    /**
     * Calcula o tempo médio que cada usuário leva em TODAS as tarefas concluídas.
     */
    public Map<String, String> calcularTempoMedioGeralPorUsuario() {
        Map<Usuario, Duration> tempoTotalPorUsuario = new HashMap<>();
        Map<Usuario, Integer> contagemTarefasPorUsuario = new HashMap<>();

        // Filtra apenas as tarefas concluídas para o cálculo
        List<Tarefa> tarefasConcluidas = tarefas.values().stream()
                .filter(t -> t.getStatus().equals("Concluída"))
                .collect(Collectors.toList());

        for (Tarefa tarefa : tarefasConcluidas) {
            Map<Usuario, Duration> tempoNestaTarefa = calcularTempoPorUsuarioNaTarefa(tarefa);
            tempoNestaTarefa.forEach((usuario, duracao) -> {
                tempoTotalPorUsuario.merge(usuario, duracao, Duration::plus);
                // Usamos o histórico único para não contar o mesmo usuário duas vezes na mesma tarefa
                tarefa.getHistoricoDeAtribuicoes().stream()
                        .map(RegistroAtribuicao::getUsuario)
                        .distinct()
                        .filter(u -> u.equals(usuario))
                        .forEach(u -> contagemTarefasPorUsuario.merge(u, 1, Integer::sum));
            });
        }

        // Formata o resultado final para exibição
        Map<String, String> resultadoFormatado = new HashMap<>();
        tempoTotalPorUsuario.forEach((usuario, tempoTotal) -> {
            int contagem = contagemTarefasPorUsuario.getOrDefault(usuario, 1);
            long mediaEmSegundos = tempoTotal.getSeconds() / contagem;
            resultadoFormatado.put(usuario.getNome(), formatarDuracao(Duration.ofSeconds(mediaEmSegundos)));
        });

        return resultadoFormatado;
    }

    // Método auxiliar para formatar a duração de forma legível
    public static String formatarDuracao(Duration duracao) {
        long segundos = duracao.getSeconds();
        long absSegundos = Math.abs(segundos);
        String positivo = String.format(
                "%d:%02d:%02d",
                absSegundos / 3600,
                (absSegundos % 3600) / 60,
                absSegundos % 60);
        return segundos < 0 ? "-" + positivo : positivo;
    }
}
