package br.puc.grimorio.service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import br.puc.grimorio.exception.NotFoundException;
import br.puc.grimorio.model.Card;
import br.puc.grimorio.model.Deck;
import br.puc.grimorio.repository.CardRepository;
import br.puc.grimorio.repository.DeckRepository;

@Service
public class DeckService {

	private final DeckRepository decks;
	private final CardRepository cards;

	public DeckService(DeckRepository decks, CardRepository cards) {
		this.decks = decks;
		this.cards = cards;
	}

	public List<Deck> list() {
		return decks.findAll(Sort.by("id"));
	}

	public Deck findById(Integer id) {
		return decks.findById(id).orElseThrow(() -> new NotFoundException("Deck #" + id + " não encontrado"));
	}

	/** Cartas do deck (comandante primeiro), como a relação treinador → Pokémon. */
	public List<Card> cardsOf(Integer id) {
		Deck deck = findById(id);
		List<Integer> ids = new ArrayList<>();
		if (deck.getCommander() != null) {
			ids.add(deck.getCommander());
		}
		ids.addAll(deck.getCards());

		Map<Integer, Card> byId = cards.findAllById(ids).stream()
				.collect(Collectors.toMap(Card::getId, Function.identity()));
		return ids.stream().map(byId::get).filter(Objects::nonNull).toList();
	}
}
