# FastMart — Especificação Técnica do Backend

## 1. Objectivo

Construir a API central do FastMart, uma plataforma de intermediação de comércio digital que reúne produtos físicos, produtos digitais, soluções SaaS, serviços, anúncios de aluguer e integrações com lojas externas.

O backend é a fonte de verdade para autenticação, autorização, regras comerciais, preços, encomendas, pagamentos, comissões, estados, moderação e persistência. O frontend comunica com ele através de REST/JSON.

## 2. Stack e princípios

- Java (usar uma versão LTS compatível com a versão estável de Spring Boot escolhida no início do projecto).
- Spring Boot.
- Spring Web para REST.
- Spring Security para autenticação e autorização.
- Spring Data JPA/Hibernate para persistência.
- PostgreSQL.
- Bean Validation para validação de entrada.
- Flyway ou Liquibase para migrações versionadas; escolher uma ferramenta e usá-la consistentemente.
- Maven como ferramenta de build, salvo se o repositório já adoptar Gradle.
- Testes com JUnit 5 e Spring Boot Test; Mockito quando necessário.
- OpenAPI/Swagger para documentar os endpoints.

Princípios obrigatórios:

1. Arquitectura modular por domínio/funcionalidade, sem criar um monólito de classes genéricas.
2. Separar Controller, Service, Repository, DTO e Entity.
3. Controllers não contêm regras de negócio nem acedem directamente aos repositories.
4. Nunca expor entidades JPA directamente na API.
5. Validar dados na fronteira da API e também aplicar invariantes no domínio.
6. Usar transacções nos casos de uso que alteram vários registos relacionados.
7. Não guardar palavras-passe em texto simples; usar hash forte através do Spring Security PasswordEncoder.
8. Não confiar em valores enviados pelo cliente para preço, comissão, total, papel ou estado de pagamento.
9. Usar BigDecimal para valores monetários; nunca float/double.
10. Guardar datas/hora em UTC e expor ISO-8601; apresentar no fuso local no frontend.
11. Não integrar prestadores externos directamente nos serviços de domínio: usar interfaces/adapters.
12. Não implementar microserviços nesta fase. Começar com um monólito modular bem delimitado.

## 3. Arquitectura lógica

Estrutura conceptual:

- API/Presentation: controllers REST, DTOs, validação, tratamento de erros.
- Application: casos de uso e orquestração dos fluxos.
- Domain: entidades, enums, regras e interfaces de domínio.
- Infrastructure: JPA, PostgreSQL, serviços externos, e-mail, armazenamento e adaptadores.

Fluxo normal: HTTP Request → Controller → Application Service → Domain/Repository → PostgreSQL → DTO de resposta.

Módulos internos propostos:

- identity: contas, autenticação, perfis e permissões.
- seller: vendedores, lojas/bancas e membros da loja.
- catalog: categorias, produtos físicos e respectivos atributos.
- cart: carrinho e itens.
- order: encomendas e linhas de encomenda.
- payment: tentativas, confirmações, reembolsos e integração de pagamentos.
- commission: regras e registos de comissão.
- fulfillment: entrega, levantamento e rastreio.
- digital: produtos digitais, ficheiros e direitos de acesso.
- saas: fornecedores, soluções, planos e subscrições.
- services: prestadores, serviços e solicitações/contratações.
- rentals: anúncios de aluguer, planos de publicação e contactos.
- integrations: lojas externas, conectores, sincronização e webhooks.
- search: pesquisa e filtros.
- notification: notificações e preferências.
- moderation: denúncias, revisão e decisões administrativas.
- admin: operações administrativas e auditoria.

Não é necessário implementar todos os módulos no primeiro incremento. A estrutura deve permitir activá-los gradualmente.

## 4. Organização de pacotes

Estrutura indicativa (ajustar ao repositório existente):

```text
src/main/java/<package-base>/
  FastMartApplication.java
  shared/
    config/ security/ exception/ validation/ api/ audit/
  identity/
    controller/ dto/ entity/ repository/ service/ mapper/
  seller/
  catalog/
  cart/
  order/
  payment/
  commission/
  fulfillment/
  digital/
  saas/
  services/
  rentals/
  integrations/
  search/
  notification/
  moderation/
  admin/

src/main/resources/
  application.yml
  application-dev.yml
  db/migration/

src/test/java/<package-base>/
```

