# PFE Mentor

Assistant documentaire pour accompagner les étudiants dans leurs projets de fin d'études. L'application utilise un pipeline RAG (Spring AI + Google Gemini en cloud gratuit + PostgreSQL/pgvector) et conserve les conversations et les documents.

## Stack cible

- Java 25, Spring Boot 4.2, Spring AI 2.1, Maven
- React 19, Vite 8, JavaScript
- PostgreSQL 17 + pgvector
- Modèles cloud gratuits Google Gemini via Google AI Studio (`gemini-embedding-001` pour les embeddings, `gemini-3.1-flash-lite` pour la génération par défaut)
- Docker Compose et nginx

## Fonctionnalités

- Authentification HTTP Basic stateless, rôles `ADMIN` et `USER`, mots de passe BCrypt.
- Ajout de PDF par l'administrateur, indexation en chunks et recherche sémantique.
- Archivage/restauration : seuls les documents `ACTIVE` sont recherchés par le RAG ; les archives restent téléchargeables.
- Conversations persistées par utilisateur : création, reprise, renommage et suppression.
- Réponses avec références au fichier et à la page des passages retrouvés.
- Gestion des comptes réservée à l'administrateur.

## Démarrage avec Docker

1. Installer Docker Desktop.
2. Créer une clé API gratuite sur <https://aistudio.google.com/apikey> (compte Google, sans carte bancaire).
3. Copier `.env.example` vers `.env`, puis renseigner `GEMINI_API_KEY` et définir des mots de passe personnels robustes (base, admin et étudiant). Ne jamais commiter `.env`.
4. Démarrer les conteneurs :

   ```bash
   docker compose up --build
   ```

5. Ouvrir `http://localhost:3000`.

Le backend appelle directement l'API Gemini depuis Internet : aucune installation locale de modèle n'est nécessaire. Si `GEMINI_API_KEY` est vide, `docker compose` s'arrête avec un message explicite.

## Comptes initiaux

Au premier démarrage uniquement, `UserSeeder` crée les comptes configurés par `ADMIN_USERNAME` / `ADMIN_PASSWORD` et `USER_USERNAME` / `USER_PASSWORD`. Les valeurs d'exemple sont volontairement des placeholders : configurez `.env` avant le lancement. Si la table `app_users` contient déjà un compte, le seeder ne recrée pas les comptes.

## API principale

| Méthode | Route | Usage |
|---|---|---|
| GET | `/api/auth/me` | Identité et rôle |
| GET/POST | `/api/conversations` | Lister / créer ses conversations |
| GET | `/api/conversations/{id}/messages` | Lire les messages d'une conversation |
| PATCH/DELETE | `/api/conversations/{id}` | Renommer / supprimer sa conversation |
| POST | `/api/chat` | Envoyer `{ "message": "...", "conversationId": "..." }` ; `conversationId` peut être omis pour créer une discussion |
| GET | `/api/reports?status=ACTIVE` | Rapports actifs |
| GET | `/api/reports?status=ARCHIVED` | Archives |
| GET | `/api/reports/{filename}/download` | Télécharger un PDF |
| POST | `/api/ingest` | Indexer des PDF (ADMIN, multipart `files`) |
| POST | `/api/reports/{filename}/archive` | Archiver (ADMIN) |
| POST | `/api/reports/{filename}/restore` | Restaurer et réindexer (ADMIN) |
| DELETE | `/api/reports/{filename}` | Supprimer définitivement (ADMIN) |
| GET/POST/DELETE | `/api/users` | Gestion des comptes (ADMIN) |

## Configuration RAG

- `EMBEDDING_MODEL=gemini-embedding-001` avec `EMBEDDING_DIMENSIONS=1024`. Ce modèle produit 3072 dimensions par défaut, ce qui dépasse la limite de 2000 de l'index HNSW de pgvector : on réduit donc à 1024.
- `CHAT_MODEL=gemini-3.1-flash-lite`. Alternatives gratuites : `gemini-3.5-flash-lite`, `gemini-3.8-flash` (plus puissant, quotas gratuits souvent plus serrés).
- `RETRIEVAL_TOP_K=5`, `RETRIEVAL_MIN_SCORE=0.5`. Le seuil de similarité dépend du modèle d'embeddings : le seuil 0.5 avait été choisi pour `bge-m3`. Après la migration, tester quelques questions dont la réponse est dans les rapports et quelques questions hors sujet, puis ajuster (trop haut : « je n'ai pas trouvé » trop souvent ; trop bas : passages hors sujet).
- `INDEXING_EMBED_BATCH_SIZE=10` et `INDEXING_EMBED_MAX_RETRIES=6` (facultatifs) : taille des lots de vectorisation et nombre de nouveaux essais quand l'API répond « quota dépassé ».
- La table vectorielle doit avoir la même dimension que le modèle d'embeddings. Après un changement de modèle/dimension, supprimer/recréer le vector store et réindexer tous les documents actifs.

## Migration depuis Ollama (bge-m3 / mistral)

Les vecteurs créés par `bge-m3` et ceux de `gemini-embedding-001` ne sont pas comparables : il faut vider la table vectorielle puis réindexer.

1. Arrêter les conteneurs, mettre à jour le code, renseigner `GEMINI_API_KEY` dans `.env`.
2. Démarrer : `docker compose up --build -d`.
3. Vider les anciens vecteurs (la table garde son schéma `vector(1024)`) :

   ```bash
   docker compose exec db sh -c 'psql -U "$POSTGRES_USER" -d "$POSTGRES_DB" -c "TRUNCATE TABLE vector_store;"'
   ```

4. Réindexer chaque rapport actif depuis l'écran des rapports : **Archiver** puis **Restaurer** (la restauration relit le PDF conservé et le réindexe). Les rapports déjà archivés n'ont pas besoin d'être touchés.

## Limites du tier gratuit

- Les quotas (requêtes par minute / par jour, jetons par minute) sont fixés par Google, varient selon le modèle et changent régulièrement : les valeurs actuelles de votre projet sont visibles sur <https://aistudio.google.com/rate-limit>. Les quotas d'embeddings sont les plus serrés ; l'indexation d'un gros PDF peut donc durer plusieurs minutes (attentes automatiques entre les lots).
- En cas de quota dépassé pendant une conversation, l'utilisateur voit un message invitant à réessayer dans une minute.
- **Confidentialité :** sur le tier gratuit, Google indique que les contenus envoyés (extraits des rapports, questions des étudiants) peuvent être utilisés pour améliorer ses produits. Ne pas indexer de documents confidentiels (rapports d'entreprise sous NDA, données personnelles). Le tier payant désactive cette utilisation.

## Développement local

Backend : `cd pfe-mentor && ./mvnw spring-boot:run` (Java 25 requis).

Frontend : `cd pfe-mentor-ui && npm install && npm run dev`.

En développement local, définir `GEMINI_API_KEY` (obligatoire) ainsi que les variables de connexion PostgreSQL ; le proxy Vite transmet `/api` vers le backend.
