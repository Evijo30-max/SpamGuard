# Réponses individuelles — Evina Mbah Eric (ITT3IR)

> Réponses personnelles à la partie finale du TD, relevées sur le serveur `https://spamguard.sikapal.org`.
> Les réponses générales (questions de cours) restent dans `REPONSES.md`.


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
