package br.edu.faculdade.jogos;

import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class CatalogoService {
    private final JogoRepository repository;

    public CatalogoService(JogoRepository repository) {
        this.repository = repository;
    }

    public List<Jogo> dificuldadeDificil() {
        return repository.jogos().stream().filter(j -> j.dificuldade().strip() == "Difícil").toList();
    }

    public List<Jogo> todosOsJogos() {
        return repository.jogos();
    }
}