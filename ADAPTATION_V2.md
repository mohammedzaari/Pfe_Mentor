# Adaptation du projet à la fiche PFE Mentor v2.0

## Modifications intégrées

- Ajout des entités JPA `DocumentMetadata`, `Conversation`, `ChatMessage` et des repositories associés.
- Ajout des routes de gestion des conversations et de sauvegarde des échanges par propriétaire.
- Passage du chat à `{message, conversationId}` et injection des 12 derniers messages (6 échanges au maximum) dans le contexte de requête.
- Ajout du cycle de vie des rapports `ACTIVE` / `ARCHIVED` : archivage retire les vecteurs, restauration réindexe le PDF, suppression retire fichier, métadonnées et vecteurs.
- Recherche vectorielle filtrée sur `status=ACTIVE`.
- Contrôle ADMIN pour ingestion, archivage, restauration, suppression et gestion des comptes.
- Ajout de l'écran Archives, de la navigation et de l'historique de conversations côté React.
- Configuration externalisée via variables d'environnement et documentation de démarrage.
- Désactivation du scan automatique du dossier de rapports afin d'éviter de réindexer à chaque démarrage des fichiers archivés ou déjà indexés.

## Correspondance fiche / code

| Exigence | État |
|---|---|
| Backend Spring Boot / Spring AI / Ollama | Spring Boot / Spring AI présents ; Ollama remplacé par Google Gemini en cloud gratuit (écart par rapport à la fiche, voir ci-dessous) |
| PostgreSQL + pgvector | Présent dans le projet d'origine |
| Rôles ADMIN / USER, BCrypt, stateless HTTP Basic | Présent et règles ADMIN étendues |
| Ajout PDF et indexation | Présent, métadonnées de document ajoutées |
| Statuts ACTIVE / ARCHIVED | Ajoutés |
| Archivage / restauration / suppression | Ajoutés |
| Conversations persistées par utilisateur | Ajoutées |
| Historique récent dans le prompt | Ajouté au service de chat |
| Interface archives | Ajoutée |
| Gestion utilisateurs | Présente dans le projet d'origine |
| Docker Compose | Présent, variables de configuration actualisées |

## Points à vérifier dans l'environnement de déploiement

- Le conteneur backend est construit avec Java 25 ; la compilation n'a pas pu être exécutée dans l'environnement de préparation, qui ne dispose que de Java 21 et ne pouvait pas télécharger Maven.
- Le build React n'a pas pu être validé : l'installation npm a expiré et Vite n'était donc pas disponible dans l'environnement de préparation.
- Les versions Spring Boot 4.2.0 et Spring AI 2.1.0 du projet doivent être résolues par Maven lors du build Docker ; vérifier leur disponibilité dans les dépôts configurés.
- Si un ancien vector store contient des chunks sans métadonnée `status`, ces chunks ne seront pas sélectionnés par le nouveau filtre. Sauvegarder les données puis réindexer les rapports actifs après mise à niveau.
- Le schéma JPA est configuré en `ddl-auto=update` pour le développement. Pour une mise en production, ajouter des migrations versionnées (Flyway ou Liquibase).
- HTTP Basic doit être utilisé derrière HTTPS en production. Ne pas conserver les mots de passe d'exemple.
- La dimension pgvector doit correspondre exactement au modèle d'embeddings choisi.

## Note sur l'indexation

L'indexation reste synchrone dans cette version : le front attend la fin de la requête. Nginx conserve un délai de proxy élevé. Pour de gros corpus, l'évolution recommandée est un traitement asynchrone avec état de progression (job d'indexation), reprise après erreur et limitation de concurrence.

## Mise à jour : modèles cloud gratuits à la place d'Ollama

- Les starters Spring AI `ollama` sont remplacés par `google-genai` (chat) et `google-genai-embedding` (embeddings), configurés par `GEMINI_API_KEY`, `CHAT_MODEL`, `EMBEDDING_MODEL` et `EMBEDDING_DIMENSIONS` (voir README).
- L'indexation envoie les chunks par lots et réessaie avec une attente croissante quand l'API répond 429/503 ; si un lot échoue définitivement, les vecteurs déjà ajoutés pour ce fichier sont retirés.
- Les erreurs de quota pendant le chat renvoient un HTTP 429 avec un message lisible.
- Les vecteurs `bge-m3` ne sont pas compatibles : vider `vector_store` et réindexer (procédure dans le README).
- Le projet n'a pas pu être compilé ni testé de bout en bout dans l'environnement de préparation (pas de Maven ni d'accès à l'API Gemini) : lancer `docker compose up --build`, indexer un PDF et poser une question pour valider.
- La fiche PFE mentionne Ollama : confirmer avec l'encadrant que l'usage d'un service cloud est accepté.
