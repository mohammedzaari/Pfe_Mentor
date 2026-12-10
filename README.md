# PFE Mentor – déploiement local

    docker compose up --build

Prérequis : Ollama installé sur la machine, démarré, avec les modèles `bge-m3` et `mistral` (`ollama pull bge-m3 && ollama pull mistral`).
Sous Linux, démarrer Ollama avec OLLAMA_HOST=0.0.0.0 pour qu'il soit joignable depuis Docker.

L'application est ensuite sur http://localhost:3000

Comptes : admin / admin (ajoute le contexte), etudiant / etudiant (recherche et téléchargement).
Mots de passe modifiables : ADMIN_PASSWORD=... USER_PASSWORD=... docker compose up

Développement sans Docker : backend sur le port 80 (application.properties), puis `npm install && npm run dev` dans pfe-mentor-ui.