Cada módulo deve ter apenas as camadas de que realmente necessita. Evitar criar ficheiros vazios para todos os módulos sem funcionalidade.

## 5. Modelo de utilizadores e permissões

### 5.1 Tipos de utilizador

O sistema deve suportar contas que actuam em diferentes contextos. Não assumir que uma pessoa só pode ser compradora ou vendedora. Uma conta pode comprar e, adicionalmente, possuir uma loja ou prestar serviços.

Papéis globais iniciais:

- `CUSTOMER`: utilizador comprador/consumidor.
- `SELLER`: utilizador autorizado a gerir uma loja/venda.
- `SERVICE_PROVIDER`: prestador de serviços.
- `ADVERTISER`: anunciante de bens para aluguer.
- `SAAS_PROVIDER`: fornecedor de soluções SaaS.
- `ADMIN`: administrador da plataforma.
- `MODERATOR`: moderador com permissões limitadas.

A autorização deve combinar papel global com propriedade/associação ao recurso. Exemplo: um vendedor só pode gerir produtos pertencentes à sua loja. Não usar apenas o papel global para permitir acesso a todos os recursos.

### 5.2 Funcionalidades de identidade

- Registo com nome, e-mail e/ou telefone, palavra-passe e aceitação dos termos.
- Verificação de contacto por mecanismo configurável; não bloquear o desenvolvimento local por falta de fornecedor externo.
- Login e logout/invalidação de sessão ou refresh token.
- Recuperação e alteração de palavra-passe.
- Consulta e actualização do perfil.
- Gestão de papéis e permissões.
- Activação, suspensão e bloqueio de conta.
- Registo de data de criação e actualização.

A estratégia de autenticação (JWT access/refresh ou sessão segura) deve ser escolhida e documentada antes de codificar. Para uma API consumida por Next.js, JWT com access token curto e refresh token protegido é uma opção adequada, mas a implementação deve considerar armazenamento seguro, rotação, revogação e CSRF conforme o mecanismo adoptado. Nunca guardar tokens sensíveis em localStorage sem avaliação de risco.

## 6. Modelo de domínio e dados

O modelo abaixo é uma base inicial. O Codex deve validar relações, cardinalidades, índices e constraints antes de criar migrações. Não criar uma única tabela genérica para todos os tipos de oferta se isso eliminar regras específicas.

### 6.1 Entidades transversais

**User**
- id (UUID)
- fullName
- email (único quando informado)
- phone (único quando informado)
- passwordHash
- status: `PENDING_VERIFICATION`, `ACTIVE`, `SUSPENDED`, `BLOCKED`
- createdAt, updatedAt

**Role** e **UserRole**
- catálogo de papéis e associação N:N entre utilizadores e papéis.

**Address**
- id, userId, label, recipientName, phone, province, district, locality, street, reference, isDefault.
- Evitar exigir endereço para utilizadores que só compram produtos digitais ou usam o directório.

**Notification**
- id, userId, type, title, message, readAt, createdAt, metadata JSONB opcional.

**AuditLog**
- id, actorUserId, action, resourceType, resourceId, timestamp, ipAddress quando permitido, details JSONB.
- Não registar palavras-passe, tokens ou dados de pagamento sensíveis.

### 6.2 Vendedores e lojas

**Store**
- id, ownerUserId, name, slug único, description, logoUrl, status (`DRAFT`, `PENDING_REVIEW`, `ACTIVE`, `SUSPENDED`, `REJECTED`), contactEmail, contactPhone, createdAt, updatedAt.

**StoreMember**
- id, storeId, userId, storeRole, status.
- Permite futuramente que o proprietário delegue gestão sem partilhar credenciais.

### 6.3 Produtos físicos

**Category**
- id, name, slug, description, parentId opcional, type/category scope, active.

**PhysicalProduct**
- id, storeId, categoryId, name, slug, description, sku, price, currency, stockQuantity, status (`DRAFT`, `PENDING_REVIEW`, `ACTIVE`, `INACTIVE`, `OUT_OF_STOCK`, `REJECTED`), weight/dimensions opcionais, createdAt, updatedAt.

**ProductMedia**
- id, productId, fileUrl, mediaType, sortOrder, altText.

O stock não deve ser decrementado apenas porque o utilizador adicionou o produto ao carrinho. Definir reserva/baixa de stock no fluxo de checkout e pagamento, com expiração da reserva se aplicável.

### 6.4 Carrinho e encomendas

