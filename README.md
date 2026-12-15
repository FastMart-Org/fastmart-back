# FastMart Backend

Fundação da API FastMart em Java, Spring Boot e PostgreSQL.

## Requisitos

- Java 21 ou superior compatível com o Maven Wrapper.
- Acesso a uma base de dados PostgreSQL Neon.

## Configuração com Neon

1. No Neon, obtém os dados de conexão PostgreSQL do projecto e mantém o SSL activado.
2. Define `SPRING_DATASOURCE_URL`, `SPRING_DATASOURCE_USERNAME` e `SPRING_DATASOURCE_PASSWORD` no ambiente em que vais executar a aplicação. A URL JDBC deve conter `sslmode=require`.
3. Não comites credenciais nem coloques o ficheiro `.env` no repositório.

Exemplo de URL (substitui pelos dados da tua base Neon):

```text
jdbc:postgresql://<neon-host>/<database>?sslmode=require
```

O perfil `dev` é usado por omissão e carrega as variáveis de `FastSmart/.env`; o ficheiro está excluído do Git. Flyway executa as migrações versionadas no arranque e Hibernate está configurado com `ddl-auto=validate`.

## Identidade e autenticação (B2)

- Access token JWT assinado com HS256, válido por 15 minutos.
- Refresh token aleatório, rotativo, válido por 30 dias; a base de dados guarda apenas o hash SHA-256.
- O refresh token é enviado num cookie `HttpOnly`, `SameSite=Strict`, limitado a `/api/v1/auth`. Em produção, activa `app.cookie.secure=true`.
- Os pedidos que usam cookies continuam protegidos por CSRF. Obtém o token em `GET /api/v1/auth/csrf` e envia o valor do cookie `XSRF-TOKEN` no header `X-XSRF-TOKEN` em pedidos POST/PATCH.
- A inscrição exige aceitação dos termos e cria apenas o papel `CUSTOMER`; papéis privilegiados nunca são aceites do cliente.
- As contas ficam activas no registo. Verificação de contacto e recuperação de palavra-passe aguardam a escolha de um fornecedor/fluxo.

Endpoints B2:

- `GET /api/v1/auth/csrf`
- `POST /api/v1/auth/register`
- `POST /api/v1/auth/login`
- `POST /api/v1/auth/refresh`
- `POST /api/v1/auth/logout`
- `GET /api/v1/users/me`
- `PATCH /api/v1/users/me`

O frontend deve enviar o access token em `Authorization: Bearer <token>` e as credenciais de cookie nos pedidos de refresh/logout. Define `APP_FRONTEND_URL` para a origem exacta do frontend.

## Executar

Na pasta `FastSmart`, com as variáveis Neon definidas:

```powershell
.\mvnw.cmd spring-boot:run
```

Endpoints da fundação:

- Health da API: `http://localhost:8080/api/v1/health`
- Health do Actuator: `http://localhost:8080/actuator/health`
- OpenAPI JSON: `http://localhost:8080/v3/api-docs`
- Swagger UI: `http://localhost:8080/swagger-ui.html`

## Lojas e catálogo (B3)

- `POST /api/v1/stores`, `GET /api/v1/users/me/stores`, `GET/PATCH /api/v1/stores/{id}`
- `GET/POST /api/v1/stores/{id}/members`
- `GET /api/v1/categories` (categorias físicas activas)
- `GET /api/v1/products` com `q`, `categoryId`, `minPrice`, `maxPrice`, `inStock`, `page` e `size`
- `GET /api/v1/products/{slug}` e `GET /api/v1/products/{productId}/media`
- `POST /api/v1/stores/{storeId}/products`, `PATCH /api/v1/stores/{storeId}/products/{id}`
- `POST/DELETE /api/v1/stores/{storeId}/products/{id}/media[/{mediaId}]`
- `GET /api/v1/seller/products?storeId={id}`

As operações de gestão verificam a associação do utilizador à loja. Lojas são activadas ao criar; produtos começam em `DRAFT` e o vendedor pode mudar o estado para `ACTIVE` ou `INACTIVE`. Categorias físicas precisam de dados operacionais inseridos por migração/administração futura.

## Carrinho e encomendas (B4)

- `GET /api/v1/cart`, `POST /api/v1/cart/items`, `PATCH/DELETE /api/v1/cart/items/{itemId}`
- `POST /api/v1/checkout/preview` recalcula valores e valida disponibilidade/stock actuais.
- `POST /api/v1/orders` cria encomenda `PENDING_PAYMENT`; `GET /api/v1/orders` e `GET /api/v1/orders/{id}` mostram apenas encomendas do comprador autenticado.

