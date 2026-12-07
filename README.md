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
- Node.js 22.12 ou supérieur et npm pour le frontend.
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
| Bénéficiaires | 8081 | `http://localhost:8081` |
| Virements | 8082 | `http://localhost:8082` |
| Chatbot | 8083 | `http://localhost:8083` |

## État du projet

Pour vérifier les six services et exécuter leurs tests, lancer `mvn clean verify` à la racine.

### Démarrer Eureka en local

```sh
mvn -pl discovery-service spring-boot:run
```

Le tableau de bord est accessible sur `http://localhost:8761`. Le fichier `discovery-service/discovery.http` permet de vérifier le tableau de bord, le registre et l’état de santé. Les clients apparaîtront dans le registre à mesure qu’ils seront démarrés. Eureka fonctionne en mode autonome et ne s’enregistre pas auprès de son propre registre.

### Démarrer le serveur de configuration

Après compilation, lancer la commande suivante depuis la racine, dans un second terminal.

```sh
java -jar config-service/target/config-service-0.0.1-SNAPSHOT.jar
```

Le profil `native` lit les fichiers du dossier `config-repo/`. La variable `CONFIG_REPO_LOCATION` permet de spécifier une autre URL de fichier. Le serveur expose les configurations par application et par profil, par exemple sur `http://localhost:8888/beneficiary-service/default`.

### Règles des virements

Le compte source dispose d’un solde simulé de 1 000 à 21 000 DH, déterminé par son RIB. Un virement commence en `PENDING` avec un montant strictement supérieur à 100 DH. Après enregistrement de l’événement de création, un processeur dédié envoie la commande d’exécution des virements `INSTANTANE`. Si une première transition a déjà rendu le virement terminal, le processeur peut reprendre sans réexécuter le virement.

### Assistant de consultation

Le chatbot se connecte aux deux services métier par MCP Streamable HTTP sur `/mcp`. Démarrer les services métier avant le chatbot, puis préparer le modèle Ollama avec `ollama pull qwen2.5:3b`. Le modèle se configure avec `OLLAMA_MODEL`, et l’API Ollama avec `OLLAMA_URL`.

Pour OpenAI, activer le profil Spring `openai` et renseigner les variables locales `OPENAI_API_KEY` et, si besoin, `OPENAI_MODEL`. Les scénarios de consultation, de mémoire et de refus d’écriture figurent dans `chat-bot-service/chat.http`.

### Démarrer l’interface

```sh
cd frontend
npm ci
npm run dev
```

Ouvrir `http://localhost:5173`. L’interface interroge la passerelle sur `http://localhost:8080` et permet de gérer les bénéficiaires, les virements et la conversation. La commande `npm run build` vérifie TypeScript et produit le site statique dans `dist/`.

### Lancer la pile Docker

Copier `.env.example` vers `.env` et choisir les deux mots de passe locaux. Depuis la racine, construire et démarrer la pile.

```sh
docker compose config --quiet
docker compose up -d --build
docker compose ps
```

Le profil sécurisé importe le realm Keycloak `banking`. Créer un utilisateur de test et attribuer le rôle `CLIENT` ou `ADMIN` avant la connexion au frontend. Pour le scénario complet, définir localement `BANKING_TOKEN` avec un jeton d’administrateur, puis lancer `bash scripts/smoke-test.sh`. [Configuration et vérifications de sécurité](docs/securite.md)

Le frontend Docker répond sur `http://localhost:3000`. Les interfaces Axon Server et Keycloak sont sur les ports 8024 et 8090. Les ports publiés sont limités à la boucle locale. Les données Axon et PostgreSQL sont conservées dans des volumes. Dans Compose, les scénarios HTTP métier passent par la passerelle sur le port 8080.

La construction Compose utilise un miroir public de Maven Central. `MAVEN_CENTRAL_URL` permet de sélectionner le dépôt adapté au réseau de la machine de construction.

Le chatbot Docker attend par défaut Ollama sur la machine hôte et utilise `llama3.2:3b`. Pour utiliser Ollama dans Docker, régler `OLLAMA_URL=http://ollama:11434` dans `.env`, puis démarrer avec `docker compose --profile ollama up -d` et exécuter `docker compose exec ollama ollama pull llama3.2:3b`.

### CI et déploiement

GitHub Actions exécute les tests Java et la compilation frontend, puis construit les sept images. Activer la variable de dépôt `PUBLISH_GHCR=true` pour publier les images de `main` avec le SHA du commit. Sur la machine de déploiement, après préparation des secrets et des paramètres réseau, lancer `docker compose up -d --build` ou remplacer les sections `build` par les références GHCR du même commit, puis exécuter le smoke test.

La vue d’ensemble des services, le diagramme de classes et la séquence d’un virement figurent dans la documentation technique. [Architecture](docs/architecture.md)