**Cart**
- id, userId, status, createdAt, updatedAt.

**CartItem**
- id, cartId, productId, quantity, addedAt.
- O preço final deve ser revalidado no checkout; não confiar num preço guardado pelo browser.

**Order**
- id, orderNumber único, buyerId, status, subtotal, deliveryFee, discountTotal, commissionTotal quando aplicável, grandTotal, currency, shippingAddressSnapshot, createdAt, updatedAt.

**OrderItem**
- id, orderId, sellerStoreId, productType, productId/referência, productNameSnapshot, unitPrice, quantity, lineTotal.
- Guardar snapshots para preservar o histórico mesmo que o vendedor altere ou remova o produto.

Uma encomenda com produtos de várias lojas deve permitir separar a execução por vendedor. Recomenda-se introduzir `SellerOrder`/`FulfillmentOrder` para gerir preparação e entrega por loja, sem perder a encomenda global do comprador.

Estados iniciais propostos para encomenda: `PENDING_PAYMENT`, `PAID`, `PROCESSING`, `PARTIALLY_FULFILLED`, `SHIPPED`, `READY_FOR_PICKUP`, `DELIVERED`, `COMPLETED`, `CANCELLED`, `PAYMENT_FAILED`, `REFUND_PENDING`, `REFUNDED`.

As transições devem ser controladas pelo backend, não por actualizações livres de estado.

### 6.5 Pagamentos e comissões

**Payment**
- id, orderId, provider, providerReference, amount, currency, status (`INITIATED`, `PENDING`, `CONFIRMED`, `FAILED`, `CANCELLED`, `EXPIRED`, `REFUNDED`), initiatedAt, confirmedAt.

**PaymentEvent**
- id, paymentId, eventType, providerEventId único quando fornecido, payload sanitizado, receivedAt, processedAt.
- Webhooks devem ser autenticados, idempotentes e registados para auditoria.

**CommissionRule**
- id, scope/category ou tipo de oferta, rate/flatAmount, effectiveFrom, effectiveTo, active.

**CommissionRecord**
- id, orderItemId ou transaction reference, sellerId, grossAmount, commissionAmount, netAmount, status, createdAt.

Não assumir percentagens de comissão nem regras de liquidação. Devem ser configuráveis por administração e aprovadas pelo responsável do negócio.

**PaymentProvider**: interface de integração. Criar adapter sandbox/fake apenas para desenvolvimento e testes, claramente separado de qualquer integração real.

### 6.6 Entregas e levantamento

**Delivery**
- id, sellerOrderId, method (`DELIVERY`, `PICKUP`), provider, trackingCode, status, deliveryAddressSnapshot, estimatedAt, dispatchedAt, deliveredAt.

**DeliveryEvent**
- id, deliveryId, status, description, occurredAt, source.

O vendedor pode disponibilizar entrega, levantamento ou ambos. A disponibilidade deve ser validada antes do checkout. O custo de entrega deve ser calculado pelo backend, usando regra configurada ou cotação do prestador externo.

### 6.7 Produtos digitais

**DigitalProduct**
- id, providerUserId/storeId opcional, categoryId, name, description, price, currency, status, createdAt.

**DigitalAsset**
- id, digitalProductId, storageKey, fileName, mimeType, fileSize, visibility.

**DigitalEntitlement**
- id, buyerId, digitalProductId, orderItemId, grantedAt, revokedAt.

Não expor links públicos permanentes para ficheiros pagos. O acesso deve ser autorizado no backend e disponibilizado através de URL temporário ou endpoint protegido, conforme o armazenamento escolhido.

### 6.8 SaaS

**SaasSolution**
- id, providerUserId, name, slug, description, websiteUrl, categoryId, status.

**SaasPlan**
- id, solutionId, name, description, price, currency, billingInterval (`MONTHLY`, `YEARLY`, `ONE_TIME`), features, active.

**SaasSubscription**
- id, buyerId, planId, status (`PENDING`, `ACTIVE`, `PAST_DUE`, `CANCELLED`, `EXPIRED`), startAt, currentPeriodStart, currentPeriodEnd, externalSubscriptionRef opcional.

A FastMart facilita descoberta e aquisição. A disponibilização técnica do software permanece sob responsabilidade do fornecedor. A integração de activação/licença deve ser opcional e feita por adapter quando o fornecedor disponibilizar API.

