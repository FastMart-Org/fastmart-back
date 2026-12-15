# FastMart — Catálogo de rotas do backend

Inventário das rotas declaradas pelos controllers do backend. Prefixo da API: `/api/v1`. As rotas abaixo foram compiladas a partir do código em `FastSmart/src/main/java`; confirmar os schemas de request/response no OpenAPI (`/v3/api-docs`) ou Swagger UI (`/swagger-ui.html`), pois este inventário resume a finalidade e não substitui os contratos completos.

## Autenticação e convenções

- **Pública**: não exige access token, conforme as regras actuais de Spring Security.
- **Autenticada**: exige JWT Bearer; operações que usam cookies também estão sujeitas à protecção CSRF.
- **ADMIN / MODERATOR**: além do JWT, exige o papel indicado. A atribuição desses papéis é administrativa, não existe endpoint público para isso.
- Os endpoints mutáveis protegidos por CSRF devem obter o token em `GET /api/v1/auth/csrf` e enviar o cookie `XSRF-TOKEN` no header `X-XSRF-TOKEN`. Webhooks de pagamento estão excluídos de CSRF e validam a assinatura própria.
- `{id}`, `{storeId}`, `{itemId}`, `{mediaId}`, `{jobId}` representam identificadores UUID, salvo `{slug}`, `{orderNumber}`, `{provider}` e `{resourceType}` que são strings.
- `Authorization: Bearer <access-token>` é usado nas rotas autenticadas. Login/registo/refresh devolvem access token e definem cookie HttpOnly `fastmart_refresh`.

## Fundação, autenticação e perfil

| Método | Rota | Acesso | Finalidade / parâmetros principais |
|---|---|---|---|
| GET | `/api/v1/health` | Pública | Health da API (`status: UP`). |
| GET | `/actuator/health` | Pública | Health do Spring Actuator. |
| GET | `/v3/api-docs` | Pública | Especificação OpenAPI JSON. |
| GET | `/swagger-ui.html` | Pública | Entrada da interface Swagger UI. |
| GET | `/swagger-ui/**` | Pública | Recursos da Swagger UI. |
| GET | `/api/v1/auth/csrf` | Pública | Obtém token CSRF. |
| POST | `/api/v1/auth/register` | Pública | Cria conta de cliente; body `RegisterRequest`; resposta 201 e cookie refresh. |
| POST | `/api/v1/auth/login` | Pública | Autentica; body `LoginRequest`; devolve access token e cookie refresh. |
| POST | `/api/v1/auth/refresh` | Pública + cookie | Roda refresh token HttpOnly e emite novo access/refresh token. |
| POST | `/api/v1/auth/logout` | Pública + cookie | Revoga refresh token e limpa cookie; resposta sem conteúdo. |
| GET | `/api/v1/users/me` | Autenticada | Consulta perfil do utilizador actual. |
| PATCH | `/api/v1/users/me` | Autenticada | Actualiza perfil; body `ProfilePatchRequest`. |
| GET | `/api/v1/users/me/notifications` | Autenticada | Lista notificações do utilizador actual. |
| PATCH | `/api/v1/users/me/notifications/{id}/read` | Autenticada | Marca notificação como lida. |

## Lojas, categorias e catálogo físico

| Método | Rota | Acesso | Finalidade / parâmetros principais |
|---|---|---|---|
| POST | `/api/v1/stores` | Autenticada | Cria loja; body `StoreApi.Create`. |
| GET | `/api/v1/users/me/stores` | Autenticada | Lista lojas do utilizador. |
| GET | `/api/v1/stores/{id}` | Pública | Consulta loja. |
| PATCH | `/api/v1/stores/{id}` | Autenticada | Actualiza loja; requer associação autorizada. |
| PATCH | `/api/v1/stores/{id}/fulfillment-options` | Autenticada | Configura entrega/levantamento e taxa fixa; body `StoreApi.FulfillmentUpdate`. |
| GET | `/api/v1/stores/{id}/members` | Autenticada | Lista membros da loja. |
| POST | `/api/v1/stores/{id}/members` | Autenticada | Adiciona membro; body `StoreApi.AddMember`. |
| GET | `/api/v1/categories` | Pública | Lista categorias físicas activas. |
| GET | `/api/v1/products` | Pública | Pesquisa com `q`, `categoryId`, `minPrice`, `maxPrice`, `inStock`, `page` (0), `size` (20, máximo 100). |
| GET | `/api/v1/products/{slug}` | Pública | Consulta produto público por slug. |
| GET | `/api/v1/products/{productId}/media` | Pública | Lista media do produto. |
| POST | `/api/v1/stores/{storeId}/products` | Autenticada | Cria produto; body `CatalogApi.ProductCreate`. |
| PATCH | `/api/v1/stores/{storeId}/products/{id}` | Autenticada | Actualiza produto; body `CatalogApi.ProductUpdate`. |
| DELETE | `/api/v1/stores/{storeId}/products/{id}` | Autenticada | Remove produto da loja. |
| POST | `/api/v1/stores/{storeId}/products/{id}/media` | Autenticada | Adiciona referência de media; body `CatalogApi.MediaCreate`. |
| DELETE | `/api/v1/stores/{storeId}/products/{id}/media/{mediaId}` | Autenticada | Remove media do produto. |
| GET | `/api/v1/seller/products` | Autenticada | Lista produtos do vendedor; query obrigatório `storeId`. |

