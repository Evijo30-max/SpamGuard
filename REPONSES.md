# Réponses aux questions de cours

> Chiffres issus de notre entraînement (`ml/modele/metrics.json`) et de nos tests sur l'API.

## 1. Un modèle qui répond toujours « ham »

Sur les 5 574 messages du dataset, environ 13 % sont des spams et environ 87 % des `ham`.
Un modèle qui répondrait toujours `ham` aurait donc une exactitude d'environ **86,6 %**
(4 827 messages bien classés sur 5 574).

L'exactitude seule est trompeuse parce que le dataset est **déséquilibré** : la classe majoritaire
écrase tout. Ce modèle n'attrape **aucune** arnaque — son rappel spam est **0** — et pourtant il
« score » 86,6 %. Il donne l'illusion d'être bon.

Métriques à regarder à la place :

- la **matrice de confusion** (combien de faux négatifs ?) ;
- la **précision** et le **rappel** de la classe `spam` ;
- le **F1**, qui pénalise un modèle déséquilibré ;
- éventuellement le PR-AUC ou le balanced accuracy.

Conclusion : sur un problème déséquilibré, l'exactitude est une métrique de confort, pas une preuve
de qualité.

## 2. Faux positif ou faux négatif : lequel est le plus grave ?

Pour un filtre anti-arnaque, le **faux négatif** est le plus grave : une arnaque classée « message
fiable » passe, et l'utilisateur peut perdre de l'argent, communiquer un code PIN ou cliquer sur un
lien malveillant. Le faux positif (message légitime signalé comme spam) est gênant — l'utilisateur
est alerté à tort, peut perdre confiance et ignorer les alertes — mais il ne cause pas directement
de perte financière.

Il faut donc surveiller en priorité le **rappel (recall) de la classe spam**, tout en gardant un œil
sur la précision pour que les alertes restent crédibles. Dans notre modèle retenu :

- précision spam = **0,9927** : très peu de fausses alertes ;
- rappel spam = **0,9128** : environ 9 % des spams du jeu de test passent encore ;
- F1 spam = **0,9510**.

Pistes d'arbitrage : viser un rappel plus élevé (par exemple ≥ 0,95), imposer un plancher de
précision (par exemple ≥ 0,90), baisser le seuil de décision sous 0,5 pour déclarer spam plus
facilement, ou utiliser une matrice de coûts qui pénalise davantage les faux négatifs
(`class_weight="balanced"` est déjà utilisé pour la régression logistique).

## 3. L'historique après fermeture complète de l'application

L'historique est stocké dans un `MutableLiveData<List<Analyse>>` à l'intérieur du
`AnalyseRepository`, un **singleton en mémoire**. Il survit :

- aux changements d'écran (MainActivity ↔ HistoriqueActivity), car le singleton est partagé ;
- aux **rotations**, car le `ViewModel` et le singleton ne sont pas détruits.

Mais il ne survit **pas** à la mort du **processus** Android (application retirée des récents,
mémoire récupérée par le système, redémarrage du téléphone). À la réouverture, le singleton est
recréé avec une liste vide : c'est le comportement observé.

Pour le conserver, il faut une **persistance** : SQLite (ou Room). Principe :

1. Créer une table `analyses(id INTEGER PRIMARY KEY AUTOINCREMENT, texte TEXT, spam INTEGER,
   probabilite REAL, horodatage INTEGER)`.
2. À chaque analyse réussie, faire un `INSERT` (en plus de la mise à jour du `LiveData`).
3. Au démarrage, lire la table (`SELECT ... ORDER BY horodatage DESC`) et alimenter le `LiveData`.
4. « Tout effacer » devient un `DELETE FROM analyses`.

C'est exactement le mécanisme du TP « Carnet de Personnes ». Bonus possible : synchronisation
Firebase, mais attention aux conflits et à la confidentialité des SMS.

## 4. Test d'un SMS d'arnaque en français

Messages testés sur notre API (modèle Naive Bayes) :

| Message | Verdict | P(spam) |
|---|---|---|
| « Félicitations ! Vous avez gagné 500 000 FCFA. Cliquez sur ce lien pour réclamer votre prix avant ce soir. » | spam | 0,9946 |
| « Votre compte Mobile Money est suspendu. Envoyez votre code PIN au 0700000000 pour le réactiver. » | spam | 0,8842 |
| « Bonjour, votre colis est en attente. Merci de régler les frais de douane en cliquant sur ce lien. » | **ham** | 0,0103 |
| « Urgent, votre compte bancaire a été suspendu. Confirmez vos informations personnelles immédiatement. » | spam | 0,7279 |
| « Salut, on se voit toujours à la bibliothèque à 17h ? » | ham | 0,0215 |

