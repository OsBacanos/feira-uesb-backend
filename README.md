# Feira UESB

## Documentação da API — Gestão de Feira

API RESTful para gerenciamento de edições de feira, feirantes, barracas, produtos, reservas e auditoria.

**URL Base:** `/api/v1`

### Execução local com PostgreSQL

Na raiz deste repositório, execute `docker compose up -d --build`. O Compose
inicia o PostgreSQL e liga a API ao serviço `db` pela variável `DB_URL`.
Na primeira inicialização do volume, são executados os scripts SQL do projeto.
Para ligar o frontend local à API, defina `FEIRA_API_URL=http://127.0.0.1:7070`
no `.env.local` do frontend.

### Pix de teste com Stripe Checkout

Use um ambiente de testes da Stripe com Pix habilitado. No arquivo de ambiente local do backend,
configure `STRIPE_TEST_SECRET_KEY` com a chave restrita `rk_test_...` com permissão
**Checkout Sessions → Gravação (Write)**, ou com a chave secreta de teste `sk_test_...`.
Configure também
`FEIRA_FRONTEND_URL` com a URL do frontend local.
Em outro terminal, encaminhe os eventos com a Stripe CLI:

```sh
stripe listen --events checkout.session.completed,checkout.session.async_payment_succeeded --forward-to http://127.0.0.1:7070/api/v1/stripe/webhook-teste
```

Configure `STRIPE_WEBHOOK_SECRET` no ambiente local com o segredo `whsec_...` exibido e
recrie o contêiner da API. Depois de reservar um produto de pelo menos R$ 0,50,
use **Abrir Pix de teste** no comprovante e conclua a simulação da Stripe.
Consulte a reserva para conferir o status `PAGA`. Mantenha as chaves e o segredo fora do Git.

---

### Autenticação

| Método | Rota          | Descrição                                                       | Acesso  |
| :----- | :------------ | :-------------------------------------------------------------- | :------ |
| `POST` | `/auth/login` | Autentica um `Feirante` ou `Organizador` e retorna o token JWT. | Público |

---

### Feirantes (`/feirantes`)

| Método | Rota                       | Descrição                                         | Acesso             |
| :----- | :------------------------- | :------------------------------------------------ | :----------------- |
| `GET`  | `/feirantes`               | Lista todos os feirantes cadastrados.             | Organizador        |
| `POST` | `/feirantes`               | Cadastra um novo feirante.                        | Público            |
| `GET`  | `/feirantes/{id}`          | Retorna os detalhes de um feirante específico.    | Autenticado        |
| `GET`  | `/feirantes/{id}/barracas` | Lista todas as barracas vinculadas a um feirante. | Autenticado        |
| `PUT`  | `/feirantes/{id}`          | Atualiza os dados cadastrais de um feirante.      | Feirante (próprio) |

---

### Organizadores (`/organizadores`)

| Método | Rota                  | Descrição                                         | Acesso                |
| :----- | :-------------------- | :------------------------------------------------ | :-------------------- |
| `GET`  | `/organizadores`      | Lista todos os organizadores.                     | Organizador           |
| `POST` | `/organizadores`      | Cadastra um novo organizador.                     | Organizador           |
| `GET`  | `/organizadores/{id}` | Retorna os detalhes de um organizador específico. | Organizador           |
| `PUT`  | `/organizadores/{id}` | Atualiza os dados de um organizador.              | Organizador (próprio) |

---

### Edições da Feira (`/edicoes-feira`)

| Método | Rota                           | Descrição                                            | Acesso      |
| :----- | :----------------------------- | :--------------------------------------------------- | :---------- |
| `GET`  | `/edicoes-feira`               | Lista todas as edições da feira.                     | Público     |
| `POST` | `/edicoes-feira`               | Cria uma nova edição da feira.                       | Organizador |
| `GET`  | `/edicoes-feira/{id}`          | Retorna os detalhes de uma edição específica.        | Público     |
| `GET`  | `/edicoes-feira/{id}/barracas` | Lista todas as barracas participantes de uma edição. | Público     |
| `PUT`  | `/edicoes-feira/{id}`          | Atualiza a data ou dados de uma edição.              | Organizador |

