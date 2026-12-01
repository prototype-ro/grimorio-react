package br.puc.grimorio.model;

import java.util.ArrayList;
import java.util.List;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

/**
 * Carta de Magic, equivalente ao Pokémon da Pokédex. Documento da coleção "cards".
 *
 * As tabelas Pokemon + Rel_Pokemon_Type + Types do Script_Pokedex.sql viram um único
 * documento: as cores (os "tipos") ficam embutidas como array, sem tabela de relação.
 */
@Document("cards")
public class Card {

	private static final String URL = "^$|^https?://\\S+$";

	/** Número sequencial da carta (#001). Gerado pela API no cadastro. */
	@Id
	private Integer id;

	@NotBlank(message = "Informe o nome da carta")
	@Size(max = 150, message = "Nome com no máximo 150 caracteres")
	private String name;

	/** Custo no formato do Scryfall, ex.: {2}{U}{U}. */
	@Pattern(regexp = "^(\\{[^{}]+\\})*$", message = "Use o formato {2}{U}{U}")
	@Size(max = 60, message = "Custo com no máximo 60 caracteres")
	private String manaCost = "";

	/** Custo de mana convertido. Calculado pela API a partir de manaCost. */
	private Integer manaValue;

	@NotBlank(message = "Informe a linha de tipo, ex.: Creature — Elf Druid")
	@Size(max = 150, message = "Linha de tipo com no máximo 150 caracteres")
	private String typeLine;

	/** Tipos principais (Creature, Instant...). Derivados de typeLine pela API. */
	private List<String> types = new ArrayList<>();

	/** Cores da carta: W, U, B, R, G. Lista vazia = incolor. */
	private List<@Pattern(regexp = "[WUBRGwubrg]", message = "Cores válidas: W, U, B, R, G") String> colors = new ArrayList<>();

	/** Identidade de cor (usada nas "insígnias" dos decks). Calculada pela API. */
	private List<String> colorIdentity = new ArrayList<>();

	@Min(value = 0, message = "Poder mínimo 0")
	@Max(value = 99, message = "Poder máximo 99")
	private Integer power;

	@Min(value = 0, message = "Resistência mínima 0")
	@Max(value = 99, message = "Resistência máxima 99")
	private Integer toughness;

	@NotBlank(message = "Informe a raridade")
	@Pattern(regexp = "common|uncommon|rare|mythic", message = "Raridade: common, uncommon, rare ou mythic")
	private String rarity;

	@Size(max = 100, message = "Coleção com no máximo 100 caracteres")
	private String set;

	@Size(max = 2000, message = "Texto com no máximo 2000 caracteres")
	private String oracleText = "";

	/** Posição no ranking do EDHREC (menor = mais popular). */
	@Positive(message = "Rank EDHREC deve ser positivo")
	private Integer edhrecRank;

	@Pattern(regexp = URL, message = "URL da imagem inválida")
	private String image = "";

	@Pattern(regexp = URL, message = "URL da arte inválida")
	private String art = "";

	@Pattern(regexp = URL, message = "URL do Scryfall inválida")
	private String scryfall = "";

	public Integer getId() { return id; }
	public void setId(Integer id) { this.id = id; }

	public String getName() { return name; }
	public void setName(String name) { this.name = name; }

	public String getManaCost() { return manaCost; }
	public void setManaCost(String manaCost) { this.manaCost = manaCost; }

	public Integer getManaValue() { return manaValue; }
	public void setManaValue(Integer manaValue) { this.manaValue = manaValue; }

	public String getTypeLine() { return typeLine; }
	public void setTypeLine(String typeLine) { this.typeLine = typeLine; }

	public List<String> getTypes() { return types; }
	public void setTypes(List<String> types) { this.types = types; }

	public List<String> getColors() { return colors; }
	public void setColors(List<String> colors) { this.colors = colors; }

	public List<String> getColorIdentity() { return colorIdentity; }
	public void setColorIdentity(List<String> colorIdentity) { this.colorIdentity = colorIdentity; }

	public Integer getPower() { return power; }
	public void setPower(Integer power) { this.power = power; }

	public Integer getToughness() { return toughness; }
	public void setToughness(Integer toughness) { this.toughness = toughness; }

	public String getRarity() { return rarity; }
	public void setRarity(String rarity) { this.rarity = rarity; }

	public String getSet() { return set; }
	public void setSet(String set) { this.set = set; }

	public String getOracleText() { return oracleText; }
	public void setOracleText(String oracleText) { this.oracleText = oracleText; }

	public Integer getEdhrecRank() { return edhrecRank; }
	public void setEdhrecRank(Integer edhrecRank) { this.edhrecRank = edhrecRank; }

	public String getImage() { return image; }
	public void setImage(String image) { this.image = image; }

	public String getArt() { return art; }
	public void setArt(String art) { this.art = art; }

	public String getScryfall() { return scryfall; }
	public void setScryfall(String scryfall) { this.scryfall = scryfall; }
}