## Carrinho, checkout, encomendas e logística

| Método | Rota | Acesso | Finalidade / parâmetros principais |
|---|---|---|---|
| GET | `/api/v1/cart` | Autenticada | Consulta carrinho do utilizador. |
| POST | `/api/v1/cart/items` | Autenticada | Adiciona artigo físico; body `CommerceApi.AddItem`. |
| POST | `/api/v1/cart/digital-items` | Autenticada | Adiciona artigo digital; body `CommerceApi.AddItem`. |
| PATCH | `/api/v1/cart/items/{itemId}` | Autenticada | Actualiza quantidade; body contém `quantity`. |
| DELETE | `/api/v1/cart/items/{itemId}` | Autenticada | Remove artigo do carrinho. |
| POST | `/api/v1/checkout/preview` | Autenticada | Valida disponibilidade e calcula preview; body `FulfillmentApi.CheckoutRequest`. |
| POST | `/api/v1/orders` | Autenticada | Cria encomenda; body `FulfillmentApi.CheckoutRequest`. |
| GET | `/api/v1/orders` | Autenticada | Lista encomendas do comprador. |
| GET | `/api/v1/orders/{id}` | Autenticada | Consulta encomenda do comprador. `{id}` é UUID. |
| GET | `/api/v1/seller/orders` | Autenticada | Lista encomendas destinadas às lojas do vendedor. |
| POST | `/api/v1/seller/orders/{id}/accept` | Autenticada | Aceita encomenda. |
| POST | `/api/v1/seller/orders/{id}/prepare` | Autenticada | Marca encomenda em preparação. |
| POST | `/api/v1/seller/orders/{id}/ready-for-pickup` | Autenticada | Marca encomenda pronta para levantamento. |
| POST | `/api/v1/seller/orders/{id}/pickup-ready` | Autenticada | Alias de `ready-for-pickup`. |
| POST | `/api/v1/seller/orders/{id}/dispatch` | Autenticada | Regista expedição; body contém `trackingCode`. |
| POST | `/api/v1/seller/orders/{id}/delivered` | Autenticada | Regista entrega pelo vendedor. |
| GET | `/api/v1/orders/{orderNumber}/deliveries` | Autenticada | Lista entregas da encomenda do comprador. |
| GET | `/api/v1/deliveries/{id}/tracking` | Autenticada | Consulta estado/tracking da entrega. |
| POST | `/api/v1/deliveries/{id}/confirm-pickup` | Autenticada | Confirma levantamento pelo comprador. |

## Pagamentos e comissões

| Método | Rota | Acesso | Finalidade / parâmetros principais |
|---|---|---|---|
| POST | `/api/v1/payments` | Autenticada | Inicia pagamento; header obrigatório `Idempotency-Key`, body contém `orderNumber`. |
| GET | `/api/v1/payments/{id}` | Autenticada | Consulta pagamento do comprador. |
| POST | `/api/v1/payments/webhooks/{provider}` | Pública + assinatura | Recebe callback; valida `X-FastMart-Signature` sobre o corpo exacto. |
| GET | `/api/v1/seller/transactions` | Autenticada | Lista transacções das lojas do vendedor. |
| GET | `/api/v1/admin/commission-rules` | ADMIN | Lista regras de comissão. |
| POST | `/api/v1/admin/commission-rules` | ADMIN | Cria regra; body `PaymentApi.CommissionRuleCreate`. |
| DELETE | `/api/v1/admin/commission-rules/{id}` | ADMIN | Desactiva regra de comissão. |

