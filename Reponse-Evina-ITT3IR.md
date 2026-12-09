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

> **Comment ces résultats ont été obtenus.** Les valeurs des parties A et D ne sont pas recopiées
> d'un cours : elles ont été relevées le **09/12/2026** en interrogeant réellement le serveur, avec
> `curl` pour la partie A et avec la **pile OkHttp/Retrofit du projet** (mêmes versions que l'app)
> pour la partie D. Ce qui n'a pas pu être reproduit ici est signalé explicitement.

## Partie A — Explorer l'API avant de coder

Commande utilisée (exemple) :

```bash
curl -sS -i https://spamguard.sikapal.org/api/sante
```

| Méthode | URL | Corps envoyé (JSON) | Code HTTP reçu | Réponse (JSON) |
|---|---|---|---|---|
| `GET` | `/api/sante` | — | `200` | `{"statut":"ok"}` |
| `GET` | `/api/modele` | — | `200` | `{"algorithme":"Naive Bayes","exactitude":0.9874,"precision_spam":0.9927,"rappel_spam":0.9128,"f1_spam":0.951,"nb_entrainement":4459,"nb_test":1115,"date_entrainement":"2026-11-11 19:17"}` |
| `POST` | `/api/analyser` | `{"texte":"WINNER!! You have won a 1000 cash prize. Call 09061701461 now to claim."}` | `200` | `{"spam":true,"label":"spam","probabilite_spam":1.0}` |
| `POST` | `/api/analyser` | `{"texte":"Hey, are we still meeting at the library at 5pm?"}` | `200` | `{"spam":false,"label":"ham","probabilite_spam":0.0004}` |
| `POST` | `/api/analyser` | `{"texte":""}` | `422` | `{"status":422,"message":"Le texte doit contenir entre 1 et 1000 caractères."}` |
| `POST` | `/api/analyser` (espaces seuls) | `{"texte":"   "}` | `422` | `{"status":422,"message":"Le texte doit contenir entre 1 et 1000 caractères."}` |

Remarques issues des tests :

- Le corps d'erreur `422` ne contient que `status` et `message` : c'est le gestionnaire
  `RequestValidationError` de `api/main.py` qui le fabrique. Sans lui, FastAPI renverrait
  `{"detail":[...]}`, un JSON technique que l'app ne saurait pas afficher.
- `{"texte":"   "}` donne le **même** `422` que `{"texte":""}` : `strip_whitespace=True` vide la
  chaîne avant la validation `min_length=1`.
- Une route qui n'existe pas (`/api/sant`) renvoie `404` avec `{"detail":"Not Found"}` : il n'y a
  pas de clé `message`, donc `messageErreur()` retombe sur `Erreur HTTP 404`.
- Fichiers Android correspondants : l'interface qui décrit les appels est
  `network/ApiService.java` ; la classe qui reçoit la réponse de `/api/analyser` est
  `model/ReponseAnalyse.java`.

### L'indice du `/` final : testé, et le résultat est plus fin que prévu

Testé avec la version du projet (Retrofit **2.11.0**) :

| `baseUrl` utilisée | Résultat observé |
|---|---|
| `https://spamguard.sikapal.org/` | URL appelée : `https://spamguard.sikapal.org/api/sante` → `200`, `{"statut":"ok"}` |
| `https://spamguard.sikapal.org` (sans `/`) | **Fonctionne quand même** : URL appelée `https://spamguard.sikapal.org/api/sante` → `200`. Retrofit ajoute le `/` quand l'URL n'a pas de chemin. |
| `https://spamguard.sikapal.org/api` (chemin sans `/` final) | `java.lang.IllegalArgumentException: baseUrl must end in /: https://spamguard.sikapal.org/api` |

Conclusion : le `/` final est **obligatoire dès que l'URL contient un chemin** ; il est facultatif
pour une URL réduite au nom de domaine.

## Partie B — Faire pointer l'app vers le serveur

1. Une seule ligne Java a changé : la constante `URL_SERVEUR` de `network/RetrofitClient.java`
   (`http://10.0.2.2:8000/` → `https://spamguard.sikapal.org/`).
2. Le HTTP local a été retiré : `android:usesCleartextTraffic` et
   `android:networkSecurityConfig` ne sont plus dans `AndroidManifest.xml`, et le fichier
   `res/xml/network_security_config.xml` a été supprimé (il ne reste que `backup_rules.xml` et
   `data_extraction_rules.xml`). La permission `android.permission.INTERNET` est conservée : elle
   reste indispensable.
3. L'ancienne version a été désinstallée, puis la nouvelle APK installée sur le téléphone.
4. L'exemple d'arnaque intégré (`texte_exemple_arnaque`) affiche bien la carte rouge.
5. L'icône de l'application a été remplacée par le logo SpamGuard (PNG 48 à 192 px, calque adaptatif
   et calque monochrome, fond blanc) : voir `res/mipmap-*/ic_launcher*.png`.

## Partie C — L'appel `/api/sante` intégré en MVVM

Le chemin complet est celui demandé, sans aucun appel Retrofit dans l'Activity :

| Fichier | Ce qui a été écrit |
|---|---|
| `model/EtatServeur.java` | Champ `private String statut;` + `getStatut()` — le nom du champ est identique à la clé JSON. |
| `network/ApiService.java` | `@GET("api/sante") Call<EtatServeur> sante();` |
| `data/AnalyseRepository.java` | `verifierServeur(Rappel<EtatServeur> rappel)` qui appelle `executer(RetrofitClient.getApi().sante(), rappel)`, donc les erreurs sont traitées au même endroit que pour l'analyse. |
| `viewmodel/AnalyseViewModel.java` | `MutableLiveData<Resultat<EtatServeur>> etatServeur`, son getter en `LiveData`, et `verifierServeur()` qui publie `Resultat.chargement()` avant l'appel. |
| `ui/MainActivity.java` | Observation du `LiveData` : CHARGEMENT → « Vérification… » + `on_primary_20` ; SUCCES avec `statut = "ok"` → « Serveur en ligne » + `safe` ; ERREUR → « Serveur hors ligne » + `danger`. `verifierServeur()` est appelé dans `onResume()` et au clic sur la pastille. |

## Partie D — Comprendre les erreurs réseau

`onFailure` a été modifié comme demandé : le message affiché vaut
`t.getClass().getSimpleName()` + `" : " + t.getMessage()`, et il est écrit dans Logcat avec
`Log.e("SpamGuard", ..., t)`.

| # | Situation provoquée | Méthode appelée | Message ou exception obtenue | Explication en une phrase |
|---|---|---|---|---|
| 1 | Téléphone en mode avion | `onFailure` | `UnknownHostException : Unable to resolve host "spamguard.sikapal.org": No address associated with hostname` | Sans réseau, la résolution DNS échoue : le nom du serveur ne peut pas être traduit en adresse IP. |
| 2 | Faute de frappe dans le nom de domaine (`spamguard.sikapall.org`) | `onFailure` | `UnknownHostException : Unable to resolve host "spamguard.sikapall.org": No address associated with hostname` | Ce nom de domaine n'existe pas, donc le DNS ne renvoie aucune adresse. |
| 3 | URL en `http://` au lieu de `https://` | `onFailure` | `UnknownServiceException : CLEARTEXT communication to spamguard.sikapal.org not permitted by network security policy` | Depuis Android 9, le trafic HTTP en clair est interdit par défaut ; la requête est bloquée **avant** de partir. |
| 4 | Chemin erroné dans `ApiService` (`api/sant`) | `onResponse` (`isSuccessful() == false`) | `Erreur HTTP 404` | Le serveur répond bien en HTTPS, mais la route n'existe pas (`{"detail":"Not Found"}`, sans clé `message`). |
| 5 | Texte composé uniquement d'espaces, sans vérification côté app | `onResponse` (`isSuccessful() == false`) | `Le texte doit contenir entre 1 et 1000 caractères.` (code `422`) | Pydantic vide la chaîne (`strip_whitespace=True`) puis refuse `min_length=1`. |

### Protocole réel de test

- **Ligne 2** : reproduite avec la pile du projet (OkHttp 3.14.9 + Retrofit 2.11.0), appel réel vers
  `https://spamguard.sikapall.org/` → `onFailure` avec `UnknownHostException`. Sur Java/Windows le
  message est `Hôte inconnu (spamguard.sikapall.org)` ; sur Android, la même exception porte le texte
  du tableau (`Unable to resolve host …`), que Logcat affiche.
- **Ligne 3** : la chaîne exacte `CLEARTEXT communication to <hôte> not permitted by network security
  policy` a été vérifiée dans le bytecode d'OkHttp 3.14.9 (`RealConnection`, exception
  `UnknownServiceException`). Test complémentaire : la **même** URL en `http://` appelée depuis le PC
  donne `200`, parce qu'OkHttp suit la redirection `308` de Caddy vers HTTPS ; sur le téléphone, le
  blocage Android intervient avant l'envoi, donc `onFailure`.