O servidor determina preços, moeda, subtotais e snapshots. Por decisão de âmbito de B4, o checkout não inclui entrega nem endereço; entrega será acrescentada em B6. Este fluxo não reserva nem baixa stock. Pagamento e transições posteriores de estado ficam para B5 e fases seguintes.

## Pagamentos e comissões (B5)

- `POST /api/v1/payments` com `Idempotency-Key` e `{ "orderNumber": "..." }` inicia um pagamento pelo adapter `SANDBOX`.
- `GET /api/v1/payments/{id}` devolve apenas pagamentos do comprador autenticado.
- `POST /api/v1/payments/webhooks/{provider}` valida `X-FastMart-Signature: sha256=<hex>` como HMAC-SHA256 do corpo exacto. A encomenda só passa a paga com evento assinado, referência, valor e moeda correspondentes.
- Eventos repetidos são idempotentes. Confirmação grava eventos sanitizados e registos de comissão.
- `GET/POST /api/v1/admin/commission-rules` requer `ADMIN`. As regras aceitam `rate` ou `flatAmount`; sem regra aplicável a comissão é zero. Taxas fixas são por unidade e limitadas ao valor bruto da linha.
- `GET /api/v1/seller/transactions` mostra transacções das lojas às quais o utilizador pertence.

Define `PAYMENT_WEBHOOK_SECRET` no `.env` para validar callbacks sandbox. Não foi escolhido gateway comercial; o adapter actual só cria referências sandbox e a confirmação requer callback assinado. Um evento de reembolso sandbox só é aceite antes de o vendedor iniciar a preparação.

## Logística (B6)

- `PATCH /api/v1/stores/{id}/fulfillment-options` permite ao proprietário activar entrega/levantamento e configurar taxa fixa de entrega e endereço de levantamento.
- `POST /api/v1/checkout/preview` e `POST /api/v1/orders` recebem `fulfillments`, uma escolha por loja. Exemplo: `{ "fulfillments": [{ "storeId": "UUID", "method": "DELIVERY", "address": { "recipientName": "Nome", "phone": "+258...", "province": "Maputo", "district": "KaMpfumu", "locality": "Central", "street": "Rua", "reference": "Perto do mercado" } }] }`. Para `PICKUP`, não enviar `address`.
- O servidor valida as opções de cada loja, calcula a taxa fixa e cria uma execução por vendedor. A taxa de levantamento é zero.
- `GET /api/v1/seller/orders`; `POST /api/v1/seller/orders/{id}/accept`, `/prepare`, `/ready-for-pickup` ou `/dispatch`; `POST /api/v1/seller/orders/{id}/delivered` regista a execução do vendedor.
- Comprador: `GET /api/v1/orders/{orderNumber}/deliveries`, `GET /api/v1/deliveries/{id}/tracking`, `POST /api/v1/deliveries/{id}/confirm-pickup`.

O adapter logístico actual é `SELLER` (expedição gerida pelo vendedor); não existe integração externa seleccionada.

## Produtos digitais (B7)

- `GET /api/v1/digital-products` e `GET /api/v1/digital-products/{slug}` listam apenas produtos activos.
- `POST /api/v1/digital-products`, `PATCH /api/v1/digital-products/{id}`, `POST /api/v1/digital-products/{id}/assets` (multipart `file`) e `POST /api/v1/digital-products/{id}/publish` são operações do prestador proprietário. É necessário carregar pelo menos um ficheiro para publicar.
- `POST /api/v1/cart/digital-items` adiciona um produto ao carrinho comum. Checkout valida moeda, combina produtos físicos e digitais e só exige opções de entrega para lojas com artigos físicos.
- Um callback de pagamento confirmado cria o entitlement. `GET /api/v1/users/me/digital-library` lista a biblioteca. `POST /api/v1/digital-assets/{id}/access` gera uma ligação assinada de cinco minutos; o download autenticado verifica assinatura e entitlement em cada acesso. Um reembolso revoga o entitlement.

O perfil `dev` guarda os ficheiros localmente em `DIGITAL_ASSET_DIRECTORY` e usa `DIGITAL_ASSET_SIGNING_SECRET` (mínimo 32 bytes; por omissão usa `APP_JWT_SECRET`). O armazenamento local é apenas um adapter de desenvolvimento; antes de produção é necessário configurar um adapter de armazenamento privado compatível.