## Produtos digitais

| Método | Rota | Acesso | Finalidade / parâmetros principais |
|---|---|---|---|
| GET | `/api/v1/digital-products` | Pública | Lista produtos digitais activos; `page` (0), `size` (20). |
| GET | `/api/v1/digital-products/{slug}` | Pública | Consulta produto digital por slug. |
| POST | `/api/v1/digital-products` | Autenticada | Cria produto; body `DigitalApi.CreateProduct`. |
| PATCH | `/api/v1/digital-products/{id}` | Autenticada | Actualiza produto; body `DigitalApi.UpdateProduct`. |
| POST | `/api/v1/digital-products/{id}/publish` | Autenticada | Submete/publica produto digital conforme estado de moderação. |
| POST | `/api/v1/digital-products/{id}/assets` | Autenticada | Upload multipart com campo `file`. |
| GET | `/api/v1/seller/digital-products` | Autenticada | Lista produtos digitais do vendedor. |
| GET | `/api/v1/users/me/digital-library` | Autenticada | Lista direitos de acesso do utilizador. |
| POST | `/api/v1/digital-assets/{id}/access` | Autenticada | Solicita acesso temporário ao asset, sujeito a entitlement. |
| GET | `/api/v1/digital-assets/{id}/download` | Autenticada + assinatura | Download com query `expires` e `signature`; entitlement é verificado. |

## Serviços e alugueres

| Método | Rota | Acesso | Finalidade / parâmetros principais |
|---|---|---|---|
| GET | `/api/v1/services` | Pública | Lista serviços activos. |
| GET | `/api/v1/services/{id}` | Pública | Consulta serviço activo. |
| POST | `/api/v1/provider/profile` | Autenticada | Cria perfil de prestador; body `ServiceApi.ProfileCreate`. |
| POST | `/api/v1/provider/services` | Autenticada | Cria oferta; body `ServiceApi.OfferingCreate`. |
| PATCH | `/api/v1/provider/services/{id}` | Autenticada | Actualiza oferta; body `ServiceApi.OfferingCreate`. |
| POST | `/api/v1/provider/services/{id}/publish` | Autenticada | Submete oferta para publicação/moderação. |
| POST | `/api/v1/services/{id}/requests` | Autenticada | Cria pedido de serviço; body `ServiceApi.RequestCreate`. |
| GET | `/api/v1/users/me/service-requests` | Autenticada | Lista pedidos do cliente. |
| GET | `/api/v1/provider/service-requests` | Autenticada | Lista pedidos recebidos pelo prestador. |
| POST | `/api/v1/provider/service-requests/{id}/accept` | Autenticada | Aceita pedido. |
| POST | `/api/v1/provider/service-requests/{id}/reject` | Autenticada | Rejeita pedido. |
| POST | `/api/v1/provider/service-requests/{id}/start` | Autenticada | Inicia serviço. |
| POST | `/api/v1/provider/service-requests/{id}/complete` | Autenticada | Marca serviço concluído. |
| POST | `/api/v1/users/me/service-requests/{id}/cancel` | Autenticada | Cancela pedido do cliente, sujeito ao estado actual. |
| GET | `/api/v1/rental-listings` | Pública | Lista anúncios de aluguer públicos. |
| GET | `/api/v1/rental-listings/{id}` | Pública | Consulta anúncio. |
| POST | `/api/v1/rental-listings` | Autenticada | Cria anúncio; body `RentalApi.ListingCreate`. |
| PATCH | `/api/v1/rental-listings/{id}` | Autenticada | Actualiza anúncio; body `RentalApi.ListingCreate`. |
| POST | `/api/v1/rental-listings/{id}/publish` | Autenticada | Submete anúncio para publicação/moderação. |
| POST | `/api/v1/rental-listings/{id}/pause` | Autenticada | Pausa anúncio. |
| GET | `/api/v1/users/me/rental-listings` | Autenticada | Lista anúncios do utilizador. |
| POST | `/api/v1/rental-listings/{id}/inquiries` | Autenticada | Envia pedido de contacto; body `RentalApi.InquiryCreate`. |
| GET | `/api/v1/users/me/rental-inquiries` | Autenticada | Lista contactos enviados. |
| GET | `/api/v1/owner/rental-inquiries` | Autenticada | Lista contactos recebidos pelo proprietário. |

