# SpamGuard

Détection de SMS frauduleux : modèle scikit-learn + API FastAPI + application Android
(TP Sup'Ptic, Licence 3 IR-RC). Thème n°6 « AntiArnaque ».

> **Projet en cours de réalisation.** Le guide complet de A à Z, avec le code de chaque étape,
> les commandes exactes et le dépannage, se trouve dans **[`GUIDE.md`](GUIDE.md)**.

## Le projet

L'utilisateur colle un SMS dans l'application Android ; celle-ci interroge une API FastAPI qui
exécute un modèle de classification de texte (TF-IDF + Naive Bayes ou régression logistique)
entraîné sur le dataset public *SMS Spam Collection*. L'application affiche un verdict
(« Arnaque probable » / « Message fiable »), un niveau de confiance, un conseil de sécurité,
un historique et les performances du modèle.

```
Android (Java/XML, MVVM + Retrofit)  ──HTTP/JSON──▶  FastAPI  ──▶  spam_model.joblib
```

## 1. Entraîner le modèle

```bash
python -m venv .venv
# Windows : .venv\Scripts\activate
# Linux/macOS : source .venv/bin/activate
pip install -r requirements.txt
python ml/train.py
```

Le script écrit `ml/modele/spam_model.joblib` et `ml/modele/metrics.json`.

## 2. Lancer l'API

```bash
cd api
uvicorn main:app --reload --host 0.0.0.0 --port 8000
# Documentation interactive : http://localhost:8000/docs
```

## 3. Lancer l'application

Ouvrir le dossier `android/` dans Android Studio, démarrer un émulateur, cliquer sur **Run**.
L'API doit tourner pendant les tests. Sur un téléphone réel, remplacer `10.0.2.2` par l'adresse IP
du PC dans `RetrofitClient.java` (voir `GUIDE.md` §8.8).

## Contrat d'API

| Méthode | URL | Corps | Réponse |
|---|---|---|---|
| GET | `/api/sante` | — | `{"statut": "ok"}` |
| GET | `/api/modele` | — | métriques du modèle |
| POST | `/api/analyser` | `{"texte": "..."}` (1 à 1000 caractères) | verdict, ou 422 |

## Résultats obtenus (jeu de test)

| Modèle | Exactitude | Précision spam | Rappel spam | F1 spam |
|---|---|---|---|---|
| Naive Bayes | à compléter | à compléter | à compléter | à compléter |
| Régression logistique | à compléter | à compléter | à compléter | à compléter |

## Structure du dépôt

- `ml/` — dataset, entraînement et évaluation du modèle
- `api/` — serveur FastAPI
- `android/` — application Android (Java/XML, MVVM)
- `GUIDE.md` — guide de réalisation complet pour le binôme
- `REPONSES.md` — réponses aux questions de cours

## Données

Almeida, T. & Hidalgo, J. (2011). *SMS Spam Collection* [Dataset]. UCI Machine Learning
Repository. https://doi.org/10.24432/C5CC84 — licence CC BY 4.0.

## Auteurs

- Prénom NOM (étudiant A)
- Prénom NOM (étudiant B)