## Serviços e alugueres (B8)

- `POST /api/v1/provider/profile` cria o perfil do prestador. `POST /api/v1/provider/services`, `PATCH /api/v1/provider/services/{id}` e `POST /api/v1/provider/services/{id}/publish` gerem ofertas; `GET /api/v1/services` e `GET /api/v1/services/{id}` expõem apenas ofertas activas.
- `POST /api/v1/services/{id}/requests` cria um pedido. O cliente consulta `GET /api/v1/users/me/service-requests`; o prestador consulta `GET /api/v1/provider/service-requests` e pode aceitar, rejeitar, iniciar ou concluir. O cliente pode cancelar enquanto o pedido ainda não começou.
- `GET/POST /api/v1/rental-listings`, `GET/PATCH /api/v1/rental-listings/{id}`, `POST .../{id}/publish` e `POST .../{id}/pause` gerem anúncios. Os anúncios aceitam URLs de media fornecidos pela aplicação cliente.
- `POST /api/v1/rental-listings/{id}/inquiries` envia contacto; `GET /api/v1/owner/rental-inquiries` lista contactos recebidos.

Alugueres são anúncios para contacto e negociação; não há reserva nem checkout. Pedidos de serviço também não iniciam cobrança: a integração de transacções e pagamento fica dependente de uma regra de preço/orçamento e do fluxo de pagamentos de fase posterior. As categorias digitais, de serviços e de aluguer precisam de dados operacionais inseridos por administração futura.

## SaaS e lojas externas (B9)

- `GET /api/v1/saas-solutions` e `GET /api/v1/saas-solutions/{slug}` listam soluções activas. Fornecedores usam `POST /api/v1/saas-solutions`, `PATCH /api/v1/saas-solutions/{id}` e `POST /api/v1/saas-solutions/{id}/submit`; a submissão aguarda revisão administrativa.
- `GET /api/v1/saas-solutions/{id}/plans`, `POST /api/v1/provider/saas-solutions/{id}/plans`, `POST /api/v1/saas-subscriptions`, `GET /api/v1/users/me/saas-subscriptions` e `POST /api/v1/saas-subscriptions/{id}/cancel` gerem planos e pedidos de subscrição.
- Uma subscrição criada fica `PENDING`. Não há cobrança recorrente nem activação de licença até se escolher um gateway e um adapter de provisionamento.
- `POST/GET /api/v1/integrations/stores/connections`, `POST /api/v1/integrations/stores/connections/{id}/sync` e `GET /api/v1/integrations/stores/sync-jobs/{jobId}` fornecem o contrato provider-neutral. A ligação recebe apenas uma referência `secret://` ou `vault://`, nunca credenciais. Sem adapter para a plataforma, a tarefa fica `FAILED` e a ligação continua `PENDING_CONFIGURATION`.

## Administração e moderação (B10)

- `GET /api/v1/admin/users`, `PATCH /api/v1/admin/users/{id}/status`, `GET /api/v1/admin/moderation/queue` e os endpoints `/approve` e `/reject` exigem `ADMIN` ou, na fila de moderação, `ADMIN`/`MODERATOR`.
- Conteúdo digital, SaaS, serviços e alugueres só fica público após aprovação. A fila também aceita lojas e produtos físicos marcados `PENDING_REVIEW`.
- Utilizadores autenticados podem denunciar conteúdo com `POST /api/v1/reports`. Moderadores consultam e resolvem denúncias em `/api/v1/admin/reports`.
- `GET /api/v1/admin/audit-logs` e `GET /api/v1/admin/dashboard` são exclusivos de `ADMIN`. Alterações de estado administrativo, decisões de moderação e decisões de denúncia geram auditoria. Suspender/bloquear uma conta revoga os refresh tokens activos.
- `GET /api/v1/users/me/notifications` e `PATCH /api/v1/users/me/notifications/{id}/read` expõem notificações privadas; decisões de moderação notificam o proprietário.

Os papéis administrativos não são atribuídos por endpoints públicos; a atribuição inicial de `ADMIN`/`MODERATOR` é uma operação de administração da base de dados. O dashboard actual apresenta contagens operacionais básicas, sem relatórios financeiros ou exportação.

## Testes

```powershell
.\mvnw.cmd test
```

Os testes usam H2 em memória e executam as migrações nesse banco de teste. A ligação ao Neon pode ser verificada ao iniciar a aplicação com as variáveis da tua base de dados.