Le résultat est donc **irrégulier** : certains messages français sont bien détectés (souvent grâce
à des nombres, des mots proches de l'anglais ou des motifs appris), mais une arnaque française
réaliste peut passer inaperçue avec une probabilité très faible. Le modèle n'a **pas** appris le
français.

Explication : le TF-IDF a été entraîné sur des **mots anglais** (`win`, `claim`, `prize`, `urgent`,
`free`). Les mots français sont majoritairement hors vocabulaire (out-of-vocabulary) : le vecteur
est quasi vide et le classifieur retombe près de sa fréquence de base (majorité de `ham`). C'est un
cas de **décalage de domaine** (domain shift).

Pistes d'amélioration, par ordre de coût :

1. **Règles complémentaires** avant/après le modèle : mots-clés français (`gagné`, `FCFA`,
   `cliquez`, `code PIN`, `urgent`, `compte suspendu`, `frais`), liens raccourcis, numéros
   surtaxés. Hybride règles + modèle.
2. **Traduire** le SMS en anglais avant l'analyse (API de traduction), puis appliquer le modèle.
3. **Constituer un dataset français** (collecte annotée, messages synthétiques réalistes) et
   réentraîner ou faire du transfert d'apprentissage.
4. **Fine-tuner** un modèle multilingue (par exemple un petit transformer) — plus lourd, hors
   scope du TP.

Limite éthique à assumer : l'application ne doit pas promettre une détection parfaite. L'écran
« À propos du modèle » et les conseils de sécurité rappellent que le verdict est une **aide**, pas
une garantie.


## 5. Interprétation des probabilités

La probabilité affichée par SpamGuard représente une estimation produite par le modèle et non une certitude absolue. L'utilisateur doit toujours rester vigilant, même lorsqu'un message est classé comme fiable.

---

# Partie Finale — API hébergée (`https://spamguard.sikapal.org`)

## Partie A — Exploration des routes dans Swagger

| Méthode | URL | Corps envoyé (JSON) | Code HTTP reçu | Réponse (JSON) |
|---|---|---|---|---|
| `GET` | `/api/sante` | — | `200` | `{"statut":"ok"}` |
| `GET` | `/api/modele` | — | `200` | `{"algorithme":"Naive Bayes","exactitude":0.9874,"precision_spam":0.9927,"rappel_spam":0.9128,"f1_spam":0.951,"nb_entrainement":4459,"nb_test":1115,"date_entrainement":"2026-11-11 19:17"}` |
| `POST` | `/api/analyser` | `{"texte":"WINNER!! You have won a 1000 cash prize. Call 09061701461 now to claim."}` | `200` | `{"spam":true,"label":"spam","probabilite_spam":1.0}` |
| `POST` | `/api/analyser` (texte vide) | `{"texte":""}` | `422` | `{"status":422,"message":"Le texte doit contenir entre 1 et 1000 caractères."}` |

- Interface Java décrivant les appels : `network/ApiService.java`.
- Classe Java correspondant à la réponse de `/api/analyser` : `model/ReponseAnalyse.java`.
- Si l'on oublie le `/` final dans `BASE_URL`, Retrofit lève `IllegalArgumentException: baseUrl must end in /: https://spamguard.sikapal.org`.

## Partie D — Tableau des erreurs réseau

| # | Situation provoquée | Méthode appelée | Message ou exception obtenue | Explication en une phrase |
|---|---|---|---|---|
| 1 | Téléphone en mode avion | `onFailure` | `UnknownHostException : Unable to resolve host "spamguard.sikapal.org": No address associated with hostname` | Sans connexion réseau ni DNS, le téléphone ne peut pas résoudre le nom de domaine du serveur. |
| 2 | Faute de frappe dans le nom de domaine | `onFailure` | `UnknownHostException : Unable to resolve host "spamguard.sikapall.org": No address associated with hostname` | Le serveur DNS ne trouve aucune adresse IP associée à ce nom de domaine inexistant. |
| 3 | URL en `http://` au lieu de `https://` | `onFailure` | `UnknownServiceException : CLEARTEXT communication to spamguard.sikapal.org not permitted by network security policy` | Android bloque par défaut le trafic HTTP en clair en l'absence de configuration `cleartextTrafficPermitted`. |
| 4 | Chemin erroné dans `ApiService` (`api/sant`) | `onResponse` (`isSuccessful() == false`) | `Erreur HTTP 404` | Le serveur a bien reçu la requête HTTPS mais la route demandée n'existe pas côté FastAPI. |
| 5 | Texte composé uniquement d'espaces sans vérification côté app | `onResponse` (`isSuccessful() == false`) | `422` — `Le texte doit contenir entre 1 et 1000 caractères.` | Le serveur reçoit le JSON mais Pydantic rejette le champ vide après `strip_whitespace=True` et renvoie une erreur de validation 422. |