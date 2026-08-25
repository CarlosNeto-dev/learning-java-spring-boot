package br.edu.faculdade.jogos;

import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController 
public class JogoController {

  private final CatalogoService service;

  public JogoController(CatalogoService service) {
    this.service = service;
  }

  @GetMapping("/bem-vindo")
  public String boasVindas() {
    return "API de jogos de Netão está no ar. Divirta-se ao máximo!";
  }

  @GetMapping("/destaque")
  public Jogo destaque() {
    return service.todosOsJogos().get(0);
  }

  @GetMapping("/jogos")
  public List<Jogo> jogos() {
    return service.dificuldadeDificil();
  }

}