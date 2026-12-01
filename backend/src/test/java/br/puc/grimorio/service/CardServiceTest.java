package br.puc.grimorio.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import br.puc.grimorio.exception.NotFoundException;
import br.puc.grimorio.model.Card;
import br.puc.grimorio.model.Deck;
import br.puc.grimorio.repository.CardRepository;
import br.puc.grimorio.repository.DeckRepository;

@ExtendWith(MockitoExtension.class)
class CardServiceTest {

	@Mock
	CardRepository cards;

	@Mock
	DeckRepository decks;

	CardService service;

	@BeforeEach
	void setUp() {
		service = new CardService(cards, decks);
	}

	private static Card card(String name) {
		Card c = new Card();
		c.setName(name);
		c.setTypeLine("Creature — Elf Druid");
		c.setRarity("common");
		return c;
	}

	@Test
	void manaValueSomaSimbolos() {
		assertThat(CardService.manaValue("{3}{W}{W}{B}{B}")).isEqualTo(7);
		assertThat(CardService.manaValue("{X}{R}")).isEqualTo(1);
		assertThat(CardService.manaValue("{W/U}{2/G}")).isEqualTo(3);
		assertThat(CardService.manaValue("")).isZero();
	}

	@Test
	void typesIgnoraSupertiposESubtipos() {
		assertThat(CardService.types("Legendary Creature — Phyrexian Angel")).containsExactly("Creature");
		assertThat(CardService.types("Artifact Creature - Golem")).containsExactly("Artifact", "Creature");
		assertThat(CardService.types("Instant")).containsExactly("Instant");
	}

	@Test
	void createGeraProximoIdECamposDerivados() {
		when(cards.findTopByOrderByIdDesc()).thenReturn(Optional.of(withId(card("Old"), 53)));
		when(cards.save(any(Card.class))).thenAnswer(inv -> inv.getArgument(0));

		Card input = card("  Llanowar Elves ");
		input.setManaCost("{G}");
		input.setColors(List.of("g"));
		input.setOracleText("{T}: Add {G}.");
		input.setImage("https://example.com/elves.jpg");

		Card saved = service.create(input);

		assertThat(saved.getId()).isEqualTo(54);
		assertThat(saved.getName()).isEqualTo("Llanowar Elves");
		assertThat(saved.getManaValue()).isEqualTo(1);
		assertThat(saved.getColors()).containsExactly("G");
		assertThat(saved.getColorIdentity()).containsExactly("G");
		assertThat(saved.getTypes()).containsExactly("Creature");
		assertThat(saved.getArt()).isEqualTo("https://example.com/elves.jpg");
	}

	@Test
	void createNoBancoVazioComecaNoUm() {
		when(cards.findTopByOrderByIdDesc()).thenReturn(Optional.empty());
		when(cards.save(any(Card.class))).thenAnswer(inv -> inv.getArgument(0));

		assertThat(service.create(card("Primeira")).getId()).isEqualTo(1);
	}

	@Test
	void identidadeDeCorIncluiSimbolosDoTextoEmOrdemWubrg() {
		Card c = card("Híbrida");
		c.setColors(List.of("G", "W"));
		c.setOracleText("{2}{U}: Draw a card. {B/P}");

		assertThat(service.normalize(c).getColorIdentity()).containsExactly("W", "U", "B", "G");
		assertThat(c.getColors()).containsExactly("W", "G");
	}

	@Test
	void updateDeCartaInexistenteLanca404() {
		when(cards.findById(99)).thenReturn(Optional.empty());

		assertThatThrownBy(() -> service.update(99, card("X"))).isInstanceOf(NotFoundException.class);
		verify(cards, never()).save(any());
	}

	@Test
	void deleteRetiraCartaDosDecks() {
		Deck deck = new Deck();
		deck.setId(1);
		deck.setCommander(7);
		deck.setCards(new ArrayList<>(List.of(3, 7, 9)));
		when(cards.findById(7)).thenReturn(Optional.of(withId(card("Alvo"), 7)));
		when(decks.findContainingCard(7)).thenReturn(List.of(deck));

		service.delete(7);

		verify(cards).deleteById(7);
		assertThat(deck.getCommander()).isNull();
		assertThat(deck.getCards()).containsExactly(3, 9);
		verify(decks).saveAll(List.of(deck));
	}

	private static Card withId(Card c, int id) {
		c.setId(id);
		return c;
	}
}
