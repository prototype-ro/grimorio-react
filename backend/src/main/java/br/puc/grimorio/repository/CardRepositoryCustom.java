package br.puc.grimorio.repository;

import java.util.List;

import br.puc.grimorio.model.Card;

/** Consulta com filtros opcionais combinados (nome, cor e tipo). */
public interface CardRepositoryCustom {

	List<Card> search(String name, String color, String type);
}
