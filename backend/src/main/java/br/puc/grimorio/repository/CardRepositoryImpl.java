package br.puc.grimorio.repository;

import java.util.List;
import java.util.regex.Pattern;

import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.util.StringUtils;

import br.puc.grimorio.model.Card;

/** Implementação de {@link CardRepositoryCustom}; o Spring Data liga pelo sufixo "Impl". */
class CardRepositoryImpl implements CardRepositoryCustom {

	private final MongoTemplate mongo;

	CardRepositoryImpl(MongoTemplate mongo) {
		this.mongo = mongo;
	}

	@Override
	public List<Card> search(String name, String color, String type) {
		Query query = new Query().with(Sort.by("id"));

		if (StringUtils.hasText(name)) {
			// Pattern.quote: o texto digitado é literal, não uma expressão regular.
			query.addCriteria(Criteria.where("name").regex(Pattern.quote(name.trim()), "i"));
		}
		if (StringUtils.hasText(color)) {
			String c = color.trim().toUpperCase();
			// "C" = incolor (lista de cores vazia). Nas demais, o Mongo casa o valor com qualquer item do array.
			query.addCriteria("C".equals(c) ? Criteria.where("colors").size(0) : Criteria.where("colors").is(c));
		}
		if (StringUtils.hasText(type)) {
			query.addCriteria(Criteria.where("types").regex("^" + Pattern.quote(type.trim()) + "$", "i"));
		}
		return mongo.find(query, Card.class);
	}
}
