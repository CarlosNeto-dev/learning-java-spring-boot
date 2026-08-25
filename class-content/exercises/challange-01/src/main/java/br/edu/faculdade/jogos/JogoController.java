package br.edu.faculdade.jogos;

import java.util.List;
import java.time.Duration;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController 
public class JogoController {

  private final List<Jogo> jogos = List.of(
    new Jogo("Elden ring", "Souslike", "Difícil", true, Duration.ofDays(2).plus(Duration.ofHours(2))),
    new Jogo("Terraria", "Sandbox e RPG de Ação e Aventura", "Médio", true, Duration.ofDays(3).plus(Duration.ofHours(10))),
    new Jogo("Black Myth: Wukong", "RPG de Ação", "Difícil", false, Duration.ofDays(1).plus(Duration.ofHours(10))),
    new Jogo("Cuphead", "Run and Gun", "Difícil", false, Duration.ofHours(6).plus(Duration.ofMinutes(30)))
  );

  @GetMapping("/bem-vindo")
  public String boasVindas() {
    return "API de jogos de Netão está no ar. Divirta-se ao máximo :)";
  }

  @GetMapping("/destaque")
  public Jogo destaque() {
    return new Jogo("Elden ring", "Souslike", "Difícil", true, Duration.ofDays(2).plus(Duration.ofHours(2)));
  }

  @GetMapping("/jogos")
  public List<Jogo> jogos() {
    return jogos;
  }

}