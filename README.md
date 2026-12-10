# SpamGuard

**Auteurs :**
- **EVINA MBAHO Eric** — ITT3-IR (Étudiant A) — GitHub : [@Evijo30-max](https://github.com/Evijo30-max)
- **AKEH Laila Rosalie** — ITT3-RC (Étudiant B) — GitHub : [@akehlaila-del](https://github.com/akehlaila-del)

Détection de SMS frauduleux : modèle scikit-learn + API FastAPI + application Android
(TP Sup'Ptic, Licence 3 IR-RC). Thème n°6 « AntiArnaque ».

L'utilisateur colle un SMS dans l'application Android ; celle-ci interroge une API FastAPI qui
exécute un modèle de classification de texte (TF-IDF + Naive Bayes ou régression logistique)
entraîné sur le dataset public *SMS Spam Collection*. L'application affiche un verdict
(« Arnaque probable » / « Message fiable »), un niveau de confiance, un conseil de sécurité,
un historique et les performances du modèle.

```
Android (Java/XML, MVVM + Retrofit)  ──HTTP/JSON──▶  FastAPI  ──▶  spam_model.joblib
```

## Télécharger l'APK (le plus simple)

[Télécharger `SpamGuard-v1.0.apk`](https://github.com/Evijo30-max/SpamGuard/releases/download/v1.0/SpamGuard-v1.0.apk),
puis l'installer sur le téléphone (autoriser l'installation depuis une source inconnue).

**Aucune API ni configuration n'est nécessaire** : le modèle est embarqué dans l'APK et l'analyse
se fait directement sur le téléphone, même sans réseau. L'API FastAPI reste utilisée en priorité
lorsqu'elle est joignable.

## 1. Entraîner le modèle

```bash
python -m venv .venv
# Windows : .venv\Scripts\activate
# Linux/macOS : source .venv/bin/activate
pip install -r requirements.txt
python ml/train.py
```

Le script écrit `ml/modele/spam_model.joblib` et `ml/modele/metrics.json`.
Il compare deux pipelines sur le même TF-IDF (1–2 grams, `min_df=2`) :

- `MultinomialNB(alpha=0.1)` ;
- `LogisticRegression(max_iter=1000, class_weight="balanced")`.

Le modèle retenu est celui qui obtient le meilleur F1 sur la classe `spam`.

## 2. Lancer l'API

```bash
cd api
uvicorn main:app --reload --host 0.0.0.0 --port 8000
# Documentation interactive : http://localhost:8000/docs
```

| Méthode | URL | Corps | Réponse |
|---|---|---|---|
| GET | `/api/sante` | — | `{"statut": "ok"}` |
| GET | `/api/modele` | — | métriques du modèle |
| POST | `/api/analyser` | `{"texte": "..."}` (1 à 1000 caractères) | verdict, ou 422 |

Exemple :

```bash
curl -X POST http://localhost:8000/api/analyser \
  -H "Content-Type: application/json" \
  -d "{\"texte\":\"WINNER!! You have won a 1000 cash prize. Call 09061701461 now to claim.\"}"
```

## 3. Lancer l'application

Ouvrir le dossier `android/` dans Android Studio, démarrer un émulateur (ou brancher un téléphone), cliquer sur **Run**.

L'application fonctionne **directement hors-ligne** grâce au modèle embarqué (`android/app/src/main/assets/model.json`) : si l'API FastAPI tourne, elle est interrogée en priorité ; sinon, l'application bascule automatiquement sur le modèle local sans erreur « Serveur injoignable » (voir `DEPANNAGE.md`).

L'APK de la version 1.0 (mis à jour le 10/12/2026) est joint à la release GitHub : il contient le
modèle embarqué et fonctionne donc sans serveur.

## Résultats obtenus (jeu de test)

Split 80/20 stratifié, `random_state=42` : 4 459 SMS d'entraînement, 1 115 SMS de test.

| Modèle | Exactitude | Précision spam | Rappel spam | F1 spam |
|---|---|---|---|---|
| Naive Bayes (retenu) | 0,9874 | 0,9927 | 0,9128 | 0,9510 |
| Régression logistique | 0,9830 | 0,9392 | 0,9329 | 0,9360 |

Matrice de confusion du modèle retenu (lignes = réalité, colonnes = prédiction `[ham, spam]`) :

```
[[957   9]
 [ 10 139]]
```

Le jeu de test contient 1 115 messages. Un modèle qui répondrait toujours `ham` aurait une
exactitude d'environ 86,6 % mais un rappel spam nul : c'est pourquoi le rappel et le F1 sont
suivis en priorité.

## Captures

Captures prises sur un téléphone Android (Vivo V21, Android 13), l'API tournant sur le PC et
reliée par USB avec `adb reverse tcp:8000 tcp:8000` (l'URL de test pointe alors sur
`http://127.0.0.1:8000/`).

| Analyse d'une arnaque | Message fiable |
|---|---|
| ![Arnaque probable](captures/spam.png) | ![Message fiable](captures/fiable.png) |

| Historique | À propos du modèle |
|---|---|
| ![Historique des analyses](captures/historique.png) | ![Métriques du modèle](captures/modele.png) |

## Tests de recette

- `python ml/train.py` : 5 574 messages, deux rapports, deux fichiers dans `ml/modele/`.
- API : `/api/sante` 200 ; `/api/modele` identique à `metrics.json` ; spam/normal corrects ;
  422 lisible pour un texte vide, absent ou de plus de 1 000 caractères.
- Android : `./gradlew :app:assembleDebug` passe ; les trois écrans (analyse, historique, modèle)
  sont branchés ; les états CHARGEMENT / SUCCES / ERREUR sont gérés.
- Git : branches `feature/*`, PR relues et mergées, conflits de l'étape 6 résolus, tag `v1.0`.

## Structure

- `ml/` — dataset, entraînement et évaluation du modèle
- `api/` — serveur FastAPI
- `android/` — application Android (Java/XML, MVVM)
- `GUIDE.md` — guide de réalisation complet pour le binôme
- `REPONSES.md` — réponses aux questions de cours

## Données

Almeida, T. & Hidalgo, J. (2011). *SMS Spam Collection* [Dataset]. UCI Machine Learning
Repository. https://doi.org/10.24432/C5CC84 — licence CC BY 4.0.

## Questions de compréhension (API hébergée)

1. **Pourquoi le reste du code (modèles, ViewModel, écrans) n'a-t-il pas eu besoin d'être modifié lors du passage à l'API hébergée ?**
   Grâce à l'architecture MVVM et au respect du même contrat d'API JSON : `RetrofitClient` centralise l'URL de base, `ApiService` et les classes modèles (`RequeteAnalyse`, `ReponseAnalyse`, `InfosModele`, `EtatServeur`) ne dépendent que des routes et du format JSON, et le Repository, le ViewModel ainsi que les Activities restent totalement indépendants de l'adresse physique du serveur.
2. **Pourquoi l'adresse `10.0.2.2` fonctionnait-elle dans l'émulateur, mais pas sur un vrai téléphone ?**
   `10.0.2.2` est un alias réseau spécial du routeur virtuel de l'émulateur Android qui redirige vers le `localhost` (`127.0.0.1`) du PC hôte ; sur un téléphone réel, cette adresse ne pointe pas vers l'ordinateur de développement.
3. **Quelle est la différence entre un appel qui arrive dans `onFailure` et une réponse 404 ou 422 qui arrive dans `onResponse` ?**
   `onFailure` est déclenché lorsque la communication réseau échoue avant d'obtenir une réponse HTTP (mode avion, erreur DNS, timeout, trafic HTTP en clair bloqué), tandis que `onResponse` est déclenché dès que le serveur renvoie une réponse HTTP valide, même s'il s'agit d'un code d'erreur applicatif comme `404` ou `422` (`response.isSuccessful()` vaut alors `false`).
4. **Pourquoi n'avez-vous plus besoin du fichier `network_security_config.xml` ?**
   Parce que l'API hébergée (`https://spamguard.sikapal.org/`) utilise **HTTPS**, qui est chiffré et autorisé par défaut par Android, contrairement au HTTP en clair (`http://10.0.2.2:8000/`) utilisé en local.



> **Conseil de sécurité :** SpamGuard est un outil d'aide à la détection. Il ne remplace pas la vigilance de l'utilisateur face aux liens suspects, aux demandes de codes PIN ou aux sollicitations financières inhabituelles.