### 6.9 Prestação de serviços

**ServiceProviderProfile**
- id, userId, businessName, biography, contactDetails, status.

**ServiceOffering**
- id, providerProfileId, categoryId, title, description, pricingModel (`FIXED`, `FROM_PRICE`, `QUOTE`), price opcional, currency, status.

**ServiceRequest**
- id, customerId, offeringId, description, proposedDate opcional, location opcional, status (`SUBMITTED`, `ACCEPTED`, `REJECTED`, `AWAITING_PAYMENT`, `PAID`, `IN_PROGRESS`, `COMPLETED`, `CANCELLED`).

**ServiceTransaction**
- id, serviceRequestId, paymentId, amount, commissionAmount, status.

A plataforma acompanha solicitação, pagamento e estado informado pelas partes. A execução do serviço é responsabilidade do prestador, conforme a proposta do projecto.

### 6.10 Aluguer de bens

**RentalListing**
- id, ownerUserId, categoryId, title, description, location, price, currency, pricingPeriod (`DAY`, `WEEK`, `MONTH`, `OTHER`), conditions, status (`DRAFT`, `PENDING_REVIEW`, `PUBLISHED`, `PAUSED`, `REJECTED`, `EXPIRED`, `REMOVED`), publishedAt, expiresAt.

**RentalMedia**
- id, listingId, fileUrl, sortOrder.

**RentalPlan** e **RentalPromotion**
- planos/taxas de publicação e registos de promoção. Valores e duração são configuráveis; não fixar preços no código.

**RentalInquiry**
- id, listingId, interestedUserId, message, createdAt, status.

Conforme o documento do projecto, nesta fase a FastMart apenas divulga e aproxima as partes. Negociação, reserva e pagamento do aluguer ocorrem fora da plataforma. Não implementar checkout de aluguer sem nova decisão de escopo.

### 6.11 Integrações com lojas externas

**ExternalStoreConnection**
- id, ownerUserId, platform, storeUrl, credentialReference/secret reference, status, connectedAt.

**ExternalProductMapping**
- id, connectionId, externalProductId, localProductId, lastSyncedAt, syncStatus.

**SyncJob**
- id, connectionId, type, status, startedAt, finishedAt, errorSummary.

Credenciais externas devem ser cifradas/guardadas num gestor de segredos; nunca devolvidas ao frontend nem registadas em logs. Sincronização deve respeitar rate limits, paginação, idempotência e capacidades da API externa.

## 7. Regras de negócio globais

- Um utilizador pode ter vários papéis e comprar mesmo sendo vendedor/prestador.
- Apenas utilizadores autenticados podem executar operações privadas.
- Apenas o proprietário ou membro autorizado pode gerir uma loja, produtos e encomendas dessa loja.
- A administração pode moderar ofertas e contas, com registo de auditoria.
- Conteúdos sujeitos a moderação não devem aparecer publicamente antes da aprovação, quando a política exigir revisão.
- Preço, disponibilidade, comissão, total e estado de pagamento são calculados/validados no servidor.
- Toda operação de pagamento deve ser idempotente.
- Não marcar uma encomenda como paga com base apenas num redirect do browser; confirmar por resposta autenticada do provedor/webhook ou reconciliação segura.
- Não permitir que um cliente altere directamente estados protegidos.
- Guardar histórico e snapshots das transacções.
- As moedas e regras fiscais devem ser configuráveis. O mercado inicial é Moçambique, mas não codificar pressupostos irreversíveis.

## 8. API REST

### 8.1 Convenções

- Prefixo: `/api/v1`.
- JSON em requests/responses.
- Recursos no plural e nomes consistentes.
- Paginação: `page`, `size`, `sort`.
- Filtros por query parameters.
- Datas ISO-8601.
- IDs UUID.
- Respostas de erro num formato uniforme, preferencialmente Problem Details (RFC 9457) com `type`, `title`, `status`, `detail`, `instance` e `errors` para validação.
- Nunca devolver stack traces, SQL, segredos ou detalhes internos.

### 8.2 Endpoints previstos por domínio

**Autenticação e conta**
- `POST /auth/register`
- `POST /auth/login`
- `POST /auth/refresh`
- `POST /auth/logout`
- `POST /auth/forgot-password`
- `POST /auth/reset-password`
- `GET /users/me`
- `PATCH /users/me`
- `GET /users/me/addresses`
- `POST /users/me/addresses`
- `PATCH /users/me/addresses/{id}`
- `DELETE /users/me/addresses/{id}`

