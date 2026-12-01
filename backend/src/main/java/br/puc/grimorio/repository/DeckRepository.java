package br.puc.grimorio.repository;

import java.util.List;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;

import br.puc.grimorio.model.Deck;

public interface DeckRepository extends MongoRepository<Deck, Integer> {

	/** Decks em que a carta é comandante ou faz parte da lista. */
	@Query("{ $or: [ { 'commander': ?0 }, { 'cards': ?0 } ] }")
	List<Deck> findContainingCard(Integer cardId);
}