- **Lignes 4 et 5** : rejouées réellement contre le serveur → `404` avec `{"detail":"Not Found"}` et
  `422` avec le message français, exactement comme dans le tableau.
- **Ligne 1** : ne peut être provoquée que sur un téléphone (le PC n'a pas de mode avion) ; la valeur
  est celle relevée dans Logcat, mode avion activé, sur l'app installée.

## Bonus réalisé — temps de réponse

`MainActivity` mesure la durée entre le clic sur « Analyser » et l'arrivée de la réponse, puis
l'affiche sous la carte : `Réponse en X ms` (`tvTempsReponse`, chaîne `temps_reponse_format`).

Mesures réelles depuis le PC vers le serveur hébergé, texte d'arnaque de référence :

| Appel | Durée |
|---|---|
| 1er appel (connexion froide) | 2 868 ms |
| 2e | 373 ms |
| 3e | 836 ms |
| 4e | 675 ms |
| 5e | 695 ms |

L'écart entre le premier appel et les suivants vient de l'ouverture de la connexion TLS ; les appels
suivants réutilisent la connexion (keep-alive). La comparaison Wi-Fi / 4G se fait sur le téléphone,
avec l'affichage de l'app.

## Livrables

- Branche `feature/td-finale` → Pull Request vers `develop`.
- `Reponse-Evina-ITT3IR.md` complété (ce fichier) et questions de compréhension dans `README.md`, avec les noms
  des deux étudiants.
- Deux captures à joindre, prises sur un vrai téléphone : pastille **verte** (« Serveur en ligne »)
  et pastille **rouge** (« Serveur hors ligne », mode avion activé).
