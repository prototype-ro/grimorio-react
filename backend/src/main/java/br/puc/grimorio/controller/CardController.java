package br.puc.grimorio.controller;

import java.net.URI;
import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import br.puc.grimorio.model.Card;
import br.puc.grimorio.service.CardService;
import jakarta.validation.Valid;

/** CRUD de cartas. Equivale ao /api/pokemons do enunciado. */
@RestController
@RequestMapping("/api/cards")
public class CardController {

	private final CardService service;

	public CardController(CardService service) {
		this.service = service;
	}

	/** Lista todas. Filtros opcionais: ?name=bolt&color=R&type=Instant (color=C para incolor). */
	@GetMapping
	public List<Card> list(@RequestParam(required = false) String name,
			@RequestParam(required = false) String color,
			@RequestParam(required = false) String type) {
		return service.list(name, color, type);
	}

	@GetMapping("/{id}")
	public Card get(@PathVariable Integer id) {
		return service.findById(id);
	}

	@PostMapping
	public ResponseEntity<Card> create(@Valid @RequestBody Card card) {
		Card saved = service.create(card);
		return ResponseEntity.created(URI.create("/api/cards/" + saved.getId())).body(saved);
	}

	@PutMapping("/{id}")
	public Card update(@PathVariable Integer id, @Valid @RequestBody Card card) {
		return service.update(id, card);
	}

	@DeleteMapping("/{id}")
	public ResponseEntity<Void> delete(@PathVariable Integer id) {
		service.delete(id);
		return ResponseEntity.noContent().build();
	}
}
