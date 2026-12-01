package br.puc.grimorio.model;

import java.util.ArrayList;
import java.util.List;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

/**
 * Deck Commander, equivalente ao Treinador da Pokédex. Documento da coleção "decks".
 *
 * As tabelas Trainers + Rel_Trainer_Pokemon do Script_Pokedex.sql viram um documento
 * que guarda as referências (ids) das cartas, no lugar da tabela de relação.
 * As insígnias são derivadas da identidade de cor do comandante.
 */
@Document("decks")
public class Deck {

	@Id
	private Integer id;

	private String name;

	/** Id da carta comandante (null se a carta foi excluída). */
	private Integer commander;

	/** Ids das demais cartas do deck. */
	private List<Integer> cards = new ArrayList<>();

	public Integer getId() { return id; }
	public void setId(Integer id) { this.id = id; }

	public String getName() { return name; }
	public void setName(String name) { this.name = name; }

	public Integer getCommander() { return commander; }
	public void setCommander(Integer commander) { this.commander = commander; }

	public List<Integer> getCards() { return cards; }
	public void setCards(List<Integer> cards) { this.cards = cards; }
}
