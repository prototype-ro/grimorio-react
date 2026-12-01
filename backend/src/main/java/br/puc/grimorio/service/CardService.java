package br.puc.grimorio.service;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import br.puc.grimorio.exception.NotFoundException;
import br.puc.grimorio.model.Card;
import br.puc.grimorio.model.Deck;
import br.puc.grimorio.repository.CardRepository;
import br.puc.grimorio.repository.DeckRepository;

@Service
public class CardService {

	/** Ordem tradicional das cores de Magic. */
	private static final List<String> WUBRG = List.of("W", "U", "B", "R", "G");
	private static final Set<String> SUPERTYPES = Set.of("Legendary", "Basic", "Snow", "World");
	private static final Pattern SYMBOL = Pattern.compile("\\{([^{}]+)\\}");

	private final CardRepository cards;
	private final DeckRepository decks;

	public CardService(CardRepository cards, DeckRepository decks) {
		this.cards = cards;
		this.decks = decks;
	}

	public List<Card> list(String name, String color, String type) {
		return cards.search(name, color, type);
	}

	public Card findById(Integer id) {
		return cards.findById(id).orElseThrow(() -> new NotFoundException("Carta #" + id + " não encontrada"));
	}

	public Card create(Card card) {
		card.setId(nextId());
		return cards.save(normalize(card));
	}

	public Card update(Integer id, Card card) {
		findById(id);
		card.setId(id);
		return cards.save(normalize(card));
	}

	/** Exclui a carta e a retira dos decks em que aparece. */
	public void delete(Integer id) {
		findById(id);
		cards.deleteById(id);

		List<Deck> affected = decks.findContainingCard(id);
		for (Deck deck : affected) {
			deck.getCards().remove(id);
			if (id.equals(deck.getCommander())) {
				deck.setCommander(null);
			}
		}
		decks.saveAll(affected);
	}

	private Integer nextId() {
		return cards.findTopByOrderByIdDesc().map(c -> c.getId() + 1).orElse(1);
	}

	/** Limpa a entrada e calcula os campos derivados (custo, tipos e identidade de cor). */
	Card normalize(Card card) {
		card.setName(card.getName().trim());
		card.setManaCost(card.getManaCost() == null ? "" : card.getManaCost().trim());
		card.setTypeLine(card.getTypeLine().trim());
		card.setRarity(card.getRarity().toLowerCase());
		card.setOracleText(card.getOracleText() == null ? "" : card.getOracleText().trim());
		card.setSet(card.getSet() == null ? "" : card.getSet().trim());
		card.setImage(card.getImage() == null ? "" : card.getImage().trim());
		card.setArt(StringUtils.hasText(card.getArt()) ? card.getArt().trim() : card.getImage());
		card.setScryfall(card.getScryfall() == null ? "" : card.getScryfall().trim());

		card.setColors(sortColors(card.getColors() == null ? List.of() : card.getColors()));
		card.setManaValue(manaValue(card.getManaCost()));
		card.setTypes(types(card.getTypeLine()));

		List<String> identity = new ArrayList<>(card.getColors());
		identity.addAll(colorsInSymbols(card.getManaCost()));
		identity.addAll(colorsInSymbols(card.getOracleText()));
		card.setColorIdentity(sortColors(identity));
		return card;
	}

	/** {3}{W}{W} = 5. X conta 0; híbrido {W/U} conta 1; {2/W} conta 2. */
	static int manaValue(String manaCost) {
		int total = 0;
		Matcher m = SYMBOL.matcher(manaCost);
		while (m.find()) {
			String sym = m.group(1).toUpperCase();
			if (sym.matches("\\d+")) {
				total += Integer.parseInt(sym);
			} else if (sym.contains("/")) {
				total += Arrays.stream(sym.split("/")).filter(p -> p.matches("\\d+"))
						.mapToInt(Integer::parseInt).max().orElse(1);
			} else if (!sym.matches("[XYZ]")) {
				total += 1;
			}
		}
		return total;
	}

	/** "Legendary Creature — Elf Druid" vira [Creature]. */
	static List<String> types(String typeLine) {
		String main = typeLine.split("—|\\s-\\s")[0].trim();
		return Arrays.stream(main.split("\\s+"))
				.filter(t -> !t.isBlank() && !SUPERTYPES.contains(t))
				.toList();
	}

	private static List<String> colorsInSymbols(String text) {
		List<String> found = new ArrayList<>();
		Matcher m = SYMBOL.matcher(text);
		while (m.find()) {
			for (String part : m.group(1).toUpperCase().split("/")) {
				if (WUBRG.contains(part)) {
					found.add(part);
				}
			}
		}
		return found;
	}

	private static List<String> sortColors(List<String> colors) {
		return new LinkedHashSet<>(colors.stream().map(String::toUpperCase).toList()).stream()
				.filter(WUBRG::contains)
				.sorted(Comparator.comparingInt(WUBRG::indexOf))
				.toList();
	}
}
