package br.puc.grimorio.config;

import java.io.IOException;
import java.io.InputStream;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;

import br.puc.grimorio.model.Card;
import br.puc.grimorio.model.Deck;
import br.puc.grimorio.repository.CardRepository;
import br.puc.grimorio.repository.DeckRepository;
import tools.jackson.databind.ObjectMapper;

/**
 * Popula o MongoDB na primeira execução com data/cards-data.json
 * (53 cartas e 12 decks). Se as coleções já tiverem dados, não faz nada.
 */
@Component
@ConditionalOnProperty(name = "grimorio.seed", havingValue = "true", matchIfMissing = true)
public class DataSeeder implements CommandLineRunner {

	private static final Logger log = LoggerFactory.getLogger(DataSeeder.class);

	record SeedData(List<Card> cards, List<Deck> decks) {
	}

	private final CardRepository cards;
	private final DeckRepository decks;
	private final ObjectMapper mapper;

	public DataSeeder(CardRepository cards, DeckRepository decks, ObjectMapper mapper) {
		this.cards = cards;
		this.decks = decks;
		this.mapper = mapper;
	}

	@Override
	public void run(String... args) throws IOException {
		if (cards.count() > 0 || decks.count() > 0) {
			log.info("MongoDB já populado: {} cartas, {} decks", cards.count(), decks.count());
			return;
		}
		try (InputStream in = new ClassPathResource("data/cards-data.json").getInputStream()) {
			SeedData data = mapper.readValue(in, SeedData.class);
			cards.saveAll(data.cards());
			decks.saveAll(data.decks());
			log.info("MongoDB populado: {} cartas, {} decks", data.cards().size(), data.decks().size());
		}
	}
}
