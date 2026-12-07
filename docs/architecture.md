# Architecture technique

La passerelle WebFlux est le point d’entrée de l’interface React. Eureka fournit les instances des services et le serveur Config partage leurs propriétés. Les services métier possèdent chacun leur projection JPA. Axon Server achemine les messages et conserve les événements.

```mermaid
flowchart LR
  UI[Interface React] -->|HTTPS et JWT| GW[Gateway WebFlux]
  UI -->|OIDC avec PKCE| KC[Keycloak]
  GW -->|REST| B[Service bénéficiaires]
  GW -->|REST| T[Service virements]
  GW -->|REST| C[Chatbot]
  GW -->|Instances| D[Eureka]
  B --> A[Axon Server]
  T --> A
  B --> PB[(Projection bénéficiaires)]
  T --> PT[(Projection virements)]
  C -->|MCP lecture seule| B
  C -->|MCP lecture seule| T
  C --> L[Ollama ou OpenAI]
  CFG[Config Server] --> FILE[config-repo]
  B -.-> CFG
  T -.-> CFG
  GW -.-> CFG
  C -.-> CFG
```

En développement, les projections utilisent H2 en mémoire. Dans Compose, PostgreSQL héberge les bases `beneficiaries` et `transfers`. Les événements demeurent dans Axon Server après une suppression côté lecture. La réponse d’une commande confirme le traitement par l’agrégat. L’interface attend ensuite la visibilité de la projection.

## Diagramme de classes

```mermaid
classDiagram
  class BeneficiaryAggregate {
    -UUID id
    +create(command)
    +handle(UpdateBeneficiaryCommand)
    +handle(DeleteBeneficiaryCommand)
  }
  class BeneficiaryProjection {
    +UUID id
    +String nom
    +String prenom
    +String rib
    +PersonType typePersonne
  }
  class PersonType {
    <<enumeration>>
    PHYSIQUE
    MORALE
  }
  class TransferAggregate {
    -UUID id
    -TransferStatus status
    +handle(ExecuteTransferCommand)
    +handle(RejectTransferCommand)
    +handle(CancelTransferCommand)
  }
  class TransferProjection {
    +UUID id
    +UUID beneficiaryId
    +String ribSource
    +BigDecimal montant
    +String description
    +Instant date
    +TransferType type
    +TransferStatus etat
  }
  class TransferType {
    <<enumeration>>
    NORMAL
    INSTANTANE
  }
  class TransferStatus {
    <<enumeration>>
    PENDING
    EXECUTED
    REJECTED
    CANCELED
  }
  class InstantTransferExecutor {
    +on(TransferCreatedEvent)
  }
  BeneficiaryAggregate ..> BeneficiaryProjection : événements et projecteur
  TransferAggregate ..> TransferProjection : événements et projecteur
  BeneficiaryProjection "*" --> "1" PersonType
  TransferProjection "*" --> "1" BeneficiaryProjection : beneficiaryId
  TransferProjection "*" --> "1" TransferType
  TransferProjection "*" --> "1" TransferStatus
  InstantTransferExecutor ..> TransferAggregate : ExecuteTransferCommand
```

## Création d’un virement

```mermaid
sequenceDiagram
  actor Client
  participant React
  participant Gateway
  participant Commandes as API commandes
  participant Bus as CommandGateway
  participant Etat as Agrégat virement
  participant Axon as Axon Server
  participant Projection as Projecteur JPA
  participant Instant as Processeur instantané
  Client->>React: Valider le formulaire
  React->>Gateway: POST /api/transfers/commands/create
  Gateway->>Commandes: Transmettre requête et JWT
  Commandes->>Bus: CreateTransferCommand
  Bus->>Etat: Vérifier montant et solde
  alt Virement valide
    Etat->>Axon: TransferCreatedEvent(PENDING)
    Commandes-->>React: HTTP 201 et UUID
    par Projection
      Axon-->>Projection: Enregistrer la vue PENDING
    and Exécution automatique si instantané
      Axon-->>Instant: TransferCreatedEvent
      Instant->>Bus: ExecuteTransferCommand
      Bus->>Etat: Contrôler PENDING vers EXECUTED
      Etat->>Axon: TransferExecutedEvent
      Axon-->>Projection: Mettre la vue à EXECUTED
    end
  else Montant ou solde invalide
    Commandes-->>React: HTTP 400 et détail métier
  end
```

L’agrégat applique la même table de transitions aux commandes manuelles et automatiques. Le processeur instantané ignore uniquement un refus lié à un état déjà terminal. Les autres erreurs remontent au processeur Axon pour être rejouées. Les lectures portent sur les projections JPA. L’historique lit le flux d’événements de l’agrégat.
