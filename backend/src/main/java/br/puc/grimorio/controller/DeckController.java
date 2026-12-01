package br.puc.grimorio.controller;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import br.puc.grimorio.model.Card;
import br.puc.grimorio.model.Deck;
import br.puc.grimorio.service.DeckService;

/** Decks Commander, equivalentes aos treinadores. */
@RestController
@RequestMapping("/api/decks")
public class DeckController {

	private final DeckService service;

	public DeckController(DeckService service) {
		this.service = service;
	}

	@GetMapping
	public List<Deck> list() {
		return service.list();
	}

	@GetMapping("/{id}")
	public Deck get(@PathVariable Integer id) {
		return service.findById(id);
	}

	/** Relação deck → cartas, com os documentos completos. */
	@GetMapping("/{id}/cards")
	public List<Card> cards(@PathVariable Integer id) {
		return service.cardsOf(id);
	}
}