## SaaS e integrações com lojas externas

| Método | Rota | Acesso | Finalidade / parâmetros principais |
|---|---|---|---|
| GET | `/api/v1/saas-solutions` | Pública | Lista soluções activas. |
| GET | `/api/v1/saas-solutions/{slug}` | Pública | Consulta solução por slug. |
| POST | `/api/v1/saas-solutions` | Autenticada | Cria solução; body `SaasApi.SolutionCreate`. |
| PATCH | `/api/v1/saas-solutions/{id}` | Autenticada | Actualiza solução; body `SaasApi.SolutionCreate`. |
| POST | `/api/v1/saas-solutions/{id}/submit` | Autenticada | Submete solução para revisão. |
| GET | `/api/v1/saas-solutions/{id}/plans` | Pública | Lista planos públicos da solução. `{id}` é UUID. |
| POST | `/api/v1/provider/saas-solutions/{id}/plans` | Autenticada | Cria plano; body `SaasApi.PlanCreate`. |
| POST | `/api/v1/saas-subscriptions` | Autenticada | Cria pedido de subscrição; body `SaasApi.SubscriptionCreate`. |
| GET | `/api/v1/users/me/saas-subscriptions` | Autenticada | Lista subscrições do utilizador. |
| POST | `/api/v1/saas-subscriptions/{id}/cancel` | Autenticada | Cancela subscrição conforme o estado. |
| POST | `/api/v1/integrations/stores/connections` | Autenticada | Regista ligação externa; body `IntegrationApi.ConnectionCreate`. |
| GET | `/api/v1/integrations/stores/connections` | Autenticada | Lista ligações do utilizador. |
| POST | `/api/v1/integrations/stores/connections/{id}/sync` | Autenticada | Inicia job de sincronização. |
| GET | `/api/v1/integrations/stores/sync-jobs/{jobId}` | Autenticada | Consulta estado do job. |

## Administração, moderação e denúncias

| Método | Rota | Acesso | Finalidade / parâmetros principais |
|---|---|---|---|
| POST | `/api/v1/reports` | Autenticada | Denuncia conteúdo; body `AdminApi.ReportCreate`. |
| GET | `/api/v1/admin/users` | ADMIN | Lista utilizadores; `page` (0), `size` (50). |
| PATCH | `/api/v1/admin/users/{id}/status` | ADMIN | Altera estado de utilizador; body `AdminApi.StatusUpdate`. |
| GET | `/api/v1/admin/moderation/queue` | ADMIN, MODERATOR | Lista fila de moderação. |
| POST | `/api/v1/admin/moderation/{resourceType}/{id}/approve` | ADMIN, MODERATOR | Aprova recurso suportado. |
| POST | `/api/v1/admin/moderation/{resourceType}/{id}/reject` | ADMIN, MODERATOR | Rejeita recurso suportado. |
| GET | `/api/v1/admin/reports` | ADMIN, MODERATOR | Lista denúncias; `page` (0), `size` (50). |
| POST | `/api/v1/admin/reports/{id}/resolve` | ADMIN, MODERATOR | Resolve denúncia; body `AdminApi.ReportResolution`. |
| GET | `/api/v1/admin/audit-logs` | ADMIN | Lista auditoria; `page` (0), `size` (50). |
| GET | `/api/v1/admin/dashboard` | ADMIN | Devolve contagens operacionais básicas. |

## Notas de segurança e contrato

- A classificação de acesso resume `SecurityConfig` e `@PreAuthorize` actuais. A autorização por proprietário/membro também é aplicada dentro dos serviços e não fica representada apenas pela coluna de acesso.
- `POST /api/v1/payments/webhooks/{provider}` é publicamente alcançável, mas não é aceite sem validação da assinatura e dos dados do evento.
- CSRF aplica-se a pedidos stateful por cookie; a API usa JWT stateless para autenticação. Consultar `SecurityConfig` antes de implementar clientes que persistam cookies.
- Erros usam o formato global da API. Validadores, enums, regras de transição e schemas completos estão descritos no OpenAPI e nos DTOs correspondentes.
- Este inventário foi produzido a partir dos controllers existentes e pode ficar desactualizado quando as rotas mudarem. Actualizar este documento e OpenAPI na mesma alteração de API.