---

### Categorias (`/categorias`)

Categorias compartilhadas entre barracas e produtos.

| Método  | Rota               | Descrição                                  | Acesso      |
| :------ | :----------------- | :----------------------------------------- | :---------- |
| `GET`   | `/categorias`      | Lista as categorias cadastradas.           | Público     |
| `POST`  | `/categorias`      | Cria uma nova categoria.                   | Organizador |
| `PATCH` | `/categorias/{id}` | Ativa ou desativa uma categoria (`ativa`). | Organizador |

---

### Barracas (`/barracas`)

| Método  | Rota                      | Descrição                                                                        | Acesso          |
| :------ | :------------------------ | :------------------------------------------------------------------------------- | :-------------- |
| `GET`   | `/barracas`               | Lista barracas (suporta filtros como `?status=`, `?edicaoId=`, `?categoriaId=`). | Público         |
| `POST`  | `/barracas`               | Solicita/cadastra uma nova barraca em uma edição.                                | Feirante        |
| `GET`   | `/barracas/{id}`          | Retorna os detalhes de uma barraca específica.                                   | Público         |
| `GET`   | `/barracas/{id}/produtos` | Lista os produtos vinculados a uma barraca.                                      | Público         |
| `POST`  | `/barracas/{id}/produtos` | Cadastra um novo produto vinculado à barraca especificada.                       | Feirante (dono) |
| `PUT`   | `/barracas/{id}`          | Atualiza nome, descrição ou foto da barraca.                                     | Feirante (dono) |
| `PATCH` | `/barracas/{id}/status`   | Aprova ou rejeita uma barraca (define `status` e `motivoRejeicao`).              | Organizador     |

---

### Produtos (`/produtos`)

| Método  | Rota                   | Descrição                                                                       | Acesso          |
| :------ | :--------------------- | :------------------------------------------------------------------------------ | :-------------- |
| `GET`   | `/produtos`            | Lista o catálogo de produtos (suporta filtros como `?categoriaId=`, `?ativo=`). | Público         |
| `GET`   | `/produtos/{id}`       | Retorna os detalhes de um produto específico.                                   | Público         |
| `PUT`   | `/produtos/{id}`       | Atualiza nome, descrição, preço, foto ou estoque do produto.                    | Feirante (dono) |
| `PATCH` | `/produtos/{id}/ativo` | Ativa ou desativa a exibição do produto (`ativo`).                              | Feirante (dono) |

---

### Reservas (`/reservas`)

| Método  | Rota                                 | Descrição                                                                    | Acesso                |
| :------ | :----------------------------------- | :--------------------------------------------------------------------------- | :-------------------- |
| `GET`   | `/reservas`                          | Lista reservas (suporta filtros por status ou produto).                      | Autenticado           |
| `POST`  | `/reservas`                          | Cria uma reserva, decrementa o estoque e gera `codigoRetirada` e `expiraEm`. | Público               |
| `GET`   | `/reservas/{id}`                     | Retorna os detalhes, status e código de retirada de uma reserva.             | Público / Autenticado |
| `PATCH` | `/reservas/{id}/pagamento-presencial` | Registra o recebimento do pagamento na barraca. | Feirante responsável pela barraca |
| `PATCH` | `/reservas/{id}/retirar`             | Valida o `codigoRetirada` e registra a data/hora em `retiradoEm`.            | Feirante              |
| `PATCH` | `/reservas/{id}/cancelar`            | Cancela a reserva e devolve a quantidade reservada ao estoque do produto.    | Autenticado / Sistema |

---

### Auditoria (`/logs-auditoria`)

| Método | Rota              | Descrição                                                              | Acesso      |
| :----- | :---------------- | :--------------------------------------------------------------------- | :---------- |
| `GET`  | `/logs-auditoria` | Consulta o histórico de alterações (`dadosAnteriores` e `dadosNovos`). | Organizador |
