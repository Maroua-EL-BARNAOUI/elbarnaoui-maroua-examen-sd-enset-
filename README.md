# POC bancaire — Systèmes Distribués Agentiques

Projet réalisé à l’ENSET Mohammedia dans la filière SDIA. Cette application permettra aux clients d’une banque de gérer leurs bénéficiaires et leurs virements depuis une interface web adaptée au mobile. Un assistant conversationnel en français permettra de consulter ces données.

## Architecture prévue

Les services Java 21 utilisent Spring Boot et sont réunis dans un projet Maven multi-modules. Les services métier séparent les commandes et les lectures avec CQRS. Axon Server stocke les événements, et les projections de lecture utilisent H2 en développement et PostgreSQL dans Docker Compose.

| Composant | Responsabilité |
| --- | --- |
| `discovery-service` | Registre des services avec Eureka |
| `config-service` | Configuration Spring Cloud à partir de `config-repo/` |
| `beneficiary-service` | Gestion des bénéficiaires et consultation via MCP |
| `transfer-service` | Gestion des virements, transitions d’état et consultation via MCP |
| `gateway-service` | Passerelle réactive vers les API |
| `chat-bot-service` | Assistant Spring AI, avec des outils MCP de lecture |
| `frontend` | Interface React, TypeScript et Vite |

## Prérequis

- JDK 21 et Maven 3.9 ou supérieur pour les services Java.
- Node.js et npm pour le frontend.
- Docker avec Docker Compose pour démarrer l’environnement complet.

## Démarrage prévu

1. Démarrer Axon Server et les bases de données utilisées dans l’environnement choisi.
2. Démarrer Eureka et le serveur de configuration, puis les services métier et le chatbot.
3. Démarrer la passerelle et enfin le frontend, qui utilisera la passerelle pour ses appels API.

| Service | Port | URL locale prévue |
| --- | --- | --- |
| Passerelle | 8080 | `http://localhost:8080` |
| Eureka | 8761 | `http://localhost:8761` |
| Serveur de configuration | 8888 | `http://localhost:8888` |

## État du projet

Le dépôt contient le POM parent et le serveur Eureka. Pour compiler et vérifier les modules disponibles, exécuter `mvn clean verify` à la racine.

### Démarrer Eureka en local

```sh
mvn -pl discovery-service spring-boot:run
```

Le tableau de bord est accessible sur `http://localhost:8761`. Le fichier `discovery-service/discovery.http` permet de vérifier le tableau de bord, le registre et l’état de santé. Les clients apparaîtront dans le registre à mesure qu’ils seront démarrés. Eureka fonctionne en mode autonome et ne s’enregistre pas auprès de son propre registre.
