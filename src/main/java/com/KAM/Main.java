package com.KAM;

import java.time.Duration;
import java.util.Map;


public class Main {
    public static void main(String[] args) throws InterruptedException {
        // 1. CONFIGURAÇÃO INICIAL
        GerenciadorTarefas gerenciador = new GerenciadorTarefas();

        // Criando os usuários
        Usuario kam = new Usuario("Pedro (KAM)");
        Usuario analistaA = new Usuario("Maria (Analista A)");
        Usuario analistaB = new Usuario("João (Analista B)");

        // Adicionando usuários ao sistema
        gerenciador.adicionarUsuario(kam);
        gerenciador.adicionarUsuario(analistaA);
        gerenciador.adicionarUsuario(analistaB);

        System.out.println("=====================================================");
        System.out.println("INICIANDO SIMULAÇÃO DE FLUXO DE TAREFA");
        System.out.println("=====================================================");

        // 2. EXECUÇÃO DO FLUXO DA TAREFA
        Tarefa tarefa1 = gerenciador.criarTarefa("Preparar apresentação para Cliente X", analistaA);

        // Simulando tempo de trabalho do Analista A
        System.out.println("... Maria está trabalhando na apresentação ...");
        Thread.sleep(2000); // Pausa de 2 segundos para simular 2 dias de trabalho

        gerenciador.repassarTarefa(tarefa1.getId(), analistaB);

        // Simulando tempo de trabalho do Analista B
        System.out.println("... João está buscando os dados financeiros ...");
        Thread.sleep(1000); // Pausa de 1 segundo para simular 1 dia de trabalho

        gerenciador.repassarTarefa(tarefa1.getId(), analistaA);

        // Simulando tempo de finalização do Analista A
        System.out.println("... Maria está finalizando a apresentação ...");
        Thread.sleep(1500); // Pausa de 1.5 segundos

        gerenciador.concluirTarefa(tarefa1.getId());

        System.out.println("\n=====================================================");
        System.out.println("RELATÓRIO FINAL DA TAREFA");
        System.out.println("=====================================================");

        // 3. EXIBIÇÃO DAS MÉTRICAS

        // Lead Time
        Duration leadTime = gerenciador.calcularLeadTime(tarefa1);
        System.out.println(
                ">> Lead Time Total da Tarefa: " + GerenciadorTarefas.formatarDuracao(leadTime) + " (HH:MM:SS)");

        // Tempo por Usuário
        System.out.println("\n>> Tempo de posse por usuário nesta tarefa:");
        Map<Usuario, Duration> tempoPorUsuario = gerenciador.calcularTempoPorUsuarioNaTarefa(tarefa1);
        tempoPorUsuario.forEach((usuario, duracao) -> {System.out.println("- " + usuario.getNome() + ": " + GerenciadorTarefas.formatarDuracao(duracao));});

        // Para o tempo médio geral, vamos criar e concluir mais uma tarefa rapidamente
        // para que o cálculo faça mais sentido.
        System.out.println("\n... Simulando outra tarefa para o cálculo da média ...");
        Tarefa tarefa2 = gerenciador.criarTarefa("Enviar e-mail de follow-up", analistaB);
        Thread.sleep(500);
        gerenciador.concluirTarefa(tarefa2.getId());

        System.out.println("\n>> Tempo Médio Geral por Usuário (em todas as tarefas concluídas):");
        Map<String, String> mediaGeral = gerenciador.calcularTempoMedioGeralPorUsuario();
        mediaGeral.forEach((nomeUsuario, tempoMedio) -> {
            System.out.println("- " + nomeUsuario + ": " + tempoMedio);
        });
    }
}