**Lojas e vendedores**
- `POST /stores`
- `GET /stores/{slug}`
- `GET /users/me/stores`
- `PATCH /stores/{id}`
- `GET /stores/{id}/members`
- `POST /stores/{id}/members`

**Catálogo físico**
- `GET /categories`
- `GET /products`
- `GET /products/{slug}`
- `POST /stores/{storeId}/products`
- `PATCH /stores/{storeId}/products/{productId}`
- `DELETE /stores/{storeId}/products/{productId}`
- `GET /seller/products`

**Carrinho e encomendas**
- `GET /cart`
- `POST /cart/items`
- `PATCH /cart/items/{itemId}`
- `DELETE /cart/items/{itemId}`
- `POST /checkout/preview`
- `POST /orders`
- `GET /orders`
- `GET /orders/{orderNumber}`
- `GET /seller/orders`
- `POST /seller/orders/{id}/accept`
- `POST /seller/orders/{id}/prepare`
- `POST /seller/orders/{id}/ready-for-pickup`

**Pagamentos e comissões**
- `POST /payments`
- `GET /payments/{id}`
- `POST /payments/webhooks/{provider}`
- `GET /seller/transactions`
- `GET /admin/commission-rules`
- `POST /admin/commission-rules`

**Entregas**
- `GET /orders/{orderNumber}/deliveries`
- `GET /deliveries/{id}/tracking`
- `POST /seller/orders/{id}/dispatch`
- `POST /seller/orders/{id}/pickup-ready`

**Produtos digitais**
- `GET /digital-products`
- `GET /digital-products/{slug}`
- `POST /digital-products`
- `GET /users/me/digital-library`
- `POST /digital-assets/{id}/access`

**SaaS**
- `GET /saas-solutions`
- `GET /saas-solutions/{slug}`
- `POST /saas-solutions`
- `GET /saas-solutions/{id}/plans`
- `POST /saas-subscriptions`
- `GET /users/me/saas-subscriptions`
- `POST /saas-subscriptions/{id}/cancel`

**Serviços**
- `GET /services`
- `GET /services/{id}`
- `POST /provider/services`
- `PATCH /provider/services/{id}`
- `POST /services/{id}/requests`
- `GET /users/me/service-requests`
- `POST /provider/service-requests/{id}/accept`
- `POST /provider/service-requests/{id}/reject`
- `POST /provider/service-requests/{id}/complete`

**Aluguer**
- `GET /rental-listings`
- `GET /rental-listings/{id}`
- `POST /rental-listings`
- `PATCH /rental-listings/{id}`
- `POST /rental-listings/{id}/inquiries`
- `GET /users/me/rental-listings`
- `POST /rental-listings/{id}/pause`

**Integrações**
- `POST /integrations/stores/connections`
- `GET /integrations/stores/connections`
- `POST /integrations/stores/connections/{id}/sync`
- `GET /integrations/stores/sync-jobs/{jobId}`

**Notificações e administração**
- `GET /users/me/notifications`
- `PATCH /users/me/notifications/{id}/read`
- `GET /admin/users`
- `PATCH /admin/users/{id}/status`
- `GET /admin/moderation/queue`
- `POST /admin/moderation/{resourceType}/{id}/approve`
- `POST /admin/moderation/{resourceType}/{id}/reject`
- `GET /admin/audit-logs`

A lista é um contrato-alvo para evolução, não uma ordem para gerar todos os endpoints de uma só vez. Criar apenas endpoints dos módulos incluídos na fase em curso.

## 9. Segurança

- Spring Security com autorização por rota e por recurso.
- Hash de palavra-passe com BCrypt ou Argon2 através de PasswordEncoder.
- Access tokens de curta duração e refresh token rotativo/revogável, caso JWT seja adoptado.
- CORS restrito aos domínios configurados do frontend.
- HTTPS obrigatório em produção.
- Rate limiting para login, recuperação de palavra-passe, criação de conta e endpoints sensíveis.
- Validação de uploads: tamanho, extensão, MIME real, nome aleatório e armazenamento privado quando necessário.
- Protecção contra IDOR: verificar sempre a propriedade do recurso no serviço.
- Sanitização de conteúdo apresentado publicamente e prevenção de XSS.
- Protecção contra CSRF conforme o modo de autenticação e armazenamento de credenciais.
- Segredos apenas em variáveis de ambiente/secret manager.
- Não guardar dados completos de cartões nem credenciais de carteiras móveis.
- Registar auditoria para operações administrativas e financeiras.

