# Sécurité de la POC

## Identité et autorisations

Docker Compose active le profil `secure`. Le realm `banking` importe le client public `banking-web`, le flux Authorization Code avec PKCE S256 et l’audience `banking-api`. Les redirections autorisées correspondent à `http://localhost:3000/` et `http://localhost:5173/`. Modifier ces valeurs en même temps que l’adresse du frontend lors d’un déploiement.

La passerelle WebFlux et les services bénéficiaires, virements et chatbot valident les JWT. Ils vérifient la signature, l’émetteur, les dates et l’audience. La passerelle transmet l’en-tête Authorization aux services métier. La signature est vérifiée à nouveau en aval avec les clés publiques Keycloak. Les contrôleurs appliquent `@PreAuthorize` sur les rôles de realm `CLIENT` et `ADMIN`.

| Opération | CLIENT | ADMIN |
| --- | --- | --- |
| Consulter les vues, les historiques et le chatbot | Oui | Oui |
| Gérer les bénéficiaires, créer et annuler un virement en attente | Oui | Oui |
| Exécuter ou rejeter manuellement un virement en attente | Réservé à ADMIN | Oui |

La POC utilise des données fictives partagées. Une application bancaire réelle doit ajouter un propriétaire au modèle et filtrer chaque lecture, événement et commande par client ou mandat. Les boutons du frontend suivent les rôles et l’état. La décision finale est prise par les services.

## Vérification locale

1. Ouvrir Keycloak sur `http://localhost:8090`, puis entrer les identifiants administrateur définis dans `.env`.
2. Dans le realm `banking`, créer un utilisateur de test, définir un mot de passe dans Credentials et attribuer le rôle `CLIENT` ou `ADMIN` dans Role mapping.
3. Ouvrir le frontend sur `http://localhost:3000`, cliquer sur Se connecter et utiliser cet utilisateur.
4. Vérifier qu’un accès anonyme aux API renvoie HTTP 401. Avec un compte CLIENT, l’exécution ou le rejet manuel doit renvoyer HTTP 403 si la requête est envoyée directement à l’API.
5. Pour le smoke test complet, utiliser un jeton d’un compte ADMIN dans la variable locale `BANKING_TOKEN`, puis lancer `bash scripts/smoke-test.sh`. Le jeton peut être récupéré depuis l’en-tête Authorization d’une requête du frontend dans l’onglet Réseau du navigateur.

## Réseau, secrets et Axon Server

- Publier les services d’infrastructure sur un réseau d’administration. Dans la POC, les ports hôte sont liés à la boucle locale. Restreindre Config et Eureka par segmentation réseau, authentification de service et accès d’administration.
- Terminer TLS au frontal et utiliser TLS avec des certificats de service, idéalement mTLS, entre la passerelle, les services, PostgreSQL et Axon Server. Configurer les URI d’émetteur et de clés publiques avec les adresses TLS réelles.
- Fournir les mots de passe, jetons et clés LLM par variables d’environnement ou Vault. Appliquer des droits séparés par base, une rotation des secrets et des permissions minimales sur les volumes. Les journaux et exports doivent éviter identifiants bancaires et jetons.
- Activer le contrôle d’accès Axon Server avec des jetons d’application limités aux contextes nécessaires. Injecter le jeton côté framework avec une variable d’environnement et mettre le port de gestion derrière un accès administrateur.
- Appliquer une limitation de débit dans la passerelle selon le sujet JWT et la route, avec un plafond plus strict pour le chatbot. Une configuration partagée dans Redis est adaptée à une passerelle répliquée. Ajouter des délais maximum aux appels externes et surveiller les réponses 429.

## MCP et injection de prompt

Les routes MCP ne sont accessibles ni via la passerelle ni via les ports hôte de Compose. Le chatbot utilise les six outils de consultation et n’a aucun outil de commande. Le texte du système lui demande de traiter les entrées et résultats comme des données et d’ignorer leurs instructions. La mémoire est indexée par sujet JWT et identifiant de conversation.

En production, authentifier les appels MCP avec un client de service dédié et limiter son accès aux outils de lecture. Traiter les sorties du modèle comme du texte et tester les contenus trompeurs dans les descriptions, par exemple une demande d’exécution dissimulée dans un résultat. Limiter et masquer les données transmises au LLM, particulièrement avec un fournisseur externe.
