package br.puc.grimorio.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import br.puc.grimorio.exception.NotFoundException;
import br.puc.grimorio.model.Card;
import br.puc.grimorio.service.CardService;

@WebMvcTest(CardController.class)
@TestPropertySource(properties = "cors.allowed-origins=http://localhost:5173")
class CardControllerTest {

	@Autowired
	MockMvc mvc;

	@MockitoBean
	CardService service;

	private static Card card(int id, String name) {
		Card c = new Card();
		c.setId(id);
		c.setName(name);
		c.setTypeLine("Instant");
		c.setRarity("common");
		return c;
	}

	@Test
	void listaRepassaFiltros() throws Exception {
		when(service.list("bolt", "R", null)).thenReturn(List.of(card(27, "Lightning Bolt")));

		mvc.perform(get("/api/cards").param("name", "bolt").param("color", "R"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$[0].id").value(27))
				.andExpect(jsonPath("$[0].name").value("Lightning Bolt"));
	}

	@Test
	void buscaInexistenteDevolve404() throws Exception {
		when(service.findById(999)).thenThrow(new NotFoundException("Carta #999 não encontrada"));

		mvc.perform(get("/api/cards/999"))
				.andExpect(status().isNotFound())
				.andExpect(jsonPath("$.detail").value("Carta #999 não encontrada"));
	}

	@Test
	void cadastroDevolve201ComLocation() throws Exception {
		when(service.create(any(Card.class))).thenReturn(card(54, "Opt"));

		mvc.perform(post("/api/cards").contentType(MediaType.APPLICATION_JSON)
				.content("""
						{"name":"Opt","typeLine":"Instant","rarity":"common","manaCost":"{U}","colors":["U"]}
						"""))
				.andExpect(status().isCreated())
				.andExpect(header().string("Location", "/api/cards/54"))
				.andExpect(jsonPath("$.id").value(54));
	}

	@Test
	void cadastroInvalidoListaErrosPorCampo() throws Exception {
		mvc.perform(post("/api/cards").contentType(MediaType.APPLICATION_JSON)
				.content("""
						{"name":"","typeLine":"Instant","rarity":"lendaria","colors":["X"],"power":-1}
						"""))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.errors.name").exists())
				.andExpect(jsonPath("$.errors.rarity").exists())
				.andExpect(jsonPath("$.errors.colors").exists())
				.andExpect(jsonPath("$.errors.power").exists());
	}

	@Test
	void exclusaoDevolve204() throws Exception {
		mvc.perform(delete("/api/cards/{id}", 5)).andExpect(status().isNoContent());
	}

	@Test
	void atualizacaoUsaIdDaUrl() throws Exception {
		when(service.update(eq(5), any(Card.class))).thenReturn(card(5, "Novo nome"));

		mvc.perform(put("/api/cards/5")
				.contentType(MediaType.APPLICATION_JSON)
				.content("""
						{"id":999,"name":"Novo nome","typeLine":"Instant","rarity":"rare"}
						"""))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.id").value(5));
	}
}
