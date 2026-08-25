package br.edu.faculdade.jogos;

import org.springframework.stereotype.Repository;
import java.time.Duration;
import java.util.List;

@Repository
public class JogoRepository {
    public List<Jogo> jogos() {
        return List.of (
        new Jogo("Elden ring", "Souslike", "Difícil", true, Duration.ofDays(2).plus(Duration.ofHours(2))),
        new Jogo("Terraria", "Sandbox e RPG de Ação e Aventura", "Médio", true, Duration.ofDays(3).plus(Duration.ofHours(10))),
        new Jogo("Black Myth: Wukong", "RPG de Ação", "Difícil", false, Duration.ofDays(1).plus(Duration.ofHours(10))),
        new Jogo("Cuphead", "Run and Gun", "Difícil", false, Duration.ofHours(6).plus(Duration.ofMinutes(30)))
        );
    }
}