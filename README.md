# Marketplace Full Stack

Marketplace didático com Java 21, Spring Boot, React, Tailwind CSS, PostgreSQL, Flyway e Docker.

## Estrutura

- `backend/`: API REST Spring Boot.
- `frontend/`: aplicação React com Vite.
- `docker-compose.yml`: PostgreSQL, backend e frontend.

## Pré-requisitos

- Docker Desktop com Docker Compose
- Git
- (Opcional para desenvolvimento fora do Docker) JDK 21, Maven e Node.js 22+

## Executar tudo

Na raiz do projeto:

```bash
docker compose up --build
```

- Frontend: http://localhost:5173
- Backend: http://localhost:8080
- Actuator health: http://localhost:8080/actuator/health
- PostgreSQL: localhost:5432

Para encerrar:

```bash
docker compose down
```

Para apagar também os dados locais do PostgreSQL:

```bash
docker compose down -v
```

## Banco de dados

O Flyway executa as migrations automaticamente quando o backend inicia.
Não use `spring.jpa.hibernate.ddl-auto=update` junto com migrations. O projeto usa `validate`:
o Hibernate valida o mapeamento, enquanto o Flyway controla a estrutura do banco.

## Configuração

As credenciais locais do Compose estão no `docker-compose.yml` para facilitar o primeiro
uso. Antes de publicar em um ambiente real, substitua-as por secrets/variáveis de ambiente
e nunca versione credenciais reais.

O Compose cria um administrador inicial caso ainda não exista um usuário com o e-mail
configurado. No primeiro acesso local, use `admin@marketplace.local` e
`ChangeThisAdminPassword123!`. Altere essas credenciais antes de usar em qualquer ambiente
compartilhado; também podem ser definidas em `.env` com `BOOTSTRAP_ADMIN_NAME`,
`BOOTSTRAP_ADMIN_EMAIL` e `BOOTSTRAP_ADMIN_PASSWORD`. A senha deve ter ao menos 12 caracteres.
Em produção, configure `JWT_SECRET` com uma chave aleatória de pelo menos 32 caracteres; o valor
padrão do Compose é apenas para desenvolvimento. Para executar o backend fora do Compose,
configure essas variáveis no ambiente.

## API REST

Os endpoints da aplicação usam o prefixo `/api`:

- `/api/users`: usuários (senha armazenada com hash).
- `/api/auth/login`, `/api/auth/me` e `/api/auth/logout`: autenticação stateless por JWT Bearer.
- `/api/categories`: categorias.
- `/api/external-products`: referências do catálogo externo.
- `/api/products`: produtos publicados pelos vendedores.
- `/api/orders`: pedidos, criação e transição de status.
- `/api/order-items`: consulta dos itens dos pedidos.
- `/api/catalog/products`: consulta ao catálogo público DummyJSON; aceita filtro `?category=...`.
- `/api/catalog/products/categories`: categorias do catálogo DummyJSON.
- `POST /api/catalog/products/{id}/publish`: importa um produto do catálogo e publica na loja.
- `/api/status`: status da API.

O login retorna um JWT com validade de uma hora; o frontend o envia como `Authorization: Bearer`
e o mantém no `localStorage`. O logout remove o token do navegador; tokens já emitidos continuam
válidos até expirarem. O backend não mantém sessões nem exige token CSRF para esses endpoints.
Somente administradores podem cadastrar e administrar usuários. Clientes consultam produtos e
seus pedidos; vendedores consultam o
catálogo público e o DummyJSON e administram apenas os produtos da própria loja; administradores
podem gerenciar usuários e consultar todas as áreas. Criar um pedido reserva o estoque;
cancelar um pedido pendente ou confirmado devolve as unidades ao estoque.
