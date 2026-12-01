# Grimório: Pokédex de Magic

Atividade 03 (React + Vite) e Atividade 04 (Spring Boot + MongoDB). A Pokédex foi adaptada para cartas de **Magic: The Gathering**, com autorização do professor.

Na Atividade 04 o frontend deixou de ler o `cards-data.json` direto: os dados agora vêm de uma API REST em Spring Boot, que guarda tudo no MongoDB.

```text
Antes:  React → cards-data.json
Agora:  React + Vite → Spring Boot REST API → MongoDB
```

## Autores

Dupla, em Pair Programming:

- [prototype-ro](https://github.com/prototype-ro)
- [JTeixeiraz](https://github.com/JTeixeiraz)

## Pré-requisitos

- Node.js 20+ (frontend)
- Java 21+ (backend; o Maven vem junto pelo `mvnw`, não precisa instalar)
- MongoDB: uma conta no [MongoDB Atlas](https://www.mongodb.com/atlas) (gratuita) **ou** Docker para rodar um Mongo local

## Como executar

### 1. Configurar o MongoDB

**Opção A: MongoDB Atlas (recomendado)**

1. Crie um cluster gratuito (M0) no Atlas.
2. Em *Database Access*, crie um usuário e senha. Em *Network Access*, libere o seu IP.
3. Em *Database > Connect > Drivers*, copie a connection string.
4. Copie o modelo de variáveis e cole a string no `.env`:

```bash
cd backend
cp .env.example .env
# edite .env:
# MONGODB_URI=mongodb+srv://<usuario>:<senha>@<cluster>.mongodb.net/?retryWrites=true&w=majority
# MONGODB_DATABASE=grimorio
```

O `backend/.env` está no `.gitignore`: **as credenciais não vão para o GitHub**. Também dá para passar as mesmas variáveis pelo ambiente (`export MONGODB_URI=...`), que têm prioridade sobre o arquivo.

**Opção B: MongoDB local com Docker**

```bash
docker run -d --name grimorio-mongo -p 27017:27017 mongo:7
```

Sem `.env`, o backend usa `mongodb://localhost:27017/grimorio`.

### 2. Backend (Spring Boot, porta 8080)

```bash
cd backend
./mvnw spring-boot:run        # Windows: mvnw.cmd spring-boot:run
```

Na primeira execução, com as coleções vazias, o backend popula o MongoDB com as 53 cartas e os 12 decks de `src/main/resources/data/cards-data.json` (log: `MongoDB populado: 53 cartas, 12 decks`). Nas próximas, os dados que já estão no banco são mantidos. Para voltar ao estado inicial, apague o banco `grimorio` no Atlas (ou `docker rm -f grimorio-mongo`) e suba o backend de novo.

Testes: `./mvnw test` (não precisam de MongoDB).

### 3. Frontend (React + Vite, porta 5173)

```bash
cd frontend
npm install
npm run dev
```

Abra `http://localhost:5173`. Em desenvolvimento o Vite repassa `/api` para `http://localhost:8080`. Se a API estiver em outro endereço, crie `frontend/.env` com `VITE_API_URL=http://endereco/api` (veja `frontend/.env.example`).

Se o backend estiver desligado, a tela mostra o aviso e o botão **Tentar de novo**.

## API REST

Base: `http://localhost:8080/api`. Os endpoints de `cards` equivalem aos `/api/pokemons` do enunciado.

| Método | Endpoint | Descrição |
| --- | --- | --- |
| `GET` | `/api/cards` | Lista todas as cartas (ordenadas pelo número) |
| `GET` | `/api/cards?name=bolt` | Busca por nome (parcial, sem diferenciar maiúsculas) |
| `GET` | `/api/cards?color=R` | Consulta por cor, o "tipo" da Pokédex (`W`, `U`, `B`, `R`, `G`; `C` = incolor) |
| `GET` | `/api/cards?type=Instant` | Consulta pelo tipo da carta (Creature, Instant, Artifact…) |
| `GET` | `/api/cards/{id}` | Busca uma carta pelo número |
| `POST` | `/api/cards` | Cadastra uma carta (responde `201` com `Location`) |
| `PUT` | `/api/cards/{id}` | Atualiza uma carta |
| `DELETE` | `/api/cards/{id}` | Remove a carta e a retira dos decks (responde `204`) |
| `GET` | `/api/decks` | Lista os decks (os "treinadores") |
| `GET` | `/api/decks/{id}` | Busca um deck |
| `GET` | `/api/decks/{id}/cards` | Cartas do deck, com o comandante primeiro (relação deck → cartas) |

Os filtros podem ser combinados: `/api/cards?name=a&color=G`.

Exemplo de cadastro:

```bash
curl -X POST http://localhost:8080/api/cards \
  -H "Content-Type: application/json" \
  -d '{"name":"Llanowar Elves","manaCost":"{G}","typeLine":"Creature — Elf Druid","colors":["G"],"power":1,"toughness":1,"rarity":"common","oracleText":"{T}: Add {G}."}'
```

A API gera o número (`id`) e calcula `manaValue` (custo convertido), `types` e `colorIdentity`. Campos inválidos voltam com `400` e a mensagem de cada campo em `errors`:

```json
{ "status": 400, "detail": "Dados inválidos", "errors": { "name": "Informe o nome da carta", "rarity": "Raridade: common, uncommon, rare ou mythic" } }
```

Carta inexistente: `404` com `{"detail": "Carta #999 não encontrada"}`.

## Modelagem: do SQL para documentos

O `Script_Pokedex.sql` do professor está na raiz do repositório. Como na Atividade 03, cada tabela do script ganhou um equivalente de Magic, e o modelo relacional virou documentos:

| `Script_Pokedex.sql` (relacional) | MongoDB (documentos) |
| --- | --- |
| `Pokemon` (HP, Attack, Defense…) | coleção `cards` (poder, resistência, custo de mana, rank EDHREC) |
| `Types` + `Rel_Pokemon_Type` | array `colors` **dentro** do documento da carta (sem tabela de relação) |
| `Trainers` (Badges) | coleção `decks`; as insígnias são as cores da identidade do comandante |
| `Rel_Trainer_Pokemon` | array `cards` com os ids das cartas **dentro** do documento do deck |

As cores ficam embutidas porque são poucas e sempre lidas junto com a carta. Os decks guardam só referências (ids), porque a mesma carta aparece em vários decks e é editada pelo CRUD.

Documento da coleção `cards`:

```json
{
  "_id": 27,
  "name": "Meren of Clan Nel Toth",
  "manaCost": "{2}{B}{G}",
  "manaValue": 4,
  "typeLine": "Legendary Creature — Human Shaman",
  "types": ["Creature"],
  "colors": ["B", "G"],
  "colorIdentity": ["B", "G"],
  "power": 3,
  "toughness": 4,
  "rarity": "mythic",
  "set": "Tarkir: Dragonstorm Commander",
  "oracleText": "Whenever another creature you control dies, you get an experience counter. …",
  "edhrecRank": 1517,
  "image": "https://cards.scryfall.io/…",
  "art": "https://cards.scryfall.io/…",
  "scryfall": "https://scryfall.com/…"
}
```

Documento da coleção `decks`:

```json
{ "_id": 1, "name": "Atraxa", "commander": 3, "cards": [15, 14, 42, 11, 51, 45, 44, 4] }
```

## Adaptação Pokémon → Magic

| Pokédex | Grimório |
| --- | --- |
| Pokémon | Carta (53 cartas de Commander) |
| Número/ID | Número sequencial `#001` (ordem alfabética; novas cartas recebem o próximo número) |
| Tipo | Cor (Branco, Azul, Preto, Vermelho, Verde, Incolor) |
| HP / Attack / Defense / Sp. / Speed | Poder, Resistência, Custo de mana e Popularidade (rank EDHREC); só criaturas têm Poder/Resistência, as demais mostram `—` |
| Treinadores | Decks Commander (comandante + cartas) |
| Insígnias | Número de cores da identidade de cor do comandante |

## Funcionalidades

- **Cadastro, edição e exclusão** pela interface, persistidos no MongoDB pela API:
  - **+ Nova carta** no topo abre o formulário (nome, custo, tipo, cores, poder, resistência, raridade, coleção, texto e URLs de imagem). A pré-visualização mostra a imagem enquanto você digita; sem imagem, a carta usa um verso genérico
  - **Editar** e **Excluir** aparecem na Pokédex e nos detalhes da carta. A exclusão pede confirmação no próprio botão
  - Erros de validação da API aparecem embaixo de cada campo
- Visão **Pokédex** (padrão): carta grande em foco com inclinação 3D, brilho foil (mais forte em raras e míticas) e virada ao clicar, faixa de miniaturas e navegação por setas ← →. A visão em **Grade** continua disponível pelo botão no topo
- Lista de cartas com número, nome, cores, custo de mana, poder, resistência e CMC
- Pesquisa por nome ou número, atualizada a cada tecla
- Filtro por cor
- Detalhes em modal, carregados de `GET /api/cards/{id}`: imagem, tipo, texto, raridade, set e barras de atributos
- Seção Decks: 12 decks, com comandante, insígnias e cartas relacionadas (clique abre os detalhes da carta)
- **Boosters**: abre pacotes de 5 cartas com animação (pacote rasga, cartas viradas uma a uma). Raridade define as probabilidades (o último slot garante rara ou mítica) e os efeitos: brilho e partículas em incomuns, raras e míticas, tremor de tela e flash nas raras e míticas. A coleção fica salva no `localStorage` e as cartas inéditas recebem o selo NOVA
- Mensagem quando nenhuma carta é encontrada
- Comparação de duas cartas lado a lado (botão ⇄ no card), com destaque no melhor valor de cada atributo
- Extras: favoritos (salvos no `localStorage`), ordenação, carta aleatória, tema claro/escuro, layout responsivo

## Desafios opcionais feitos

- Consulta por tipo (cor) e pelo tipo da carta: `GET /api/cards?color=R`, `GET /api/cards?type=Instant`
- Busca por nome pela API: `GET /api/cards?name=bolt`
- Treinadores (decks) persistidos no MongoDB, coleção `decks`
- Relação treinador → Pokémon: `GET /api/decks/{id}/cards`. Excluir uma carta a retira dos decks

## Conceitos usados

**React**: componentes funcionais, props, `useState`, `useEffect`, `useMemo`, `useCallback`, `useRef`, hooks próprios (`useLocalStorage`, `useGrimorio`), `fetch` com `async/await`, formulário controlado, `map()` com `key`, eventos, renderização condicional.

**Spring Boot**: camadas Controller → Service → Repository → Model, Spring Data MongoDB (`MongoRepository`, `@Query` e consulta dinâmica com `MongoTemplate`), Bean Validation (`@Valid`, `@NotBlank`, `@Pattern`), tratamento de erros com `@RestControllerAdvice` e `ProblemDetail`, CORS, `CommandLineRunner` para popular o banco, configuração por variáveis de ambiente.

## Organização

```text
grimorio-react/
├── frontend/                 React + Vite
│   ├── src/
│   │   ├── components/       CardItem, CardList, CardDetails, CardForm, DeleteButton, Pokedex, DeckList, Booster…
│   │   ├── css/              App.css, Pokedex.css, Booster.css
│   │   ├── hooks/            useGrimorio.js (dados da API), useLocalStorage.js
│   │   ├── services/         api.js (chamadas REST)
│   │   ├── utils/            colors.js, format.js, booster.js, images.js
│   │   ├── App.jsx
│   │   └── main.jsx
│   ├── vite.config.js        proxy /api → localhost:8080
│   └── package.json
├── backend/                  Spring Boot + MongoDB
│   ├── src/main/java/br/puc/grimorio/
│   │   ├── controller/       CardController, DeckController
│   │   ├── service/          CardService, DeckService
│   │   ├── repository/       CardRepository (+ busca com filtros), DeckRepository
│   │   ├── model/            Card, Deck
│   │   ├── config/           DataSeeder (popula o banco), CorsConfig
│   │   └── exception/        NotFoundException, ApiExceptionHandler
│   ├── src/main/resources/
│   │   ├── application.yml
│   │   └── data/cards-data.json
│   ├── .env.example
│   └── pom.xml
├── scripts/fetch-data.mjs    gera cards-data.json a partir do Scryfall
├── Script_Pokedex.sql        script do professor (modelo relacional de referência)
└── README.md
```

## Dados e imagens

As cartas e os decks iniciais estão em `backend/src/main/resources/data/cards-data.json`, gerado uma vez com `node scripts/fetch-data.mjs` (na raiz) a partir da API pública do [Scryfall](https://scryfall.com/docs/api). O backend usa esse arquivo só para popular o MongoDB; o frontend lê tudo pela API. As imagens são carregadas por URL do CDN do Scryfall (exigem internet).

Magic: The Gathering e as imagens das cartas pertencem à Wizards of the Coast. Projeto acadêmico sem fins lucrativos.