## 10. Integrações externas

Definir interfaces como `PaymentGateway`, `DeliveryProvider`, `EmailSender`, `FileStorage` e `ExternalCommerceConnector`. Cada fornecedor terá adapter próprio.

Requisitos:
- timeouts e tratamento de falhas;
- retries limitados apenas para operações seguras;
- idempotency keys;
- verificação de assinatura/autenticidade de webhooks;
- logs sem dados sensíveis;
- sandbox/test mode;
- estado de integração visível para administração.

Não escolher nem declarar como integrada uma empresa específica sem decisão e credenciais do responsável.

## 11. Pesquisa, ficheiros e notificações

- Começar com pesquisa PostgreSQL e filtros indexados; avaliar motor dedicado apenas quando volume justificar.
- Imagens e ficheiros devem ficar em object storage ou serviço equivalente, não como blobs indiscriminados na base de dados.
- Usar URLs assinados/temporários para conteúdo privado.
- Notificações devem ser criadas por eventos de domínio e entregues por canais configuráveis (e-mail e, futuramente, SMS/push).
- Falha no envio de e-mail não deve desfazer uma encomenda já confirmada; usar fila/outbox quando necessário.

## 12. Testes obrigatórios

- Unitários para regras de domínio e serviços.
- Integração para repositories, migrations e endpoints.
- Testes de segurança para acesso permitido/negado por papel e propriedade.
- Testes de transição de estados de encomenda, pagamento, serviço e anúncio.
- Testes de idempotência de webhooks e confirmação de pagamento.
- Testes de cálculo de totais, stock e comissões.
- Testes de contrato da API.

## 13. Configuração e execução local

Fornecer `.env.example` ou documentação equivalente sem segredos reais. Configurações esperadas:

- `SPRING_DATASOURCE_URL`
- `SPRING_DATASOURCE_USERNAME`
- `SPRING_DATASOURCE_PASSWORD`
- `APP_JWT_SECRET` (se JWT for usado)
- `APP_FRONTEND_URL`
- configurações de e-mail, armazenamento e gateways externos quando seleccionados.

O projecto deve iniciar localmente com instruções claras, migrations automáticas em ambiente de desenvolvimento e dados de demonstração opcionais. Não executar migrations destrutivas automaticamente em produção.

## 14. Ordem de implementação do backend

### B1 — Fundação
- Criar projecto Spring Boot e configuração PostgreSQL.
- Configurar migrações, profiles, tratamento global de erros, validação e OpenAPI.
- Criar estrutura modular e testes básicos.
- Critério: aplicação inicia, liga à BD e expõe health check.

### B2 — Identidade e autorização
- Registo, login, refresh/logout, perfil, papéis e protecção de rotas.
- Critério: testes demonstram que utilizadores não acedem a recursos de terceiros.

### B3 — Lojas e catálogo físico
- Lojas, membros, categorias, produtos e media.
- Critério: vendedor gere apenas a sua loja; catálogo público permite pesquisa e filtros básicos.

### B4 — Carrinho, checkout e encomendas
- Carrinho, validação de preço/stock, checkout preview, encomenda e estados.
- Critério: totais calculados no servidor e encomendas persistidas com snapshots.

### B5 — Pagamentos e comissões
- Abstracção de gateway, modo sandbox, eventos/webhooks, idempotência e regras de comissão.
- Critério: encomenda só é marcada paga após confirmação válida.

### B6 — Logística
- Métodos de entrega/levantamento, estados, tracking e adapter de logística.
- Critério: vendedor actualiza expedição e comprador acompanha estado.

### B7 — Produtos digitais
- Catálogo, assets protegidos e direitos de acesso após pagamento confirmado.

### B8 — Serviços e aluguer
- Perfis, ofertas, solicitações e estados de contratação; anúncios de aluguer, planos e contactos externos.

### B9 — SaaS e lojas externas
- Soluções, planos, subscrições e conectores/sincronização de lojas.

### B10 — Administração e consolidação
- Moderação, denúncias, auditoria, relatórios, segurança, performance e observabilidade.

Cada fase deve ter migrations, testes, documentação OpenAPI e instruções actualizadas antes de avançar.
