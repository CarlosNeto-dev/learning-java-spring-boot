package br.edu.faculdade.jogos;

import java.time.Duration;

public record Jogo(
    String nome,
    String categoria,
    String dificuldade,
    boolean possuiMultiplayer,
    Duration tempoConclusao) { }
