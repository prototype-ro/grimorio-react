package br.puc.grimorio.repository;

import java.util.Optional;

import org.springframework.data.mongodb.repository.MongoRepository;

import br.puc.grimorio.model.Card;

public interface CardRepository extends MongoRepository<Card, Integer>, CardRepositoryCustom {

	/** Carta de maior número, usada para gerar o próximo id. */
	Optional<Card> findTopByOrderByIdDesc();
}
