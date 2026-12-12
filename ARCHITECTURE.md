# Architecture PFE Mentor

## Vue d'ensemble

```text
Navigateur React
  ├── Assistant + historique des conversations
  ├── Archives documentaires
  └── Administration (PDF / utilisateurs)
          │ HTTP Basic sur /api
          ▼
Nginx (frontend :3000, proxy /api)
          │
          ▼
Spring Boot (backend :8080)
  ├── SecurityConfig : ADMIN / USER
  ├── Controllers : Auth, Chat, Conversation, Ingestion, Report, User
  ├── Services : RAG, ingestion, stockage, conversations
  ├── Spring AI : retrieval → augmentation → génération
  └── JPA repositories
       │                    │
       ▼                    ▼
PostgreSQL + pgvector     Volume /data/rapports
  ├── app_users           └── PDF originaux actifs/archivés
  ├── documents
  ├── conversations
  ├── chat_messages
  └── vector_store
          │
          ▼
API Google Gemini (cloud, tier gratuit)
  ├── gemini-embedding-001 : embeddings (1024 dimensions)
  └── gemini-3.1-flash-lite : génération
```

## Pipeline d'ingestion

1. L'admin transmet un ou plusieurs PDF à `POST /api/ingest`.
2. Le backend valide l'extension, génère un nom de stockage sûr et conserve le PDF dans le volume.
3. `PdfDocumentLoader` lit le PDF page par page.
4. `TokenTextSplitter` découpe le texte en chunks ; les enrichisseurs ajoutent `source`, `status=ACTIVE`, la date d'ingestion et un identifiant stable.
5. Spring AI calcule les embeddings via l'API Gemini, par petits lots avec nouvel essai si le quota gratuit est dépassé, et enregistre les vecteurs dans pgvector.
6. `DocumentMetadata` conserve les informations de gestion du fichier.

## Pipeline RAG

1. L'étudiant envoie une question avec un `conversationId` (facultatif à la première question).
2. Le backend vérifie que la conversation appartient à l'utilisateur connecté et sauvegarde le message utilisateur.
3. La question est vectorisée et la recherche pgvector retourne au maximum `RETRIEVAL_TOP_K` chunks avec similarité minimale `RETRIEVAL_MIN_SCORE`, filtrés par `status=ACTIVE`.
4. L'historique récent est ajouté comme contexte conversationnel ; les passages retrouvés sont injectés par `ContextualQueryAugmenter`.
5. Gemini génère la réponse ; le backend sauvegarde le message assistant et les références fichier/page.

## Cycle de vie documentaire

- `ACTIVE` : PDF téléchargeable et chunks accessibles au RAG.
- `ARCHIVED` : PDF conservé et téléchargeable ; chunks supprimés de pgvector et exclus de la recherche.
- Restauration : réindexation du PDF, puis retour au statut `ACTIVE`.
- Suppression définitive : retrait des vecteurs, du PDF et des métadonnées.

## Isolation et sécurité

- Chaque requête API est authentifiée en HTTP Basic stateless.
- Seul ADMIN peut gérer les utilisateurs et modifier le corpus.
- Les conversations sont chargées par couple `(id, username)` ; un utilisateur ne peut pas accéder à la conversation d'un autre.
- Les mots de passe sont encodés BCrypt.
- Les noms de fichiers sont nettoyés et résolus à l'intérieur du volume documentaire.

## Déploiement

Docker Compose orchestre `db`, `backend` et `frontend`. Le backend joint l'API Gemini directement sur Internet avec `GEMINI_API_KEY` ; aucun modèle n'est installé localement.
