# GUIDE SPAMGUARD — de zéro à la note maximale

> **Fichier socle du binôme.** Ce guide ne remplace pas le sujet du professeur : il le traduit en
> actions concrètes, dans l'ordre, avec les commandes exactes, le code complet, les pièges réels et
> les solutions. Gardez-le ouvert pendant les trois séances.
>
> **Projet :** SpamGuard — détection de SMS frauduleux (thème n°6 « AntiArnaque »)
> **Cours :** Développement des services et applications mobiles — Licence 3 IR-RC
> **Dépôt :** https://github.com/Evijo30-max/SpamGuard
> **Binôme :** Étudiant A (dépôt, modèle, API, historique) + Étudiant B (réseau, écran d'analyse, écran modèle)

---

## Sommaire

0. [Mode d'emploi de ce guide](#0-mode-demploi-de-ce-guide)
1. [Le projet en 10 minutes](#1-le-projet-en-10-minutes)
2. [Architecture et vocabulaire](#2-architecture-et-vocabulaire)
3. [La fiche projet à recopier](#3-la-fiche-projet-à-recopier)
4. [Préparer les deux ordinateurs](#4-préparer-les-deux-ordinateurs)
5. [Étape 0 — Dépôt, binôme, environnement, dataset](#5-étape-0--dépôt-binôme-environnement-dataset)
6. [Étape 1 — Le modèle de Machine Learning](#6-étape-1--le-modèle-de-machine-learning)
7. [Étape 2 — L'API FastAPI](#7-étape-2--lapi-fastapi)
8. [Étape 3 — Android : Retrofit, Repository, ViewModel](#8-étape-3--android--retrofit-repository-viewmodel)
9. [Étape 4 — L'écran d'analyse](#9-étape-4--lécran-danalyse)
10. [Étape 5 — L'écran historique](#10-étape-5--lécran-historique)
11. [Étape 6 — L'écran « À propos du modèle » et les conflits Git](#11-étape-6--lécran-à-propos-du-modèle-et-les-conflits-git)
12. [Étape 7 — Release, APK, README, livrables](#12-étape-7--release-apk-readme-livrables)
13. [Tests de recette complets](#13-tests-de-recette-complets)
14. [Dépannage : les erreurs qu'on rencontre vraiment](#14-dépannage--les-erreurs-quon-rencontre-vraiment)
15. [Questions de cours : réponses rédigées](#15-questions-de-cours--réponses-rédigées)
16. [Bonus (et ce qu'il ne faut PAS faire)](#16-bonus-et-ce-quil-ne-faut-pas-faire)
17. [Organisation, rôles, planning, Git au quotidien](#17-organisation-rôles-planning-git-au-quotidien)
18. [Annexes](#18-annexes)

---

## 0. Mode d'emploi de ce guide

### 0.1 Les trois règles d'or

1. **Une étape = une branche = une Pull Request.** On ne travaille jamais directement sur `main` ni
   sur `develop`. Chaque étape du sujet correspond à une branche nommée exactement comme le sujet
   l'indique (`feature/ml-training`, `feature/api`, …).
2. **On ne passe à l'étape suivante que lorsque le test de l'étape est vert.** Chaque étape se
   termine par une zone « TEST DE SORTIE ». Tant qu'elle échoue, ne continuez pas : le bug sera
   trois fois plus difficile à trouver plus tard.
3. **Le dépôt raconte votre travail.** Le professeur regarde les commits de chaque membre, les
   branches, les Pull Requests, les issues et la release. Un beau code poussé en un seul commit
   vaut moins qu'un code correct construit en commits réguliers et relus.

### 0.2 Comment lire les encadrés

| Symbole | Signification |
|---|---|
| **A** | Tâche de l'étudiant A (créateur du dépôt) |
| **B** | Tâche de l'étudiant B |
| **A+B** | À faire ensemble, ou à relire par l'autre |
| `> ASTUCE` | Gain de temps |
| `> PIÈGE` | Erreur classique — lisez-la avant de la vivre |
| `> TEST` | Ce que vous devez voir pour valider l'étape |
| `> NOTE PROF` | Ce qui est explicitement évalué |

### 0.3 Où trouver quoi

- Le sujet complet est découpé en trois PDF : **Partie 1** (étapes 0 à 2), **Partie 2** (étapes 3 et 4),
  **Partie 3** (étapes 5 à 7). Ce guide suit exactement le même ordre.
- Le fichier `README.md` à la racine est le mode d'emploi « utilisateur » du projet (installation,
  lancement, résultats). Ce guide-ci est le mode d'emploi « équipe » (qui fait quoi, comment, dans
  quel ordre).
- Les réponses aux questions de cours vont dans `Reponse-Evina-ITT3IR.md` (à créer à l'étape 7). Elles sont
  déjà rédigées au §15 : recopiez-les avec vos propres mots et **vos** chiffres.

### 0.4 La check-list des livrables (à cocher à la fin)

- [ ] Dépôt GitHub public avec `main`, `develop`, les branches `feature/*` et le tag `v1.0`
- [ ] Un `README.md` complet (installation, lancement, tableau des résultats, captures, auteurs)
- [ ] `Reponse-Evina-ITT3IR.md` avec les 3 questions de cours + le paragraphe sur le SMS français
- [ ] Le dataset versionné dans `ml/data/`
- [ ] `ml/train.py`, `ml/modele/spam_model.joblib`, `ml/modele/metrics.json`
- [ ] `api/main.py` qui démarre avec `uvicorn`
- [ ] Le code Android complet (Java/XML), compilable, testé sur émulateur
- [ ] 4 captures : analyse arnaque, analyse fiable, historique, à propos du modèle
- [ ] Une release GitHub `v1.0` avec l'APK attaché
- [ ] Des commits de **chacun** des deux membres, des PR relues, des issues fermées

---

## 1. Le projet en 10 minutes

### 1.1 Le problème

Au Cameroun comme partout, les SMS frauduleux sont massifs : faux gains de loterie, faux agents
Mobile Money, faux messages de banque, colis bloqué, compte suspendu… Ils demandent souvent de
rappeler un numéro surtaxé, de cliquer sur un lien ou de communiquer un code PIN. Les victimes sont
souvent des personnes peu à l'aise avec le numérique — dont vos parents.

### 1.2 La solution

**SpamGuard** est une application Android dans laquelle on **colle un SMS** ; elle affiche en moins
d'une seconde :

- un **verdict** : « Arnaque probable » (rouge) ou « Message fiable » (vert) ;
- un **pourcentage de confiance** et une jauge ;
- un **conseil de sécurité** adapté ;
- l'analyse est conservée dans un **historique** ;
- un écran **« À propos du modèle »** montre les performances réelles (exactitude, précision, rappel,
  F1) pour que l'utilisateur sache à quel point faire confiance à l'outil.

### 1.3 Ce que l'application ne fait pas (à assumer dans le rapport)

- Elle **ne lit pas** vos SMS automatiquement (aucune permission `READ_SMS`) : c'est un choix de
  respect de la vie privée, et une contrainte des règles Google Play.
- Elle **n'envoie que le texte collé** au serveur, rien d'autre.
- Le modèle est entraîné sur des **SMS en anglais** : il reconnaît mal les arnaques rédigées en
  français. C'est une limite **assumée**, expliquée et mesurée (c'est le sujet du bonus final).
- Elle nécessite que **l'API tourne** sur un ordinateur accessible depuis le téléphone (réseau local).
  Ce n'est pas une application « cloud » déployée sur Internet.

### 1.4 Pourquoi ce sujet est bien choisi

C'est le thème n°6 du catalogue. Il est classé « Intermédiaire », il ne dépend d'**aucune API
payante**, il tient dans **3 séances de 2 h**, et il couvre exactement les cinq compétences du cours :
Python/ML, API REST, Android Java/XML, architecture MVVM, et Git/GitHub en binôme.

### 1.5 Le contrat moral du binôme

Vous serez notés en partie sur la **contribution individuelle** visible dans Git. Donc :

- A ne fait pas tout le code « parce que c'est plus rapide » ;
- B ne se contente pas de « lancer l'app » ;
- chacun relit la PR de l'autre et laisse **au moins un commentaire utile** (question, remarque,
  test effectué). Une PR mergée sans relecture est un point perdu.

---

## 2. Architecture et vocabulaire

### 2.1 La vue d'ensemble

```
   TÉLÉPHONE ANDROID                          ORDINATEUR (le vôtre)
┌──────────────────────────┐            ┌──────────────────────────────┐
│  MainActivity (Java)     │            │  FastAPI (api/main.py)       │
│  HistoriqueActivity      │  HTTP      │    POST /api/analyser        │
│  ModeleActivity          │  JSON      │    GET  /api/modele          │
│        │                 │ ─────────► │    GET  /api/sante           │
│  AnalyseViewModel        │            │            │                 │
│        │                 │ ◄───────── │            ▼                 │
│  AnalyseRepository       │            │  spam_model.joblib           │
│        │                 │            │  (TF-IDF + classifieur)      │
│  Retrofit + Gson         │            │  metrics.json                │
└──────────────────────────┘            └──────────────────────────────┘
        L'app ne contient                     Le modèle est entraîné
        AUCUNE IA : elle                      UNE SEULE FOIS par
        affiche la réponse.                   ml/train.py.
```

### 2.2 Pourquoi cette architecture (et pas un modèle dans le téléphone)

| Option | Avantages | Inconvénients | Verdict |
|---|---|---|---|
| Modèle **dans** l'app (TFLite) | fonctionne hors ligne | conversion difficile depuis scikit-learn, APK lourd, réentraînement = nouvelle APK | bonus possible, pas le MVP |
| Modèle **sur un serveur** (retenu) | un seul modèle à mettre à jour, métriques centralisées, apprend l'API REST | il faut que le serveur tourne | **choix du sujet** |
| API cloud payante | aucun serveur à gérer | coût, quota, confidentialité des SMS | exclu |

C'est aussi ce qui rend le TP pédagogique : vous manipulez **les deux côtés** d'une architecture
client/serveur, ce qui est la compétence centrale du cours.

### 2.3 Le parcours d'un message, de bout en bout

1. L'utilisateur colle un SMS dans `TextInputEditText` et appuie sur **Analyser**.
2. `MainActivity` lit le texte, vérifie qu'il n'est pas vide, cache le clavier.
3. Elle appelle `viewModel.analyser(texte)`.
4. Le `ViewModel` publie immédiatement `Resultat.chargement()` → la barre de progression s'affiche.
5. Le `Repository` appelle Retrofit → `POST /api/analyser` avec `{"texte": "..."}` en JSON.
6. FastAPI valide le JSON avec Pydantic (1 à 1000 caractères), transforme le texte avec le TF-IDF
   **déjà entraîné**, interroge le classifieur, renvoie `{"spam": true, "label": "spam", "probabilite_spam": 0.97}`.
7. Retrofit désérialise la réponse dans `ReponseAnalyse` (grâce à `@SerializedName`).
8. Le `Repository` ajoute une ligne `Analyse` en tête de l'historique (dans un `LiveData`), puis
   transmet le `Resultat.succes(...)` au `ViewModel`.
9. `MainActivity` observe et affiche la carte colorée, la jauge animée et le conseil.
10. `HistoriqueActivity`, ouverte plus tard, observe **le même** `LiveData` et affiche la liste.

### 2.4 Le vocabulaire minimum (à connaître pour la soutenance)

| Terme | Définition en une phrase |
|---|---|
| **API REST** | Un ensemble d'URL (« endpoints ») qu'on appelle en HTTP pour lire ou envoyer des données. |
| **Endpoint** | Une URL précise + une méthode HTTP, par exemple `POST /api/analyser`. |
| **JSON** | Format texte `{"clé": valeur}` utilisé pour échanger les données. |
| **Requête / réponse** | Ce que le client envoie / ce que le serveur renvoie. |
| **Code HTTP** | 200 = OK, 422 = données invalides, 404 = route inconnue, 500 = bug serveur. |
| **Retrofit** | Bibliothèque Android qui transforme une interface Java en appels HTTP. |
| **Gson** | Bibliothèque qui convertit JSON ↔ objets Java. |
| **`@SerializedName`** | Annotation qui fait le lien entre `probabilite_spam` (JSON) et `probabiliteSpam` (Java). |
| **Call / enqueue** | Un appel réseau asynchrone : le résultat arrive dans un callback, sans bloquer l'UI. |
| **MVVM** | Modèle – Vue – ViewModel : sépare les données, l'écran et la logique d'écran. |
| **Repository** | Classe unique qui centralise l'accès aux données (réseau, cache, historique). |
| **LiveData** | Donnée observable qui prévient l'écran quand elle change, en respectant le cycle de vie. |
| **ViewModel** | Objet qui survit aux rotations d'écran et expose des `LiveData` à l'UI. |
| **TF-IDF** | Transforme un texte en vecteur de nombres ; un mot rare et présent pèse lourd. |
| **Pipeline** | Objet scikit-learn qui enchaîne TF-IDF + classifieur ; on lui donne du texte brut. |
| **Jeu d'entraînement / de test** | 80 % des SMS pour apprendre / 20 % mis de côté pour évaluer honnêtement. |
| **Précision** | Parmi les messages déclarés spam, combien le sont vraiment ? (évite de bloquer à tort) |
| **Rappel** | Parmi les vrais spams, combien sont attrapés ? (évite de laisser passer une arnaque) |
| **F1** | Moyenne harmonique de précision et rappel : un seul chiffre pour comparer. |
| **Matrice de confusion** | Tableau 2×2 : vrais négatifs, faux positifs, faux négatifs, vrais positifs. |
| **Faux positif (FP)** | Message légitime classé spam → l'utilisateur est faussement alerté. |
| **Faux négatif (FN)** | Arnaque classée normale → l'arnaque passe. |

### 2.5 La carte des fichiers et qui les possède

```
SpamGuard/
├── GUIDE.md                  ← ce fichier (socle, non demandé par le sujet)
├── README.md                 ← mode d'emploi + résultats (livrable)
├── Reponse-Evina-ITT3IR.md               ← questions de cours (livrable, étape 7)
├── requirements.txt          ← dépendances Python (A, étape 0)
├── .gitignore                ← A, étape 0
├── ml/
│   ├── data/SMSSpamCollection   ← dataset (A, étape 0)
│   ├── modele/spam_model.joblib ← généré (A, étape 1)
│   ├── modele/metrics.json      ← généré (A, étape 1)
│   └── train.py                 ← A, étape 1
├── api/
│   └── main.py                  ← A, étape 2
├── android/                     ← projet Android Studio (B pour le réseau, A pour l'historique)
│   └── app/src/main/
│       ├── java/com/supptic/spamguard/
│       │   ├── model/      RequeteAnalyse, ReponseAnalyse, InfosModele, Analyse
│       │   ├── network/    ApiService, RetrofitClient
│       │   ├── data/       Resultat, Rappel, AnalyseRepository
│       │   ├── viewmodel/  AnalyseViewModel
│       │   └── ui/         MainActivity, HistoriqueActivity, AnalyseAdapter, ModeleActivity
│       └── res/            layouts, drawables, values, menu, xml
└── captures/                 ← 4 captures d'écran (étape 7)
```

> **NOTE PROF** — Le sujet impose cette arborescence. Ne créez pas de dossiers « maison » : le
> correcteur doit retrouver `ml/`, `api/`, `android/` à la racine.

---

## 3. La fiche projet à recopier

Le professeur distribue une fiche « à compléter par chaque groupe ». Voici une version **entièrement
rédigée**, cohérente avec le sujet. Recopiez-la dans le document fourni (ou dans un
`FICHE_PROJET.md` si le professeur accepte le Markdown), en remplaçant les noms.

> **Groupe et membres :** Groupe [n°] — [Prénom NOM] (étudiant A, chef de dépôt) et [Prénom NOM] (étudiant B)
>
> **Nom du projet :** SpamGuard
>
> **Problématique et utilisateurs cibles :** Les SMS frauduleux (faux gains, faux agents Mobile
> Money, hameçonnage) sont très répandus et difficiles à reconnaître, en particulier pour les
> personnes peu familières avec le numérique. Public cible : grand public camerounais, étudiants,
> parents et petits commerçants, qui reçoivent ces messages sur un téléphone Android.
>
> **Objectif général :** Fournir une application Android simple qui indique en une seconde si un SMS
> est probablement une arnaque, avec un niveau de confiance, un conseil de sécurité et un historique
> des analyses, en s'appuyant sur un modèle de classification de texte entraîné localement.
>
> **Fonctionnalités essentielles (MVP) :**
> 1. Saisir ou coller un SMS (et bouton « Coller »).
> 2. Analyser le message via l'API et afficher un verdict coloré + confiance + conseil.
> 3. Proposer deux exemples (arnaque / message normal) pour tester sans taper.
> 4. Consulter l'historique des analyses de la session et le vider.
> 5. Consulter les performances du modèle (exactitude, précision, rappel, F1) et la source des données.
>
> **Modèle d'IA, fournisseur et tâche :** Aucun fournisseur cloud, aucune clé API. Modèle entraîné
> par le binôme avec scikit-learn : vectorisation TF-IDF (1-2 grammes) + classifieur
> (Naive Bayes ou régression logistique), tâche de **classification binaire de texte**
> (`ham` / `spam`). Le meilleur des deux modèles, choisi sur le F1 de la classe spam, est sauvegardé
> avec joblib. Solution de repli : si l'API est indisponible, l'application affiche une erreur claire
> et un bouton « Réessayer » (aucune donnée n'est inventée).
>
> **Entrées et sorties attendues :**
> - Entrée : un texte de 1 à 1000 caractères (SMS collé ou saisi).
> - Sortie : `{"spam": bool, "label": "spam"|"ham", "probabilite_spam": 0.0–1.0}`.
> - Sortie affichée : verdict, confiance en %, conseil, ligne d'historique.
>
> **Mode d'intégration (API, serveur propre ou local) :** Serveur propre **FastAPI** exécuté
> localement (uvicorn), exposé en HTTP sur le réseau local ; consommation par l'application Android
> avec **Retrofit**. Le modèle est chargé en mémoire une seule fois au démarrage du serveur.
>
> **Licence, accès, quotas, coût et limites :** Dataset SMS Spam Collection sous licence **CC BY 4.0**
> (citation obligatoire). Code du projet sous licence MIT. Aucun quota, aucun coût, aucune clé.
> Limites : modèle entraîné sur des SMS **anglais** (mauvaise couverture du français), messages très
> courts ou sans mots-clés difficiles, dépendance à la disponibilité du serveur local, historique
> perdu à la fermeture de l'application dans le MVP (corrigé en bonus si le temps le permet).
>
> **Architecture et stockage :** Android en **MVVM** (Activity → ViewModel → Repository → Retrofit) ;
> backend FastAPI ; modèle persisté sur disque (`spam_model.joblib` + `metrics.json`) ; historique en
> mémoire dans un `LiveData` du Repository (singleton) ; dataset versionné dans Git. Évolution
> prévue : SQLite pour un historique persistant.
>
> **Scénarios de test et métriques :** Séparation 80/20 stratifiée ; métriques sur le jeu de test :
> exactitude, précision spam, rappel spam, F1 spam, matrice de confusion ; objectif F1 ≥ 0,90.
> 6 tests d'API (dont 2 cas d'erreur 422) ; 15 tests fonctionnels Android (voir GUIDE §13) ;
> vérification que les chiffres affichés dans l'app sont identiques à `metrics.json`.
>
> **Répartition du travail entre membres :**
> - **A :** dépôt, environnement Python, dataset, entraînement/évaluation, API FastAPI, écran
>   historique, release.
> - **B :** couche réseau Android (Retrofit/Repository/ViewModel), écran d'analyse, écran « À propos
>   du modèle », relecture de l'API.
> - **Commun :** relecture croisée des PR, résolution des conflits de l'étape 6, README, captures,
>   répétition de la démonstration.
>
> **Lien du dépôt Git :** https://github.com/Evijo30-max/SpamGuard
>
> **Livrables et critères de réussite :** dépôt avec historique de commits par membre, branches et
> PR relues, issues ; code ML + API + Android ; dataset et scripts ; tableau des résultats ;
> 4 captures ; `Reponse-Evina-ITT3IR.md` ; README d'installation ; APK dans une release `v1.0`. Réussite si :
> l'app analyse un SMS de bout en bout sur émulateur, les 3 écrans fonctionnent, les métriques sont
> affichées, l'API gère les erreurs 422, et le dépôt démontre le travail des deux membres.

> **ASTUCE** — Cette fiche est aussi votre **cahier des charges**. Si vous êtes perdus en cours de
> route, relisez la ligne « Fonctionnalités essentielles » : tout ce qui n'y est pas est un bonus,
> pas une obligation.

---

## 4. Préparer les deux ordinateurs

### 4.1 Matériel et logiciels

| Outil | Version conseillée | Vérification |
|---|---|---|
| Python | 3.11 à 3.13 | `python --version` |
| Git | 2.40+ | `git --version` |
| GitHub CLI (optionnel) | 2.x | `gh --version` |
| Android Studio | récente (2024.x ou 2025.x) | menu Help → About |
| JDK | fourni avec Android Studio (17 ou 21) | dans les réglages Gradle |
| Éditeur Python | VS Code (ou Jupyter) | — |
| Navigateur | Chrome/Edge/Firefox | — |

Espace disque : prévoyez **10 Go** (SDK Android + émulateur). RAM : **8 Go** minimum, 16 Go confortable.

### 4.2 Vérifications en une commande (Windows PowerShell)

```powershell
python --version
git --version
```

Si `python` ouvre le Microsoft Store au lieu d'afficher une version, Python n'est pas installé :
installez-le depuis python.org en cochant **« Add python.exe to PATH »**.

### 4.3 Configurer Git (une seule fois par ordinateur, pour A ET B)

```bash
git config --global user.name "Prénom Nom"
git config --global user.email "adresse-utilisée-sur-github@exemple.com"
git config --global init.defaultBranch main
```

> **PIÈGE** — L'e-mail doit être **celui du compte GitHub**. Sinon vos commits n'apparaissent pas
> sur votre profil et le professeur ne peut pas mesurer votre contribution. Vérifiez avec
> `git config --global user.email`.

Sous Windows, activez les chemins longs (les projets Android en ont besoin) :

```powershell
git config --system core.longpaths true
```

### 4.4 Autoriser les scripts PowerShell (Windows)

Au premier `activate` du venv, PowerShell peut refuser :

```
impossible de charger le fichier ...\Activate.ps1 car l'exécution de scripts est désactivée
```

Solution (une seule fois) :

```powershell
Set-ExecutionPolicy -Scope CurrentUser -ExecutionPolicy RemoteSigned
```

Répondez `O` (ou `Y`). Alternative : utilisez `cmd.exe` et `.venv\Scripts\activate.bat`.

### 4.5 Android Studio : premier lancement

1. Installez Android Studio, lancez-le, acceptez les composants par défaut.
2. **SDK Manager** (icône en haut à droite ou `Tools → SDK Manager`) : installez au minimum
   **Android 14 (API 34)** ou **Android 15 (API 35)** et les **Build-Tools** associés.
3. **Device Manager** : créez un émulateur (Pixel 6, API 34, image `x86_64`).
4. Si l'émulateur refuse de démarrer : activez la **virtualisation** dans le BIOS (VT-x / AMD-V) et,
   sous Windows, installez la fonction « Plateforme d'hyperviseur Windows » ou WHPX.

> **PIÈGE** — Un projet Android ne s'ouvre **jamais** depuis la racine du dépôt. Il s'ouvre depuis
> le dossier `android/` (celui qui contient `settings.gradle.kts`). Ouvrir la racine fait croire à
> Android Studio qu'il n'y a pas de projet Gradle.

### 4.6 Téléphone réel (optionnel, mais très impressionnant en démo)

1. Sur le téléphone : Paramètres → À propos → numéro de build (7 taps) → options développeur.
2. Activez le **débogage USB**, branchez le câble, autorisez l'ordinateur.
3. Le téléphone et le PC doivent être sur le **même Wi-Fi**.
4. Il faudra remplacer `10.0.2.2` par l'IP locale du PC dans `RetrofitClient` (voir §8.8).

---

## 5. Étape 0 — Dépôt, binôme, environnement, dataset

**Qui :** A (B rejoint à la fin). **Durée :** 20–30 min. **Branche :** `main` puis `develop`.

### 5.1 Ce qui est déjà fait dans votre dépôt

Le dépôt `https://github.com/Evijo30-max/SpamGuard` a été créé et relié au dossier local
`C:\Users\Poupou\SpamGuard`. Vous n'avez donc **pas** à refaire `git init` ni `git remote add`. Pour
mémoire, voici ce que cela représente :

```bash
git init -b main
git remote add origin https://github.com/Evijo30-max/SpamGuard.git
```

Pour vérifier à tout moment :

```bash
git remote -v
# origin  https://github.com/Evijo30-max/SpamGuard.git (fetch)
# origin  https://github.com/Evijo30-max/SpamGuard.git (push)
```

### 5.2 Le modèle de branches (à comprendre avant de continuer)

```
main      ●────────────●──────────────────────────●  (stable, = ce qu'on rend)
           \          /                          /
develop     ●──●──●──●──●──●──●──●──●──●──●────●    (intégration)
               \    /     \    /     \    /
feature/...     ●──●       ●──●       ●──●          (une branche par étape)
```

- **`main`** : uniquement du code qui marche. On n'y touche qu'aux releases.
- **`develop`** : la branche par défaut ; on y fusionne les fonctionnalités terminées.
- **`feature/xxx`** : une branche par étape, créée depuis `develop`, fusionnée dans `develop` par
  Pull Request.

> **NOTE PROF** — Le sujet demande explicitement `develop` comme branche par défaut et une branche
> par fonctionnalité. C'est évalué.

### 5.3 Les fichiers de la racine

**`.gitignore`** (à créer tel quel) :

```gitignore
# Python
.venv/
__pycache__/
*.pyc
.ipynb_checkpoints/

# IDE et système
.idea/
.vscode/
.DS_Store
Thumbs.db

# Android / Gradle
android/.gradle/
android/build/
android/app/build/
android/local.properties
android/.cxx/
*.apk
*.aab
*.keystore
*.jks

# Divers
*.log
```

> **PIÈGE** — Ne versionnez **jamais** `.venv/` (des milliers de fichiers, des chemins absolus) ni
> `local.properties` (contient le chemin du SDK de votre machine). En revanche, le dataset
> (`ml/data/SMSSpamCollection`, < 500 Ko, licence CC BY) **doit** être versionné : ainsi B a
> exactement les mêmes données.

**`requirements.txt`** (à créer tel quel) :

```txt
pandas>=2.0
scikit-learn>=1.4
joblib>=1.3
fastapi>=0.110
uvicorn[standard]>=0.29
```

> **ASTUCE** — Ces versions minimales laissent pip choisir des versions compatibles avec votre
> Python. Si vous avez Python 3.13 et un souci de compilation, créez le venv avec Python 3.12.

### 5.4 Créer l'environnement Python

Depuis la racine du dépôt :

```powershell
python -m venv .venv

# Activer (Windows PowerShell)
.venv\Scripts\activate

# Windows cmd
.venv\Scripts\activate.bat

# Linux / macOS
source .venv/bin/activate
```

Le prompt doit maintenant commencer par `(.venv)`. Puis :

```powershell
python -m pip install --upgrade pip
pip install -r requirements.txt
python -c "import sklearn, fastapi, pandas, joblib; print('OK')"
```

> **TEST** — La dernière commande affiche `OK`. Si elle affiche `ModuleNotFoundError`, le venv n'est
> pas activé ou l'installation a échoué : relisez le message d'erreur, il est explicite.

> **PIÈGE** — Il faut **réactiver** le venv à chaque nouveau terminal. Si `pip install` installe
> dans le Python global, c'est que vous avez oublié l'activation.

### 5.5 Le dataset SMS Spam Collection

**Source officielle :** UCI Machine Learning Repository, *SMS Spam Collection*
(Almeida & Hidalgo, 2011), licence **CC BY 4.0**.
Page : `https://doi.org/10.24432/C5CC84` — le professeur fournit normalement l'archive.

Contenu : **5 574 SMS réels en anglais**, étiquetés `ham` (normal) ou `spam`. Format : un fichier
texte `SMSSpamCollection`, **sans extension**, une ligne = un label + une **tabulation** + le message.

Procédure :

1. Téléchargez / dézippez l'archive fournie par l'enseignant.
2. Copiez le fichier `SMSSpamCollection` dans `ml/data/`.
3. Vérifiez avec Python :

```powershell
python -c "from pathlib import Path; p=Path('ml/data/SMSSpamCollection'); print(p.exists(), p.stat().st_size, 'octets'); print(sum(1 for _ in p.open(encoding='utf-8', errors='replace')), 'lignes')"
```

Attendu : `True`, environ 470 Ko, **5574 lignes**.

> **PIÈGE** — Le fichier ne doit **pas** s'appeler `SMSSpamCollection.txt` : le script cherche
> exactement `SMSSpamCollection`. Si Windows ajoute `.txt`, renommez en désactivant l'extension
> masquée (Explorateur → Affichage → Extensions de fichiers).

> **PIÈGE** — Si Python lève `UnicodeDecodeError`, le fichier est en `latin-1`. Dans `train.py`,
> remplacez `encoding="utf-8"` par `encoding="latin-1"`. Les deux fonctionnent ; gardez la même
> valeur partout.

### 5.6 Créer le projet Android

1. Android Studio → **New Project** → onglet **Views** → **Empty Views Activity** → Next.
2. Renseignez **exactement** :
   - **Name** : `SpamGuard`
   - **Package name** : `com.supptic.spamguard`
   - **Save location** : `C:\Users\Poupou\SpamGuard\android`
   - **Language** : `Java`
   - **Minimum SDK** : `API 24 ("Nougat")`
   - **Build configuration language** : `Kotlin DSL (build.gradle.kts)` (comme dans le sujet)
3. Finish, puis attendez la fin du **Gradle Sync** (barre de progression en bas).

> **PIÈGE** — Dans le champ « Save location », Android Studio crée le dossier final tel quel. Si vous
> mettez `...\SpamGuard`, vous obtiendrez `SpamGuard/app/...` au lieu de `SpamGuard/android/app/...`.
> Vérifiez que le chemin se termine bien par `\android`.

> **PIÈGE** — Si la version d'Android Studio ne propose plus « Empty Views Activity », choisissez
> **No Activity** puis ajoutez une classe `MainActivity` manuellement, ou « Empty Activity » en
> Java. L'important est : Java, package `com.supptic.spamguard`, minSdk 24.

4. Dans le volet `Project`, clic droit sur `com.supptic.spamguard` → **New → Package** : créez
   `model`, `network`, `data`, `viewmodel`, `ui`.
5. Glissez `MainActivity` dans `ui` (clic droit → **Refactor → Move**, ou drag & drop) et corrigez
   l'import du `R` si Android Studio le propose. Vérifiez que le `AndroidManifest.xml` pointe vers
   `.ui.MainActivity`.

> **TEST** — Lancez l'émulateur et cliquez sur **Run** : l'écran « Hello World » s'affiche. Si ce
> n'est pas le cas, réglez ce problème **maintenant** (voir §14) : tout le reste en dépend.

### 5.7 Premier commit et création de `develop`

Votre dépôt étant déjà initialisé, `develop` existe déjà : vérifiez simplement que vous êtes dessus
(`git branch`), puis ajoutez le projet Android, commitez et poussez :

```bash
git add .
git commit -m "chore: structure du projet, guide, dataset SMS Spam Collection, squelette Android"
git push
```

Si vous partiez d'un dépôt vide, la procédure complète serait :

```bash
git add .
git commit -m "chore: structure du projet, guide, dataset SMS Spam Collection, squelette Android"
git push -u origin main

git checkout -b develop
git push -u origin develop
```

### 5.8 Inviter B et mettre `develop` par défaut (A)

> **État de votre dépôt** — `develop` est déjà la branche par défaut. Il vous reste surtout à
> **inviter B** comme collaborateur.

**Inviter B :**

1. GitHub → dépôt → **Settings** → **Collaborators** (rubrique *Access*).
2. **Add people** → saisir le nom d'utilisateur GitHub de B → **Add … to this repository**.
3. B reçoit un e-mail / une notification : **View invitation** → **Accept invitation**.

**Mettre `develop` par défaut :**

1. **Settings** → **General** → section **Default branch**.
2. Icône ⇄ à droite de `main` → choisir `develop` → **Update** → confirmer
   *I understand, update the default branch*.

Ainsi, un `git clone` récupère directement `develop` et chaque PR vise `develop`.

> **NOTE PROF** — Le sujet demande cette manipulation. Faites-la réellement, pas seulement dans le
> README : le correcteur peut la voir dans les réglages du dépôt.

### 5.9 B récupère le projet

```bash
git config --global user.name "Prénom Nom"
git config --global user.email "email-github@exemple.com"

git clone https://github.com/Evijo30-max/SpamGuard.git
cd SpamGuard
git branch          # doit afficher : * develop
```

Si `git branch` affiche `main` : `git checkout develop`.

Puis, **dans son propre dossier** (le `.venv` n'est pas versionné) :

```powershell
python -m venv .venv
.venv\Scripts\activate
pip install -r requirements.txt
python -c "import sklearn, fastapi, pandas; print('OK')"
```

> **TEST** — B voit `GUIDE.md`, `requirements.txt`, `ml/data/SMSSpamCollection` et le dossier
> `android/`. Il peut lancer Android Studio sur `android/`.

### 5.10 Créer les issues (A, 5 min)

Les issues servent à répartir les tâches et sont explicitement évaluées. Créez-en une par étape,
avec un titre clair et l'assignation :

| # | Titre | Assigné |
|---|---|---|
| 1 | Étape 1 — Entraîner et évaluer le modèle | A |
| 2 | Étape 2 — API FastAPI et tests Swagger | A |
| 3 | Étape 3 — Couche réseau Android (Retrofit/MVVM) | B |
| 4 | Étape 4 — Écran d'analyse | B |
| 5 | Étape 5 — Écran historique | A |
| 6 | Étape 6 — Écran À propos du modèle + conflits | B |
| 7 | Étape 7 — Release v1.0, README, APK | A+B |

Sur GitHub : onglet **Issues** → **New issue**. Astuce : dans la PR, écrivez `Closes #3` pour fermer
automatiquement l'issue au merge.

> **TEST DE SORTIE ÉTAPE 0** — A et B clonent le même dépôt, activent chacun leur venv, obtiennent
> `OK`, et voient le dataset. `develop` est la branche par défaut. B a accepté l'invitation.

---

## 6. Étape 1 — Le modèle de Machine Learning

**Qui :** A. **Durée :** 45 min. **Branche :** `feature/ml-training`.

```bash
git checkout develop
git pull
git checkout -b feature/ml-training
```

### 6.1 Les six notions à comprendre avant de coder

| Notion | En une phrase | Pourquoi ça compte ici |
|---|---|---|
| **TF-IDF** | Transforme chaque SMS en un vecteur de nombres : un mot pèse lourd s'il est fréquent dans ce SMS mais rare dans l'ensemble des SMS (« FREE », « claim », « prize »…). | C'est ce qui rend le texte exploitable par un algorithme. |
| **Classifieur** | Apprend, à partir de ces vecteurs, la frontière entre `ham` et `spam`. On en compare deux : Naive Bayes et régression logistique. | On ne choisit pas « au feeling » : on mesure. |
| **Pipeline** | Enchaîne TF-IDF + classifieur dans un seul objet : on lui donne du texte brut, il rend un verdict. | C'est cet objet unique qu'on sauvegarde et qu'on recharge dans l'API. |
| **Jeu de test** | 20 % des SMS mis de côté et jamais vus pendant l'entraînement. | Mesure honnête : sinon le modèle « connaît » les réponses. |
| **Précision (spam)** | Parmi les SMS que le modèle dit « spam », combien le sont vraiment ? Faible = on bloque des messages légitimes. | Protège l'utilisateur contre les fausses alertes. |
| **Rappel (spam)** | Parmi les vrais spams, combien le modèle en attrape-t-il ? Faible = des arnaques passent. | C'est la métrique critique d'un filtre anti-arnaque. |
| **F1** | Moyenne harmonique de la précision et du rappel : un seul chiffre pour comparer les modèles. | Sert à choisir automatiquement le meilleur modèle. |

### 6.2 Le script complet : `ml/train.py`

Créez le dossier `ml/modele` (il sera rempli par le script) et le fichier `ml/data/SMSSpamCollection`
(étape 0). Puis créez `ml/train.py` avec **exactement** ce contenu :

```python
"""Entraîne le détecteur de SMS spam et sauvegarde le meilleur modèle."""
import csv
import json
from datetime import datetime
from pathlib import Path

import joblib
import pandas as pd
from sklearn.feature_extraction.text import TfidfVectorizer
from sklearn.linear_model import LogisticRegression
from sklearn.metrics import (accuracy_score, classification_report, confusion_matrix,
                             f1_score, precision_score, recall_score)
from sklearn.model_selection import train_test_split
from sklearn.naive_bayes import MultinomialNB
from sklearn.pipeline import Pipeline

DOSSIER = Path(__file__).resolve().parent
FICHIER_DATA = DOSSIER / "data" / "SMSSpamCollection"
DOSSIER_MODELE = DOSSIER / "modele"

# ---------------------------------------------------------------
# 1. Charger et explorer
# ---------------------------------------------------------------
df = pd.read_csv(FICHIER_DATA, sep="\t", header=None, names=["label", "texte"],
                 quoting=csv.QUOTE_NONE, encoding="utf-8")

print(f"{len(df)} messages chargés")
print(df["label"].value_counts(normalize=True).round(3))
print(df.sample(5, random_state=1).to_string())

# ---------------------------------------------------------------
# 2. Séparer entraînement (80 %) / test (20 %)
#    stratify : même proportion de spams dans les deux parties
# ---------------------------------------------------------------
X_train, X_test, y_train, y_test = train_test_split(
    df["texte"], df["label"], test_size=0.2, random_state=42, stratify=df["label"])

# ---------------------------------------------------------------
# 3. Deux modèles candidats (même TF-IDF, classifieur différent)
# ---------------------------------------------------------------
candidats = {
    "Naive Bayes": Pipeline([
        ("tfidf", TfidfVectorizer(lowercase=True, ngram_range=(1, 2), min_df=2)),
        ("clf", MultinomialNB(alpha=0.1)),
    ]),
    "Régression logistique": Pipeline([
        ("tfidf", TfidfVectorizer(lowercase=True, ngram_range=(1, 2), min_df=2)),
        ("clf", LogisticRegression(max_iter=1000, class_weight="balanced")),
    ]),
}

resultats = {}
for nom, modele in candidats.items():
    modele.fit(X_train, y_train)
    y_pred = modele.predict(X_test)
    resultats[nom] = (modele, y_pred, f1_score(y_test, y_pred, pos_label="spam"))

    print(f"\n===== {nom} =====")
    print(classification_report(y_test, y_pred, digits=3))
    print("Matrice de confusion (lignes = réalité, colonnes = prédiction) [ham, spam] :")
    print(confusion_matrix(y_test, y_pred, labels=["ham", "spam"]))

# ---------------------------------------------------------------
# 4. Garder le modèle qui a le meilleur F1 sur la classe spam
# ---------------------------------------------------------------
meilleur_nom = max(resultats, key=lambda n: resultats[n][2])
meilleur, y_pred, _ = resultats[meilleur_nom]
print(f"\n>>> Modèle retenu : {meilleur_nom}")

# ---------------------------------------------------------------
# 5. Sauvegarder le modèle et ses métriques
# ---------------------------------------------------------------
DOSSIER_MODELE.mkdir(exist_ok=True)
joblib.dump(meilleur, DOSSIER_MODELE / "spam_model.joblib")

metriques = {
    "algorithme": meilleur_nom,
    "exactitude": round(float(accuracy_score(y_test, y_pred)), 4),
    "precision_spam": round(float(precision_score(y_test, y_pred, pos_label="spam")), 4),
    "rappel_spam": round(float(recall_score(y_test, y_pred, pos_label="spam")), 4),
    "f1_spam": round(float(f1_score(y_test, y_pred, pos_label="spam")), 4),
    "nb_entrainement": len(X_train),
    "nb_test": len(X_test),
    "date_entrainement": datetime.now().strftime("%Y-%m-%d %H:%M"),
}
(DOSSIER_MODELE / "metrics.json").write_text(
    json.dumps(metriques, ensure_ascii=False, indent=2), encoding="utf-8")
print(json.dumps(metriques, ensure_ascii=False, indent=2))

# ---------------------------------------------------------------
# 6. Essai sur des messages jamais vus
# ---------------------------------------------------------------
index_spam = list(meilleur.classes_).index("spam")
exemples = [
    "WINNER!! You have won a 1000 cash prize. Call 09061701461 now to claim.",
    "Hey, are we still meeting at the library at 5pm?",
    "URGENT: your account is blocked. Send your PIN to unlock it.",
    "Can you buy some bread on your way home please",
]
print("\nP(spam)  Message")
for texte in exemples:
    p_spam = meilleur.predict_proba([texte])[0][index_spam]
    print(f"{p_spam:6.1%}  {texte}")
```

### 6.3 Lancer l'entraînement

Depuis la **racine** du dépôt, venv activé :

```powershell
python ml/train.py
```

Durée : quelques secondes à une minute.

### 6.4 Lire la sortie (et savoir quoi noter)

1. **`5574 messages chargés`**, dont environ **13 % de spams** : le dataset est **déséquilibré**.
   Retenez ce chiffre, il sert à la question 1.
2. Deux blocs `===== Naive Bayes =====` et `===== Régression logistique =====`. Dans chaque
   `classification_report`, repérez la ligne `spam` et comparez `precision`, `recall`, `f1-score`.
3. La matrice de confusion se lit ainsi :

```
                 prédit ham    prédit spam
vrai ham      [     VN            FP     ]   FP = message légitime bloqué à tort
vrai spam     [     FN            VP     ]   FN = arnaque qui passe
```

4. Le script écrit **`ml/modele/spam_model.joblib`** (quelques Mo au maximum) et
   **`ml/modele/metrics.json`**.
5. Les 4 messages d'essai : les deux arnaques doivent avoir une probabilité de spam **nettement plus
   haute** que les deux messages normaux.

Exemple de `metrics.json` (vos valeurs seront proches, pas forcément identiques) :

```json
{
  "algorithme": "Régression logistique",
  "exactitude": 0.9857,
  "precision_spam": 0.9773,
  "rappel_spam": 0.9128,
  "f1_spam": 0.944,
  "nb_entrainement": 4459,
  "nb_test": 1115,
  "date_entrainement": "2026-12-02 10:30"
}
```

> **TEST** — Les deux fichiers existent, `metrics.json` contient 8 clés, et le F1 spam est
> supérieur à 0,90. Les deux arnaques d'exemple dépassent 80 % de probabilité de spam.

> **PIÈGE — `FileNotFoundError: .../ml/data/SMSSpamCollection`**
> Le fichier est mal nommé ou mal placé. Il doit être exactement `ml/data/SMSSpamCollection`
> (sans `.txt`). Testez : `Test-Path ml/data/SMSSpamCollection` → `True`.

> **PIÈGE — `UnicodeDecodeError: 'utf-8' codec can't decode byte ...`**
> Remplacez `encoding="utf-8"` par `encoding="latin-1"` dans `read_csv`. C'est le seul endroit à
> changer.

> **PIÈGE — `TypeError: ... pos_label='spam' ...`**
> Les labels ne sont pas exactement `ham`/`spam` (majuscules, espaces, colonne décalée). Affichez
> `df["label"].unique()` et `df.head()` pour vérifier le parsing.

> **PIÈGE — `InconsistentVersionWarning` au chargement de joblib**
> Le modèle a été entraîné avec une autre version de scikit-learn. Réentraînez avec le venv courant,
> ou installez la même version que celle utilisée pour l'entraînement dans les deux venvs.

> **PIÈGE — `ValueError: With n_samples=0 ...`**
> Le fichier a un en-tête (`label`, `texte`) ou un mauvais séparateur : vérifiez les premières
> lignes avec un éditeur. Le vrai fichier n'a **pas** d'en-tête.

### 6.5 Les deux questions de cours (à recopier dans `Reponse-Evina-ITT3IR.md` plus tard)

1. Un modèle qui répond toujours `ham` aurait quelle exactitude sur ce dataset ? Pourquoi
   l'exactitude seule est-elle trompeuse ?
2. Pour un filtre anti-arnaque, quelle erreur est la plus grave : un faux positif ou un faux
   négatif ? Quelle métrique surveiller en priorité ?

Les réponses rédigées sont au **§15**. Ne les copiez pas sans les avoir comprises : le professeur
peut vous interroger à l'oral.

### 6.6 Commit, push, Pull Request

```bash
git add ml/
git status              # vérifiez que .venv et __pycache__ ne sont PAS listés
git commit -m "feat(ml): entraînement TF-IDF + classifieur, évaluation et sauvegarde du modèle"
git push -u origin feature/ml-training
```

Sur GitHub : **Compare & pull request** → base `develop` ← compare `feature/ml-training`.
Décrivez ce que vous avez fait et **collez les métriques obtenues**. Demandez la relecture à B.

B relit : il vérifie que `metrics.json` est présent, que les chiffres sont cohérents (F1 > 0,90),
et il lance éventuellement `python ml/train.py` chez lui pour confirmer. Puis **Merge pull request**
(et **Delete branch**).

---

## 7. Étape 2 — L'API FastAPI

**Qui :** A. **Durée :** 30 min. **Branche :** `feature/api`.

```bash
git checkout develop
git pull
git checkout -b feature/api
```

### 7.1 Le contrat d'API (à respecter à la lettre)

| Méthode | URL | Corps envoyé | Réponse |
|---|---|---|---|
| GET | `/api/sante` | — | 200 + `{"statut": "ok"}` |
| GET | `/api/modele` | — | 200 + les métriques du modèle |
| POST | `/api/analyser` | `{"texte": "..."}` (1 à 1000 caractères) | 200 + verdict, ou 422 + message |

`GET /api/modele` renvoie exactement le contenu de `metrics.json` :

```json
{
  "algorithme": "Régression logistique",
  "exactitude": 0.98,
  "precision_spam": 0.97,
  "rappel_spam": 0.90,
  "f1_spam": 0.93,
  "nb_entrainement": 4459,
  "nb_test": 1115,
  "date_entrainement": "2026-11-12 10:30"
}
```

> **NOTE PROF** — Ce contrat est la référence commune entre A et B. B peut coder l'application
> Android **avant** que l'API existe : il code « contre le contrat ». C'est le principe du travail
> en parallèle.

### 7.2 Le serveur complet : `api/main.py`

```python
import json
from pathlib import Path
from typing import Annotated

import joblib
from fastapi import FastAPI, Request
from fastapi.exceptions import RequestValidationError
from fastapi.responses import JSONResponse
from pydantic import BaseModel, StringConstraints

# ---------------------------------------------------------------
# Chargement du modèle UNE seule fois, au démarrage du serveur
# ---------------------------------------------------------------
DOSSIER_MODELE = Path(__file__).resolve().parent.parent / "ml" / "modele"
modele = joblib.load(DOSSIER_MODELE / "spam_model.joblib")
metriques = json.loads((DOSSIER_MODELE / "metrics.json").read_text(encoding="utf-8"))
INDEX_SPAM = list(modele.classes_).index("spam")

app = FastAPI(title="SpamGuard API", version="1.0",
              description="Détection de SMS frauduleux (TP Sup'Ptic)")

# ---------------------------------------------------------------
# Format des données échangées (= le contrat d'API)
# ---------------------------------------------------------------
class RequeteAnalyse(BaseModel):
    texte: Annotated[str, StringConstraints(strip_whitespace=True, min_length=1,
                                            max_length=1000)]

class ReponseAnalyse(BaseModel):
    spam: bool
    label: str
    probabilite_spam: float

# ---------------------------------------------------------------
# Erreur 422 avec un message lisible
# ---------------------------------------------------------------
@app.exception_handler(RequestValidationError)
async def erreur_validation(request: Request, exc: RequestValidationError):
    return JSONResponse(
        status_code=422,
        content={"status": 422,
                 "message": "Le texte doit contenir entre 1 et 1000 caractères."})

# ---------------------------------------------------------------
# Routes
# ---------------------------------------------------------------
@app.get("/api/sante")
def sante():
    return {"statut": "ok"}

@app.get("/api/modele")
def infos_modele():
    return metriques

@app.post("/api/analyser", response_model=ReponseAnalyse)
def analyser(requete: RequeteAnalyse):
    p_spam = float(modele.predict_proba([requete.texte])[0][INDEX_SPAM])
    est_spam = p_spam >= 0.5
    return ReponseAnalyse(
        spam=est_spam,
        label="spam" if est_spam else "ham",
        probabilite_spam=round(p_spam, 4),
    )
```

### 7.3 Ce que fait chaque bloc (pour la soutenance)

- **Chargement au démarrage** : le modèle est lu **une seule fois**, pas à chaque requête. C'est ce
  qui rend la réponse quasi instantanée. `DOSSIER_MODELE` remonte de `api/` vers la racine puis
  `ml/modele` : ne déplacez pas les fichiers.
- **`INDEX_SPAM`** : `predict_proba` renvoie les probabilités dans l'ordre `modele.classes_`, qui
  peut être `['ham', 'spam']` **ou** `['spam', 'ham']`. On cherche donc l'indice réel de `spam` au
  lieu de supposer que c'est 1. C'est un piège classique.
- **`RequeteAnalyse`** : Pydantic valide le JSON. `strip_whitespace=True` transforme `"   "` en
  `""`, ce qui déclenche `min_length=1` → 422. C'est exactement le test n°5 du sujet.
- **Gestionnaire 422** : sans lui, FastAPI renvoie un JSON technique illisible. Ici, le client reçoit
  un `message` clair, que l'app Android sait afficher.
- **`response_model`** : garantit que la réponse contient exactement `spam`, `label`,
  `probabilite_spam` — rien de plus, rien de moins.

### 7.4 Lancer le serveur

```powershell
cd api
uvicorn main:app --reload --host 0.0.0.0 --port 8000
```

- `--reload` : redémarre à chaque modification du code.
- `--host 0.0.0.0` : rend l'API joignable depuis l'émulateur **et** depuis un téléphone du réseau local.
- Sous Windows, **acceptez** la demande du pare-feu (réseaux privés).

Attendu :

```
INFO:     Uvicorn running on http://0.0.0.0:8000 (Press CTRL+C to quit)
INFO:     Application startup complete.
```

> **PIÈGE — `ModuleNotFoundError: No module named 'joblib'`**
> Le venv n'est pas activé, ou vous êtes dans le mauvais dossier. `cd` vers la racine, activez
> `.venv\Scripts\activate`, puis `cd api`.

> **PIÈGE — `FileNotFoundError: .../ml/modele/spam_model.joblib`**
> Vous n'avez pas lancé `python ml/train.py`, ou vous avez déplacé le dossier `ml/`. Le chemin est
> calculé relativement à `api/main.py`.

> **PIÈGE — `[Errno 10048] error while attempting to bind on address ('0.0.0.0', 8000)`**
> Le port 8000 est déjà pris (souvent par un ancien uvicorn oublié).
> `netstat -ano | findstr :8000` → `taskkill /PID <pid> /F`, ou changez de port (`--port 8001`) et
> adaptez `BASE_URL`.

> **ASTUCE** — Laissez ce terminal ouvert pendant **toute** la partie Android. Si vous le fermez,
> l'application affichera « Serveur injoignable ».

### 7.5 Tester dans Swagger (le plus simple)

Ouvrez `http://localhost:8000/docs`. Pour chaque route : cliquer → **Try it out** → **Execute**.

| # | Requête | Corps | Attendu |
|---|---|---|---|
| 1 | GET `/api/sante` | — | 200, `{"statut": "ok"}` |
| 2 | GET `/api/modele` | — | 200, le contenu de `metrics.json` |
| 3 | POST `/api/analyser` | `{"texte": "Congratulations! You won a free iPhone. Click here to claim"}` | 200, `spam: true` |
| 4 | POST `/api/analyser` | `{"texte": "I'll call you when I get home"}` | 200, `spam: false` |
| 5 | POST `/api/analyser` | `{"texte": "   "}` | 422 + message |
| 6 | POST `/api/analyser` | `{}` | 422 + message |

### 7.6 Tester en ligne de commande (Windows)

PowerShell : `curl` est un alias qui n'accepte pas les mêmes options. Utilisez `curl.exe` :

```powershell
curl.exe -i -X POST http://localhost:8000/api/analyser `
  -H "Content-Type: application/json" `
  -d '{\"texte\": \"Congratulations! You won a free iPhone. Click here to claim\"}'
```

Ou, plus lisible en PowerShell :

```powershell
$body = '{"texte":"Congratulations! You won a free iPhone. Click here to claim"}'
Invoke-RestMethod -Uri http://localhost:8000/api/analyser -Method Post `
  -ContentType "application/json; charset=utf-8" -Body $body
```

> **PIÈGE** — Sous PowerShell, les guillemets simples et l'échappement des guillemets doubles sont
> pénibles. En cas de doute, faites les tests dans **Swagger** : c'est la méthode officielle du sujet
> et elle suffit pour la démonstration.

### 7.7 Commit, push, Pull Request

```bash
git add api/
git commit -m "feat(api): FastAPI /api/analyser, /api/modele, /api/sante"
git push -u origin feature/api
```

PR `feature/api` → `develop`. **B relit** en lançant l'API sur sa machine et en refaisant les tests
3 et 5. Puis merge.

> **TEST DE SORTIE ÉTAPE 2** — Les 6 tests passent. L'API répond en quelques millisecondes. Le
> serveur tourne toujours.

---

## 8. Étape 3 — Android : Retrofit, Repository, ViewModel

**Qui :** B. **Durée :** 40 min. **Branche :** `feature/android-network`.

> **NOTE PROF** — B travaille **pendant** les étapes 1 et 2 de A, à partir du contrat d'API. C'est
> possible parce que le contrat est déjà connu. Ne dites pas « j'attendais que A ait fini ».

```bash
git checkout develop
git pull
git checkout -b feature/android-network
```

Structure cible dans `android/app/src/main/java/com/supptic/spamguard/` :

```
model/       RequeteAnalyse, ReponseAnalyse, InfosModele, Analyse
network/     ApiService, RetrofitClient
data/        Resultat, Rappel, AnalyseRepository
viewmodel/   AnalyseViewModel
ui/          MainActivity, HistoriqueActivity, AnalyseAdapter, ModeleActivity
```

### 8.1 Les dépendances — et le piège du catalogue de versions

Ouvrez `android/app/build.gradle.kts`. Le bloc `dependencies` doit contenir :

```kotlin
dependencies {
    implementation libs.appcompat
    implementation libs.material
    implementation libs.activity
    implementation libs.constraintlayout
    testImplementation libs.junit
    androidTestImplementation libs.ext.junit
    androidTestImplementation libs.espresso.core

    implementation 'androidx.recyclerview:recyclerview:1.4.0'
    implementation 'androidx.lifecycle:lifecycle-viewmodel:2.11.0'
    implementation 'androidx.lifecycle:lifecycle-livedata:2.11.0'
    implementation libs.retrofit
    implementation(libs.converter.gson)
    implementation libs.gson
}
```

**Le sujet écrit `libs.retrofit`, `libs.converter.gson` et `libs.gson` sans montrer où ils sont
déclarés.** Si vous ne faites que copier le bloc, Gradle échoue :
`Unresolved reference: retrofit` / `Could not find libs.retrofit`.

Ouvrez donc **`android/gradle/libs.versions.toml`** et ajoutez dans les bonnes sections :

```toml
[versions]
# ... vos versions existantes ...
retrofit = "2.11.0"
gson = "2.11.0"

[libraries]
# ... vos bibliothèques existantes ...
retrofit = { group = "com.squareup.retrofit2", name = "retrofit", version.ref = "retrofit" }
converter-gson = { group = "com.squareup.retrofit2", name = "converter-gson", version.ref = "retrofit" }
gson = { group = "com.google.code.gson", name = "gson", version.ref = "gson" }
```

Puis cliquez sur **Sync Now** (ou l'icône éléphant 🐘 en haut à droite).

> **PIÈGE — `Unresolved reference: retrofit` dans `build.gradle.kts`**
> C'est **le** blocage n°1 de ce TP. La cause est toujours la même : les entrées manquent dans
> `libs.versions.toml`. Vérifiez l'orthographe exacte : `converter-gson` (tiret) devient
> `libs.converter.gson` (point) dans le build file.

> **PIÈGE — `Could not find androidx.lifecycle:lifecycle-viewmodel:2.11.0`**
> Cette version n'existe peut-être pas dans votre dépôt Maven local. Remplacez `2.11.0` par
> `2.8.7` (ou la version proposée par Android Studio). L'important est que `viewmodel` et
> `livedata` soient présents.

> **PIÈGE — `Duplicate class` ou conflit de versions**
> Ne mélangez pas `libs.retrofit` et `'com.squareup.retrofit2:retrofit:...'` : choisissez l'un ou
> l'autre. Le sujet utilise le catalogue.

### 8.2 Le fichier `res/xml/network_security_config.xml`

Android 9+ **bloque le HTTP non chiffré** par défaut. Notre API locale est en `http://` : il faut
l'autoriser explicitement, sinon Retrofit échoue avec `CLEARTEXT communication ... not permitted`.

Clic droit sur `res` → **New → Android Resource Directory** → type `xml` → nommez le fichier
`network_security_config.xml` (dossier `res/xml/`), contenu :

```xml
<?xml version="1.0" encoding="utf-8"?>
<network-security-config>
    <domain-config cleartextTrafficPermitted="true">
        <domain includeSubdomains="false">10.0.2.2</domain>
        <!-- Téléphone réel : IP du PC sur le Wi-Fi -->
        <!-- <domain includeSubdomains="false">192.168.1.20</domain> -->
    </domain-config>
</network-security-config>
```

> **PIÈGE** — `10.0.2.2` est l'alias spécial de l'**émulateur** vers le `localhost` du PC. Depuis un
> **téléphone réel**, il faut l'IP du PC (voir §8.8) **et** l'ajouter ici.

### 8.3 Le `AndroidManifest.xml`

```xml
<manifest xmlns:android="http://schemas.android.com/apk/res/android">

    <uses-permission android:name="android.permission.INTERNET" />

    <application
        android:networkSecurityConfig="@xml/network_security_config"
        android:allowBackup="true"
        android:icon="@mipmap/ic_launcher"
        android:label="@string/app_name"
        android:roundIcon="@mipmap/ic_launcher_round"
        android:theme="@style/Theme.SpamGuard">

        <activity
            android:name=".ui.MainActivity"
            android:exported="true"
            android:windowSoftInputMode="adjustResize">
            <intent-filter>
                <action android:name="android.intent.action.MAIN" />
                <category android:name="android.intent.category.LAUNCHER" />
            </intent-filter>
        </activity>
    </application>
</manifest>
```

> **PIÈGE** — Sans `android:exported="true"` sur l'activity de lancement, l'app ne démarre pas sur
> Android 12+ (`Manifest merger failed` ou « Default activity not found »).

> **PIÈGE** — Si vous avez encore `android:name=".MainActivity"` après avoir déplacé la classe dans
> `ui`, corrigez en `.ui.MainActivity`, sinon `ClassNotFoundException` au lancement.

### 8.4 Les modèles (`model/`)

**`model/RequeteAnalyse.java`**

```java
package com.supptic.spamguard.model;

public class RequeteAnalyse {
    private final String texte;

    public RequeteAnalyse(String texte) { this.texte = texte; }
}
```

**`model/ReponseAnalyse.java`**

```java
package com.supptic.spamguard.model;

import com.google.gson.annotations.SerializedName;

public class ReponseAnalyse {

    private boolean spam;
    private String label;

    @SerializedName("probabilite_spam")
    private double probabiliteSpam;

    public boolean isSpam() { return spam; }
    public String getLabel() { return label; }
    public double getProbabiliteSpam() { return probabiliteSpam; }

    /** Confiance dans le verdict, en % : 0.97 de spam -> 97 ; 0.03 de spam -> 97 aussi. */
    public int getConfiance() {
        double p = spam ? probabiliteSpam : 1 - probabiliteSpam;
        return (int) Math.round(p * 100);
    }
}
```

> **PIÈGE** — Sans `@SerializedName("probabilite_spam")`, Gson ne fait pas le lien entre
> `probabilite_spam` (JSON) et `probabiliteSpam` (Java) : le champ reste à `0.0` et la confiance
> affiche 100 % ou 0 % de façon absurde. C'est un bug silencieux : l'app « marche » mais les chiffres
> sont faux.

**`model/InfosModele.java`**

```java
package com.supptic.spamguard.model;

import com.google.gson.annotations.SerializedName;

public class InfosModele {

    private String algorithme;
    private double exactitude;
    @SerializedName("precision_spam")    private double precisionSpam;
    @SerializedName("rappel_spam")       private double rappelSpam;
    @SerializedName("f1_spam")           private double f1Spam;
    @SerializedName("nb_entrainement")   private int nbEntrainement;
    @SerializedName("nb_test")           private int nbTest;
    @SerializedName("date_entrainement") private String dateEntrainement;

    public String getAlgorithme() { return algorithme; }
    public double getExactitude() { return exactitude; }
    public double getPrecisionSpam() { return precisionSpam; }
    public double getRappelSpam() { return rappelSpam; }
    public double getF1Spam() { return f1Spam; }
    public int getNbEntrainement() { return nbEntrainement; }
    public int getNbTest() { return nbTest; }
    public String getDateEntrainement() { return dateEntrainement; }
}
```

**`model/Analyse.java`** (une ligne d'historique, créée par l'app)

```java
package com.supptic.spamguard.model;

public class Analyse {

    private final String texte;
    private final ReponseAnalyse reponse;
    private final long horodatage;

    public Analyse(String texte, ReponseAnalyse reponse) {
        this.texte = texte;
        this.reponse = reponse;
        this.horodatage = System.currentTimeMillis();
    }

    public String getTexte() { return texte; }
    public ReponseAnalyse getReponse() { return reponse; }
    public long getHorodatage() { return horodatage; }
}
```

### 8.5 Le réseau (`network/`)

**`network/ApiService.java`**

```java
package com.supptic.spamguard.network;

import com.supptic.spamguard.model.InfosModele;
import com.supptic.spamguard.model.ReponseAnalyse;
import com.supptic.spamguard.model.RequeteAnalyse;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.POST;

public interface ApiService {

    @POST("api/analyser")
    Call<ReponseAnalyse> analyser(@Body RequeteAnalyse requete);

    @GET("api/modele")
    Call<InfosModele> infosModele();
}
```

**`network/RetrofitClient.java`**

```java
package com.supptic.spamguard.network;

import java.util.concurrent.TimeUnit;

import okhttp3.OkHttpClient;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class RetrofitClient {

    // Émulateur -> PC hôte, port de uvicorn. Téléphone réel : "http://192.168.x.x:8000/"
    private static final String BASE_URL = "http://10.0.2.2:8000/";
    private static ApiService api;

    public static synchronized ApiService getApi() {
        if (api == null) {
            OkHttpClient client = new OkHttpClient.Builder()
                    .connectTimeout(10, TimeUnit.SECONDS)
                    .readTimeout(10, TimeUnit.SECONDS)
                    .build();
            api = new Retrofit.Builder()
                    .baseUrl(BASE_URL)
                    .client(client)
                    .addConverterFactory(GsonConverterFactory.create())
                    .build()
                    .create(ApiService.class);
        }
        return api;
    }
}
```

> **PIÈGE** — `BASE_URL` doit **finir par `/`** et les annotations ne doivent **pas** commencer par
> `/` (`@POST("api/analyser")`). Sinon : `IllegalArgumentException: baseUrl must end in /` ou une URL
> doublée (`//api/analyser`).

### 8.6 Les états et le Repository (`data/`)

**`data/Resultat.java`**

```java
package com.supptic.spamguard.data;

public class Resultat<T> {
    public enum Etat { CHARGEMENT, SUCCES, ERREUR }

    public final Etat etat;
    public final T donnees;
    public final String message;

    private Resultat(Etat etat, T donnees, String message) {
        this.etat = etat; this.donnees = donnees; this.message = message;
    }

    public static <T> Resultat<T> chargement()      { return new Resultat<>(Etat.CHARGEMENT, null, null); }
    public static <T> Resultat<T> succes(T donnees) { return new Resultat<>(Etat.SUCCES, donnees, null); }
    public static <T> Resultat<T> erreur(String msg){ return new Resultat<>(Etat.ERREUR, null, msg); }
}
```

**`data/Rappel.java`**

```java
package com.supptic.spamguard.data;

public interface Rappel<T> {
    void surResultat(Resultat<T> resultat);
}
```

**`data/AnalyseRepository.java`**

```java
package com.supptic.spamguard.data;

import androidx.annotation.NonNull;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.google.gson.JsonParser;
import com.supptic.spamguard.model.Analyse;
import com.supptic.spamguard.model.InfosModele;
import com.supptic.spamguard.model.ReponseAnalyse;
import com.supptic.spamguard.model.RequeteAnalyse;
import com.supptic.spamguard.network.ApiService;
import com.supptic.spamguard.network.RetrofitClient;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class AnalyseRepository {

    private static AnalyseRepository instance;
    private final ApiService api = RetrofitClient.getApi();
    private final MutableLiveData<List<Analyse>> historique = new MutableLiveData<>(new ArrayList<>());

    public static synchronized AnalyseRepository getInstance() {
        if (instance == null) instance = new AnalyseRepository();
        return instance;
    }

    public LiveData<List<Analyse>> getHistorique() { return historique; }

    public void analyser(String texte, Rappel<ReponseAnalyse> rappel) {
        executer(api.analyser(new RequeteAnalyse(texte)), resultat -> {
            if (resultat.etat == Resultat.Etat.SUCCES) {
                // Nouvelle liste (la plus récente en premier) pour que DiffUtil voie le changement
                List<Analyse> liste = new ArrayList<>(historique.getValue());
                liste.add(0, new Analyse(texte, resultat.donnees));
                historique.setValue(liste);
            }
            rappel.surResultat(resultat);
        });
    }

    public void infosModele(Rappel<InfosModele> rappel) {
        executer(api.infosModele(), rappel);
    }

    public void viderHistorique() {
        historique.setValue(new ArrayList<>());
    }

    private <T> void executer(Call<T> appel, Rappel<T> rappel) {
        appel.enqueue(new Callback<T>() {

            @Override
            public void onResponse(@NonNull Call<T> call, @NonNull Response<T> response) {
                if (response.isSuccessful()) {
                    rappel.surResultat(Resultat.succes(response.body()));
                } else {
                    rappel.surResultat(Resultat.erreur(messageErreur(response)));
                }
            }

            @Override
            public void onFailure(@NonNull Call<T> call, @NonNull Throwable t) {
                rappel.surResultat(Resultat.erreur(
                        "Serveur injoignable. Vérifiez que l'API (uvicorn) est démarrée."));
            }
        });
    }

    private String messageErreur(Response<?> response) {
        try {
            String corps = response.errorBody() != null ? response.errorBody().string() : "";
            return JsonParser.parseString(corps).getAsJsonObject().get("message").getAsString();
        } catch (Exception e) {
            return "Erreur " + response.code();
        }
    }
}
```

> **ASTUCE** — `new ArrayList<>(historique.getValue())` est essentiel : on crée une **nouvelle**
> liste à chaque analyse. Si on modifiait la liste existante, `LiveData` ne verrait aucun changement
> et l'écran ne se rafraîchirait pas.

> **PIÈGE — `response.body()` peut être `null`**
> Sur un 204 ou un corps vide, `Resultat.succes(null)` propage un `null` et l'UI plante. Notre API
> renvoie toujours un corps sur 200, donc ça passe, mais gardez le réflexe.

### 8.7 Le ViewModel (`viewmodel/AnalyseViewModel.java`)

```java
package com.supptic.spamguard.viewmodel;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.supptic.spamguard.data.AnalyseRepository;
import com.supptic.spamguard.data.Resultat;
import com.supptic.spamguard.model.Analyse;
import com.supptic.spamguard.model.InfosModele;
import com.supptic.spamguard.model.ReponseAnalyse;

import java.util.List;

public class AnalyseViewModel extends ViewModel {

    private final AnalyseRepository repository = AnalyseRepository.getInstance();

    private final MutableLiveData<Resultat<ReponseAnalyse>> analyse = new MutableLiveData<>();
    private final MutableLiveData<Resultat<InfosModele>> infos = new MutableLiveData<>();

    // ----- Analyse (MainActivity) -----

    public LiveData<Resultat<ReponseAnalyse>> getAnalyse() { return analyse; }

    public void analyser(String texte) {
        analyse.setValue(Resultat.chargement());
        repository.analyser(texte, analyse::setValue);
    }

    // ----- Historique (HistoriqueActivity) -----
    public LiveData<List<Analyse>> getHistorique() { return repository.getHistorique(); }

    public void viderHistorique() { repository.viderHistorique(); }

    // ----- Infos du modèle (ModeleActivity) -----
    public LiveData<Resultat<InfosModele>> getInfos() { return infos; }

    public void chargerInfos() {
        infos.setValue(Resultat.chargement());
        repository.infosModele(infos::setValue);
    }
}
```

> **PIÈGE — `setValue` depuis un thread de fond**
> `setValue` doit être appelé sur le **thread principal**. Ici, les callbacks Retrofit arrivent sur
> le thread principal (par défaut), donc c'est correct. Si vous ajoutez un jour `enqueue` sur un
> executor, utilisez `postValue`.

### 8.8 Adapter l'URL (émulateur vs téléphone réel)

| Situation | `BASE_URL` | `network_security_config.xml` |
|---|---|---|
| Émulateur Android Studio | `http://10.0.2.2:8000/` | domaine `10.0.2.2` |
| Téléphone réel sur le même Wi-Fi | `http://192.168.1.20:8000/` (IP du PC) | ajouter `<domain>192.168.1.20</domain>` |
| API sur une autre machine | IP de cette machine | ajouter ce domaine |

Trouver l'IP du PC sous Windows :

```powershell
ipconfig
# chercher "Adresse IPv4" de la carte Wi-Fi, ex. 192.168.1.20
```

Vérifier depuis le téléphone (navigateur) : `http://192.168.1.20:8000/api/sante` doit afficher
`{"statut":"ok"}`. Si ça ne marche pas : pare-feu Windows, ou le PC et le téléphone ne sont pas sur
le même réseau.

### 8.9 Tester la couche réseau dans Logcat

Dans `MainActivity.onCreate()`, **temporairement** (juste après `setContentView`) :

```java
AnalyseViewModel vm = new ViewModelProvider(this).get(AnalyseViewModel.class);
vm.getAnalyse().observe(this, r -> Log.d("SpamGuard", r.etat + " → "
        + (r.donnees != null ? r.donnees.getLabel() + " " + r.donnees.getConfiance() + "%" : r.message)));
vm.analyser("WINNER!! Claim your free prize now, call 09061701461");
```

Ouvrez **Logcat** (en bas d'Android Studio), filtrez sur `SpamGuard`, lancez l'app.

> **TEST** — API démarrée : `CHARGEMENT` puis `SUCCES → spam 9x%`. API arrêtée : `ERREUR →
> Serveur injoignable. Vérifiez que l'API (uvicorn) est démarrée.`
> Ensuite, **supprimez ces lignes** (elles ne font pas partie du rendu final).

> **PIÈGE — `CLEARTEXT communication to 10.0.2.2 not permitted`**
> Le `networkSecurityConfig` n'est pas déclaré dans le Manifest, ou le domaine ne correspond pas à
> l'URL. Vérifiez les deux.

> **PIÈGE — `Failed to connect to /10.0.2.2:8000`**
> L'API n'est pas lancée, ou uvicorn écoute seulement sur `127.0.0.1`. Relancez avec
> `--host 0.0.0.0`. Vérifiez aussi que vous n'avez pas changé le port.

> **PIÈGE — code 404**
> L'URL relative est fausse : `@POST("api/analyser")` (sans slash initial) et `BASE_URL` finissant
> par `/`. Testez la même URL dans le navigateur du PC : `http://localhost:8000/api/sante`.

### 8.10 Commit, push, Pull Request

```bash
git add android/
git commit -m "feat(android): Retrofit, AnalyseRepository avec historique, AnalyseViewModel"
git push -u origin feature/android-network
```

PR `feature/android-network` → `develop`, relue par A. A vérifie notamment : les annotations
Retrofit, le `BASE_URL`, le `@SerializedName`, et que `.venv`/`build/` ne sont pas versionnés.

> **TEST DE SORTIE ÉTAPE 3** — Le Logcat affiche SUCCES avec un label et un pourcentage cohérents,
> puis ERREUR propre quand l'API est coupée. Aucun crash.

---

## 9. Étape 4 — L'écran d'analyse

**Qui :** B. **Durée :** 50 min. **Branche :** `feature/android-analyse`.

```bash
git checkout develop
git pull
git checkout -b feature/android-analyse
```

À la fin de cette étape, l'application doit être **belle** : c'est la première chose que le
professeur verra. Le sujet impose Material 3, une carte de résultat colorée, une jauge animée et un
en-tête en dégradé. Ne « simplifiez » pas le design : les points de présentation en dépendent.

### 9.1 La palette : `res/values/colors.xml`

Remplacez tout le contenu par :

```xml
<?xml version="1.0" encoding="utf-8"?>
<resources>
    <!-- Marque -->
    <color name="primary">#1E3A8A</color>
    <color name="primary_light">#3B82F6</color>
    <color name="primary_container">#DBEAFE</color>
    <color name="on_primary">#FFFFFF</color>
    <color name="on_primary_20">#33FFFFFF</color>

    <!-- Fonds -->
    <color name="background">#F1F5F9</color>
    <color name="surface">#FFFFFF</color>
    <color name="outline">#E2E8F0</color>

    <!-- Texte -->
    <color name="text_primary">#0F172A</color>
    <color name="text_secondary">#64748B</color>

    <!-- Verdicts -->
    <color name="safe">#16A34A</color>
    <color name="safe_container">#DCFCE7</color>
    <color name="danger">#DC2626</color>
    <color name="danger_container">#FEE2E2</color>
</resources>
```

### 9.2 Le thème : `res/values/themes.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<resources>

    <style name="Theme.SpamGuard" parent="Theme.Material3.Light.NoActionBar">
        <item name="colorPrimary">@color/primary</item>
        <item name="colorOnPrimary">@color/on_primary</item>
        <item name="colorPrimaryContainer">@color/primary_container</item>
        <item name="colorOnPrimaryContainer">@color/primary</item>
        <item name="colorSecondaryContainer">@color/primary_container</item>
        <item name="colorOnSecondaryContainer">@color/primary</item>
        <item name="colorError">@color/danger</item>
        <item name="android:colorBackground">@color/background</item>
        <item name="colorSurface">@color/surface</item>
        <item name="colorOnSurface">@color/text_primary</item>
        <item name="colorOnSurfaceVariant">@color/text_secondary</item>
        <item name="android:statusBarColor">@color/primary</item>
    </style>

    <!-- Barre du haut bleu marine -->
    <style name="Widget.SpamGuard.Toolbar" parent="Widget.Material3.Toolbar">
        <item name="android:background">@color/primary</item>
        <item name="titleTextColor">@color/on_primary</item>
        <item name="navigationIconTint">@color/on_primary</item>
    </style>

    <!-- Carte -->
    <style name="Widget.SpamGuard.Card" parent="Widget.Material3.CardView.Elevated">
        <item name="cardCornerRadius">22dp</item>
        <item name="cardElevation">4dp</item>
        <item name="cardBackgroundColor">@color/surface</item>
    </style>

    <!-- Bouton principal -->
    <style name="Widget.SpamGuard.Button" parent="Widget.Material3.Button">
        <item name="android:minHeight">58dp</item>
        <item name="cornerRadius">16dp</item>
        <item name="android:textSize">16sp</item>
        <item name="android:textAllCaps">false</item>
    </style>

    <!-- Petit titre de section en capitales -->
    <style name="TextAppearance.SpamGuard.Section" parent="TextAppearance.Material3.LabelLarge">
        <item name="android:textColor">@color/text_secondary</item>
        <item name="android:textAllCaps">true</item>
        <item name="android:letterSpacing">0.08</item>
        <item name="android:textStyle">bold</item>
        <item name="android:textSize">12sp</item>
    </style>
</resources>
```

**Supprimez `res/values-night/themes.xml`** (ou copiez-y exactement le même thème). Sinon, en mode
sombre, l'application utilise un thème Material par défaut et l'écran devient incohérent (texte
blanc sur fond blanc, etc.).

> **PIÈGE — `Cannot resolve symbol 'Theme.Material3...'`**
> Le module n'a pas la dépendance Material, ou le Sync a échoué. Vérifiez `implementation libs.material`
> dans `build.gradle.kts` puis **Sync**. Vérifiez aussi que vous êtes dans `values/themes.xml` et non
> dans un fichier `themes.xml (night)`.

### 9.3 Les textes : `res/values/strings.xml`

```xml
<resources>
    <string name="app_name">SpamGuard</string>

    <!-- Analyse -->
    <string name="accueil_titre">Ce SMS est-il une arnaque ?</string>
    <string name="accueil_sous_titre">Collez le message : notre modèle l’analyse en une seconde.</string>
    <string name="hint_message">Message à analyser</string>
    <string name="coller">Coller</string>
    <string name="essayer_exemple">Essayer un exemple</string>
    <string name="exemple_arnaque">Arnaque</string>
    <string name="exemple_normal">Message normal</string>
    <string name="analyser">Analyser le message</string>
    <string name="erreur_vide">Saisissez ou collez un message</string>
    <string name="presse_papiers_vide">Le presse-papiers est vide</string>
    <string name="reessayer">Réessayer</string>
    <string name="verdict_spam">Arnaque probable</string>
    <string name="verdict_fiable">Message fiable</string>
    <string name="confiance_format">Confiance du modèle : %d %%</string>
    <string name="conseil_spam">Ne rappelez pas ce numéro, ne cliquez sur aucun lien et ne communiquez jamais votre code PIN ou Mobile Money.</string>
    <string name="conseil_fiable">Rien de suspect détecté. Restez tout de même prudent si l’on vous demande de l’argent ou un code.</string>
    <string name="note_modele">Modèle entraîné sur des SMS en anglais (SMS Spam Collection, UCI).</string>

    <string name="texte_exemple_arnaque">WINNER!! As a valued network customer you have been selected to receive a 900 prize reward! To claim call 09061701461. Claim code KL341.</string>
    <string name="texte_exemple_normal">Hey, are we still meeting at the library at 5pm? Let me know if you’re running late.</string>

    <!-- Menu -->
    <string name="menu_historique">Historique</string>
    <string name="menu_modele">À propos du modèle</string>

    <!-- Historique -->
    <string name="titre_historique">Historique</string>
    <string name="vider">Tout effacer</string>
    <string name="historique_vide_titre">Aucune analyse</string>
    <string name="historique_vide_message">Les messages que vous analysez apparaîtront ici.</string>
    <string name="pourcentage_format">%d %%</string>

    <!-- Modèle -->
    <string name="titre_modele">À propos du modèle</string>
    <string name="section_performances">Performances sur le jeu de test</string>
    <string name="section_donnees">Données d’entraînement</string>
    <string name="metrique_exactitude">Exactitude</string>
    <string name="metrique_precision">Précision spam</string>
    <string name="metrique_rappel">Rappel spam</string>
    <string name="metrique_f1">Score F1</string>
    <string name="aide_exactitude">Messages bien classés</string>
    <string name="aide_precision">Alertes justifiées</string>
    <string name="aide_rappel">Arnaques détectées</string>
    <string name="aide_f1">Équilibre des deux</string>
    <string name="nb_entrainement_format">%d messages d’entraînement</string>
    <string name="nb_test_format">%d messages de test</string>
    <string name="date_format">Entraîné le %s</string>
    <string name="source_dataset">Source : SMS Spam Collection, Almeida &amp; Hidalgo (2011), UCI Machine Learning Repository, licence CC BY 4.0.</string>
</resources>
```

> **PIÈGE — `Apostrophe not preceded by \`**
> Dans un fichier `strings.xml`, une apostrophe **droite** (`'`) doit être échappée : `l\'analyse`.
> Les apostrophes typographiques (`’`) du texte ci-dessus ne posent aucun problème. Si vous
> remplacez `’` par `'` par mégarde, Android Studio refusera de compiler.

> **PIÈGE — `%d` dans un texte**
> Les `%d`, `%s`, `%%` sont des formats. Ne les supprimez pas et ne les dupliquez pas : le nombre
> d'arguments doit correspondre à `getString(...)`. `%%` affiche un vrai `%`.

### 9.4 Les icônes et les formes

**Icônes** : clic droit sur `res` → **New → Vector Asset** → **Clip Art** → cherchez et créez, en
gardant le nom proposé (`ic_<nom>`) :

| Nom demandé par le sujet | Clip Art à chercher | Remarque |
|---|---|---|
| `ic_shield` | `shield` | |
| `ic_sms` | `sms` | |
| `ic_content_paste` | `content_paste` | |
| `ic_search` | `search` | |
| `ic_check_circle` | `check_circle` | |
| `ic_dangerous` | `dangerous` | parfois nommé `warning` |
| `ic_history` | `history` | |
| `ic_info` | `info` | |
| `ic_arrow_back` | `arrow_back` | |
| `ic_delete_sweep` | `delete_sweep` | |
| `ic_insights` | `insights` | |
| `ic_dataset` | `storage` ou `table_chart` | renommez le fichier `ic_dataset.xml` |
| `ic_calendar` | `calendar_today` | renommez `ic_calendar.xml` |

> **PIÈGE — `Cannot resolve symbol 'ic_dataset'`**
> Le Clip Art n'a pas ce nom exact. Créez une icône `storage` puis **renommez le fichier**
> `ic_storage.xml` en `ic_dataset.xml` (clic droit → Refactor → Rename). Faites de même pour
> `ic_calendar`. Le code n'utilise que les noms finaux.

**En-tête en dégradé** : `res/drawable/bg_header.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <gradient
        android:angle="315"
        android:startColor="@color/primary"
        android:endColor="@color/primary_light" />
    <corners
        android:bottomLeftRadius="32dp"
        android:bottomRightRadius="32dp" />
</shape>
```

**Rond derrière une icône** : `res/drawable/bg_circle.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="oval">
    <solid android:color="@color/primary_container" />
</shape>
```

> **ASTUCE** — La couleur du rond est changée à l'exécution par `backgroundTint`. Le fichier ne
> contient donc qu'une couleur « par défaut » : c'est normal.

### 9.5 Le menu : `res/menu/menu_main.xml`

Clic droit sur `res` → **New → Android Resource Directory** → type `menu` → créez `menu_main.xml`.
Pour l'instant il est **volontairement vide** (A et B ajouteront chacun une entrée aux étapes 5 et 6,
ce qui provoquera le conflit à résoudre) :

```xml
<?xml version="1.0" encoding="utf-8"?>
<menu xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto">

    <!-- Les entrées arrivent aux étapes 5 et 6 -->

</menu>
```

### 9.6 L'écran : `res/layout/activity_main.xml`

Remplacez tout le contenu. De haut en bas : un en-tête en dégradé, la carte de saisie qui chevauche
l'en-tête, puis la carte de résultat, invisible jusqu'à la première analyse.

```xml
<?xml version="1.0" encoding="utf-8"?>
<androidx.coordinatorlayout.widget.CoordinatorLayout
    xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto"
    xmlns:tools="http://schemas.android.com/tools"
    android:id="@+id/racine"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    android:background="@color/background"
    android:fitsSystemWindows="true"
    tools:context=".ui.MainActivity">

    <com.google.android.material.appbar.AppBarLayout
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:fitsSystemWindows="true"
        app:elevation="0dp">

        <com.google.android.material.appbar.MaterialToolbar
            android:id="@+id/toolbar"
            style="@style/Widget.SpamGuard.Toolbar"
            android:layout_width="match_parent"
            android:layout_height="?attr/actionBarSize"
            app:menu="@menu/menu_main"
            app:title="@string/app_name" />
    </com.google.android.material.appbar.AppBarLayout>

    <androidx.core.widget.NestedScrollView
        android:id="@+id/scroll"
        android:layout_width="match_parent"
        android:layout_height="match_parent"
        app:layout_behavior="@string/appbar_scrolling_view_behavior">

        <LinearLayout
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:orientation="vertical"
            android:paddingBottom="24dp">

            <!-- ===== En-tête ===== -->
            <LinearLayout
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:background="@drawable/bg_header"
                android:orientation="vertical"
                android:paddingHorizontal="24dp"
                android:paddingTop="20dp"
                android:paddingBottom="56dp">

                <ImageView
                    android:layout_width="56dp"
                    android:layout_height="56dp"
                    android:background="@drawable/bg_circle"
                    android:backgroundTint="@color/on_primary_20"
                    android:contentDescription="@null"
                    android:padding="14dp"
                    android:src="@drawable/ic_shield"
                    app:tint="@color/on_primary" />

                <TextView
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:layout_marginTop="16dp"
                    android:text="@string/accueil_titre"
                    android:textColor="@color/on_primary"
                    android:textSize="24sp"
                    android:textStyle="bold" />

                <TextView
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:layout_marginTop="6dp"
                    android:alpha="0.85"
                    android:text="@string/accueil_sous_titre"
                    android:textColor="@color/on_primary"
                    android:textSize="15sp" />
            </LinearLayout>

            <!-- ===== Carte de saisie (chevauche l'en-tête) ===== -->
            <com.google.android.material.card.MaterialCardView
                style="@style/Widget.SpamGuard.Card"
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:layout_marginHorizontal="16dp"
                android:layout_marginTop="-36dp">

                <LinearLayout
                    android:layout_width="match_parent"
                    android:layout_height="wrap_content"
                    android:orientation="vertical"
                    android:padding="20dp">

                    <com.google.android.material.textfield.TextInputLayout
                        android:id="@+id/tilMessage"
                        style="@style/Widget.Material3.TextInputLayout.OutlinedBox"
                        android:layout_width="match_parent"
                        android:layout_height="wrap_content"
                        android:hint="@string/hint_message"
                        app:boxCornerRadiusBottomEnd="14dp"
                        app:boxCornerRadiusBottomStart="14dp"
                        app:boxCornerRadiusTopEnd="14dp"
                        app:boxCornerRadiusTopStart="14dp"
                        app:counterEnabled="true"
                        app:counterMaxLength="1000"
                        app:endIconMode="clear_text"
                        app:startIconDrawable="@drawable/ic_sms"
                        app:startIconTint="@color/primary">

                        <com.google.android.material.textfield.TextInputEditText
                            android:id="@+id/etMessage"
                            android:layout_width="match_parent"
                            android:layout_height="wrap_content"
                            android:gravity="top"
                            android:inputType="textMultiLine|textCapSentences"
                            android:maxLength="1000"
                            android:minLines="4" />
                    </com.google.android.material.textfield.TextInputLayout>

                    <!-- Coller + exemples -->
                    <LinearLayout
                        android:layout_width="match_parent"
                        android:layout_height="wrap_content"
                        android:layout_marginTop="8dp"
                        android:gravity="center_vertical"
                        android:orientation="horizontal">

                        <com.google.android.material.button.MaterialButton
                            android:id="@+id/btnColler"
                            style="@style/Widget.Material3.Button.TonalButton"
                            android:layout_width="wrap_content"
                            android:layout_height="wrap_content"
                            android:text="@string/coller"
                            android:textAllCaps="false"
                            app:cornerRadius="12dp"
                            app:icon="@drawable/ic_content_paste" />

                        <HorizontalScrollView
                            android:layout_width="0dp"
                            android:layout_height="wrap_content"
                            android:layout_marginStart="8dp"
                            android:layout_weight="1"
                            android:scrollbars="none">

                            <com.google.android.material.chip.ChipGroup
                                android:layout_width="wrap_content"
                                android:layout_height="wrap_content"
                                app:singleLine="true">

                                <com.google.android.material.chip.Chip
                                    android:id="@+id/chipArnaque"
                                    style="@style/Widget.Material3.Chip.Assist"
                                    android:layout_width="wrap_content"
                                    android:layout_height="wrap_content"
                                    android:text="@string/exemple_arnaque"
                                    app:chipIcon="@drawable/ic_dangerous"
                                    app:chipIconTint="@color/danger" />

                                <com.google.android.material.chip.Chip
                                    android:id="@+id/chipNormal"
                                    style="@style/Widget.Material3.Chip.Assist"
                                    android:layout_width="wrap_content"
                                    android:layout_height="wrap_content"
                                    android:text="@string/exemple_normal"
                                    app:chipIcon="@drawable/ic_check_circle"
                                    app:chipIconTint="@color/safe" />
                            </com.google.android.material.chip.ChipGroup>
                        </HorizontalScrollView>
                    </LinearLayout>

                    <!-- Bouton Analyser + barre de chargement -->
                    <com.google.android.material.button.MaterialButton
                        android:id="@+id/btnAnalyser"
                        style="@style/Widget.SpamGuard.Button"
                        android:layout_width="match_parent"
                        android:layout_height="wrap_content"
                        android:layout_marginTop="16dp"
                        android:text="@string/analyser"
                        app:icon="@drawable/ic_search"
                        app:iconGravity="textStart" />

                    <com.google.android.material.progressindicator.LinearProgressIndicator
                        android:id="@+id/progress"
                        android:layout_width="match_parent"
                        android:layout_height="wrap_content"
                        android:layout_marginTop="12dp"
                        android:indeterminate="true"
                        android:visibility="gone"
                        app:indicatorColor="@color/primary_light"
                        app:trackCornerRadius="4dp"
                        app:trackThickness="6dp" />
                </LinearLayout>
            </com.google.android.material.card.MaterialCardView>

            <!-- ===== Carte résultat ===== -->
            <com.google.android.material.card.MaterialCardView
                android:id="@+id/cardResultat"
                style="@style/Widget.SpamGuard.Card"
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:layout_marginHorizontal="16dp"
                android:layout_marginTop="16dp"
                android:visibility="gone"
                app:cardBackgroundColor="@color/danger_container"
                app:cardElevation="0dp"
                app:strokeColor="@color/danger"
                app:strokeWidth="2dp"
                tools:visibility="visible">

                <LinearLayout
                    android:layout_width="match_parent"
                    android:layout_height="wrap_content"
                    android:orientation="vertical"
                    android:padding="20dp">

                    <LinearLayout
                        android:layout_width="match_parent"
                        android:layout_height="wrap_content"
                        android:gravity="center_vertical"
                        android:orientation="horizontal">

                        <ImageView
                            android:id="@+id/ivVerdict"
                            android:layout_width="60dp"
                            android:layout_height="60dp"
                            android:background="@drawable/bg_circle"
                            android:backgroundTint="@color/danger"
                            android:contentDescription="@null"
                            android:padding="14dp"
                            android:src="@drawable/ic_dangerous"
                            app:tint="@color/on_primary" />

                        <LinearLayout
                            android:layout_width="0dp"
                            android:layout_height="wrap_content"
                            android:layout_marginStart="16dp"
                            android:layout_weight="1"
                            android:orientation="vertical">

                            <TextView
                                android:id="@+id/tvVerdict"
                                android:layout_width="wrap_content"
                                android:layout_height="wrap_content"
                                android:textColor="@color/danger"
                                android:textSize="22sp"
                                android:textStyle="bold"
                                tools:text="Arnaque probable" />

                            <TextView
                                android:id="@+id/tvConfiance"
                                android:layout_width="wrap_content"
                                android:layout_height="wrap_content"
                                android:layout_marginTop="2dp"
                                android:textColor="@color/text_secondary"
                                android:textSize="14sp"
                                tools:text="Confiance du modèle : 97 %" />
                        </LinearLayout>
                    </LinearLayout>

                    <!-- Jauge de confiance -->
                    <com.google.android.material.progressindicator.LinearProgressIndicator
                        android:id="@+id/barreConfiance"
                        android:layout_width="match_parent"
                        android:layout_height="wrap_content"
                        android:layout_marginTop="18dp"
                        android:max="100"
                        app:indicatorColor="@color/danger"
                        app:trackColor="@color/surface"
                        app:trackCornerRadius="6dp"
                        app:trackThickness="12dp"
                        tools:progress="97" />

                    <TextView
                        android:id="@+id/tvConseil"
                        android:layout_width="match_parent"
                        android:layout_height="wrap_content"
                        android:layout_marginTop="16dp"
                        android:lineSpacingMultiplier="1.25"
                        android:textColor="@color/text_primary"
                        android:textSize="15sp"
                        tools:text="@string/conseil_spam" />
                </LinearLayout>
            </com.google.android.material.card.MaterialCardView>

            <!-- Note sur le modèle -->
            <TextView
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:layout_marginHorizontal="32dp"
                android:layout_marginTop="20dp"
                android:drawablePadding="6dp"
                android:gravity="center"
                android:text="@string/note_modele"
                android:textColor="@color/text_secondary"
                android:textSize="12sp" />
        </LinearLayout>
    </androidx.core.widget.NestedScrollView>

</androidx.coordinatorlayout.widget.CoordinatorLayout>
```

> **PIÈGE — Le haut de la carte de saisie est coupé**
> La marge négative `-36dp` fonctionne parce que le parent ne coupe pas ses enfants. Si vous
> ajoutez `android:clipChildren="true"`, la carte sera rognée. Ne l'ajoutez pas.

> **PIÈGE — `android:paddingHorizontal` sur minSdk 24**
> Cet attribut n'existe qu'à partir de l'API 26. Sur un émulateur récent (API 34) aucun souci. Si
> vous visez réellement API 24, remplacez par `android:paddingLeft` + `android:paddingRight`.

### 9.7 La logique : `ui/MainActivity.java`

```java
package com.supptic.spamguard.ui;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.res.ColorStateList;
import android.os.Bundle;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.widget.ImageViewCompat;
import androidx.core.widget.NestedScrollView;
import androidx.lifecycle.ViewModelProvider;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.progressindicator.LinearProgressIndicator;
import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.textfield.TextInputLayout;
import com.supptic.spamguard.R;
import com.supptic.spamguard.model.ReponseAnalyse;
import com.supptic.spamguard.viewmodel.AnalyseViewModel;

public class MainActivity extends AppCompatActivity {

    private AnalyseViewModel viewModel;
    private TextInputLayout tilMessage;
    private MaterialButton btnAnalyser;
    private LinearProgressIndicator progress;
    private MaterialCardView cardResultat;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        tilMessage = findViewById(R.id.tilMessage);
        btnAnalyser = findViewById(R.id.btnAnalyser);
        progress = findViewById(R.id.progress);
        cardResultat = findViewById(R.id.cardResultat);

        // Menu de la barre (entrées ajoutées aux étapes 5 et 6)
        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setOnMenuItemClickListener(item -> false);

        // Bouton Coller
        findViewById(R.id.btnColler).setOnClickListener(v -> collerDepuisPressePapiers());

        // Exemples
        findViewById(R.id.chipArnaque).setOnClickListener(v ->
                tilMessage.getEditText().setText(R.string.texte_exemple_arnaque));
        findViewById(R.id.chipNormal).setOnClickListener(v ->
                tilMessage.getEditText().setText(R.string.texte_exemple_normal));

        // ViewModel
        viewModel = new ViewModelProvider(this).get(AnalyseViewModel.class);
        viewModel.getAnalyse().observe(this, resultat -> {
            switch (resultat.etat) {
                case CHARGEMENT:
                    progress.setVisibility(View.VISIBLE);
                    btnAnalyser.setEnabled(false);
                    break;
                case SUCCES:
                    progress.setVisibility(View.GONE);
                    btnAnalyser.setEnabled(true);
                    afficherResultat(resultat.donnees);
                    break;
                case ERREUR:
                    progress.setVisibility(View.GONE);
                    btnAnalyser.setEnabled(true);
                    Snackbar.make(findViewById(R.id.racine), resultat.message, Snackbar.LENGTH_LONG)
                            .setAction(R.string.reessayer, v -> lancerAnalyse())
                            .show();
                    break;
            }
        });

        btnAnalyser.setOnClickListener(v -> lancerAnalyse());
    }

    private void lancerAnalyse() {
        String texte = tilMessage.getEditText().getText().toString().trim();
        if (texte.isEmpty()) {
            tilMessage.setError(getString(R.string.erreur_vide));
            return;
        }
        tilMessage.setError(null);
        cacherClavier();
        viewModel.analyser(texte);
    }

    private void afficherResultat(ReponseAnalyse r) {
        boolean spam = r.isSpam();
        int couleur = ContextCompat.getColor(this, spam ? R.color.danger : R.color.safe);
        int fond = ContextCompat.getColor(this, spam ? R.color.danger_container : R.color.safe_container);

        // Couleurs de la carte
        cardResultat.setCardBackgroundColor(fond);
        cardResultat.setStrokeColor(couleur);

        // Icône
        ImageView ivVerdict = findViewById(R.id.ivVerdict);
        ivVerdict.setImageResource(spam ? R.drawable.ic_dangerous : R.drawable.ic_check_circle);
        ivVerdict.setBackgroundTintList(ColorStateList.valueOf(couleur));
        ImageViewCompat.setImageTintList(ivVerdict,
                ColorStateList.valueOf(ContextCompat.getColor(this, R.color.on_primary)));

        // Textes
        TextView tvVerdict = findViewById(R.id.tvVerdict);
        tvVerdict.setText(spam ? R.string.verdict_spam : R.string.verdict_fiable);
        tvVerdict.setTextColor(couleur);
        ((TextView) findViewById(R.id.tvConfiance))
                .setText(getString(R.string.confiance_format, r.getConfiance()));
        ((TextView) findViewById(R.id.tvConseil))
                .setText(spam ? R.string.conseil_spam : R.string.conseil_fiable);

        // Jauge animée
        LinearProgressIndicator barre = findViewById(R.id.barreConfiance);
        barre.setIndicatorColor(couleur);
        barre.setProgressCompat(0, false);
        barre.setProgressCompat(r.getConfiance(), true);

        // Apparition : fondu + glissement, puis défilement jusqu'à la carte
        cardResultat.setVisibility(View.VISIBLE);
        cardResultat.setAlpha(0f);
        cardResultat.setTranslationY(48f);
        cardResultat.animate().alpha(1f).translationY(0f).setDuration(350).start();

        NestedScrollView scroll = findViewById(R.id.scroll);
        scroll.post(() -> scroll.smoothScrollTo(0, cardResultat.getTop()));
    }

    private void collerDepuisPressePapiers() {
        ClipboardManager cm = getSystemService(ClipboardManager.class);
        if (cm != null && cm.hasPrimaryClip() && cm.getPrimaryClip().getItemCount() > 0) {
            ClipData.Item item = cm.getPrimaryClip().getItemAt(0);
            tilMessage.getEditText().setText(item.coerceToText(this));
        } else {
            Snackbar.make(findViewById(R.id.racine), R.string.presse_papiers_vide,
                    Snackbar.LENGTH_SHORT).show();
        }
    }

    private void cacherClavier() {
        InputMethodManager imm = getSystemService(InputMethodManager.class);
        if (imm != null && getCurrentFocus() != null) {
            imm.hideSoftInputFromWindow(getCurrentFocus().getWindowToken(), 0);
        }
    }
}
```

**Supprimez les lignes `EdgeToEdge`** générées par Android Studio. Selon la version, elles
ressemblent à :

```java
EdgeToEdge.enable(this);          // import androidx.activity.EdgeToEdge;
```

ou, en Kotlin, `enableEdgeToEdge()`. Si vous les laissez, l'en-tête passe sous la barre d'état et le
rendu est moins propre avec notre thème.

> **PIÈGE — L'application plante au démarrage (`InflateException`, `Resources$NotFoundException`)**
> Une ressource manque : `ic_shield`, `bg_header`, `ic_sms`, etc. Vérifiez que **chaque** `@drawable/...`
> du layout existe dans `res/drawable/` (les noms sont sensibles à la casse et aux tirets).

> **PIÈGE — `Cannot resolve symbol 'R'`**
> Le projet n'a pas été recompilé après une modification de ressources. **Build → Clean Project** puis
> **Rebuild Project**. Vérifie aussi que le package déclaré correspond à `com.supptic.spamguard`.

> **PIÈGE — Le texte des chips ne s'affiche pas**
> Vous avez peut-être utilisé `android:text="@string/..."` sur une `Chip` avec `app:chipIcon` mais
> oublié le namespace `app` en haut du layout. Le layout fourni le déclare : gardez-le.

### 9.8 Tester l'écran

1. **Chip Arnaque** → **Analyser** : carte rouge « Arnaque probable », jauge à plus de 90 %.
2. **Chip Message normal** → **Analyser** : carte verte « Message fiable ».
3. Copier un texte ailleurs (par ex. dans le navigateur), revenir, **Coller** : le texte apparaît.
4. **Arrêter l'API** (Ctrl+C dans uvicorn), analyser : Snackbar « Serveur injoignable… » avec
   **Réessayer**. Relancer l'API, appuyer sur Réessayer : ça remarche.
5. Tester un SMS d'arnaque **en français** et **noter le résultat** : il servira à la discussion
   finale (souvent le modèle se trompe → c'est la limite assumée du dataset anglais).
6. Tourner l'écran (rotation) : le résultat reste affiché (grâce au `ViewModel`).
7. Appuyer sur **Analyser** avec un champ vide : message d'erreur sous le champ, pas d'appel réseau.

> **TEST DE SORTIE ÉTAPE 4** — Les 7 tests passent. La carte apparaît avec l'animation. Aucun crash.
> Prenez déjà une capture « arnaque » et une capture « fiable » : elles serviront au README.

### 9.9 Commit, push, Pull Request

```bash
git add android/
git commit -m "feat(android): écran d'analyse avec exemples, presse-papiers et carte résultat animée"
git push -u origin feature/android-analyse
```

PR `feature/android-analyse` → `develop`, relue par A. A teste sur **son** émulateur (avec **sa**
propre API) : c'est la meilleure façon de détecter une dépendance cachée à la machine de B.

---

## 10. Étape 5 — L'écran historique

**Qui :** A. **Durée :** 45 min. **Branche :** `feature/android-historique`.

A passe côté Android ; B travaille **en parallèle** sur l'étape 6. C'est volontaire : les deux
modifient le même menu et le même Manifest, ce qui produira le conflit à résoudre.

```bash
git checkout develop
git pull
git checkout -b feature/android-historique
```

### 10.1 Une ligne : `res/layout/item_analyse.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<com.google.android.material.card.MaterialCardView
    xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto"
    xmlns:tools="http://schemas.android.com/tools"
    android:layout_width="match_parent"
    android:layout_height="wrap_content"
    android:layout_marginHorizontal="16dp"
    android:layout_marginVertical="6dp"
    app:cardBackgroundColor="@color/surface"
    app:cardCornerRadius="18dp"
    app:cardElevation="1dp">

    <LinearLayout
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:gravity="center_vertical"
        android:orientation="horizontal"
        android:padding="16dp">

        <!-- Icône du verdict -->
        <ImageView
            android:id="@+id/ivIcone"
            android:layout_width="44dp"
            android:layout_height="44dp"
            android:background="@drawable/bg_circle"
            android:backgroundTint="@color/danger_container"
            android:contentDescription="@null"
            android:padding="10dp"
            android:src="@drawable/ic_dangerous"
            app:tint="@color/danger" />

        <!-- Message + verdict + heure -->
        <LinearLayout
            android:layout_width="0dp"
            android:layout_height="wrap_content"
            android:layout_marginHorizontal="14dp"
            android:layout_weight="1"
            android:orientation="vertical">

            <TextView
                android:id="@+id/tvTexte"
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:ellipsize="end"
                android:maxLines="2"
                android:textColor="@color/text_primary"
                android:textSize="15sp"
                tools:text="WINNER!! As a valued network customer you have been selected to receive a prize" />

            <LinearLayout
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:layout_marginTop="6dp"
                android:gravity="center_vertical"
                android:orientation="horizontal">

                <TextView
                    android:id="@+id/tvVerdict"
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:textColor="@color/danger"
                    android:textSize="13sp"
                    android:textStyle="bold"
                    tools:text="Arnaque probable" />

                <TextView
                    android:id="@+id/tvHeure"
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:layout_marginStart="8dp"
                    android:textColor="@color/text_secondary"
                    android:textSize="13sp"
                    tools:text="· 14:32" />
            </LinearLayout>
        </LinearLayout>

        <!-- Pourcentage -->
        <TextView
            android:id="@+id/tvPourcentage"
            android:layout_width="wrap_content"
            android:layout_height="wrap_content"
            android:textColor="@color/danger"
            android:textSize="20sp"
            android:textStyle="bold"
            tools:text="97 %" />
    </LinearLayout>
</com.google.android.material.card.MaterialCardView>
```

### 10.2 L'écran : `res/layout/activity_historique.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<androidx.coordinatorlayout.widget.CoordinatorLayout
    xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto"
    xmlns:tools="http://schemas.android.com/tools"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    android:background="@color/background"
    android:fitsSystemWindows="true"
    tools:context=".ui.HistoriqueActivity">

    <com.google.android.material.appbar.AppBarLayout
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:fitsSystemWindows="true"
        app:elevation="0dp">

        <com.google.android.material.appbar.MaterialToolbar
            android:id="@+id/toolbar"
            style="@style/Widget.SpamGuard.Toolbar"
            android:layout_width="match_parent"
            android:layout_height="?attr/actionBarSize"
            app:menu="@menu/menu_historique"
            app:navigationIcon="@drawable/ic_arrow_back"
            app:title="@string/titre_historique" />
    </com.google.android.material.appbar.AppBarLayout>

    <androidx.recyclerview.widget.RecyclerView
        android:id="@+id/recyclerHistorique"
        android:layout_width="match_parent"
        android:layout_height="match_parent"
        android:clipToPadding="false"
        android:paddingVertical="10dp"
        app:layout_behavior="@string/appbar_scrolling_view_behavior"
        tools:listitem="@layout/item_analyse" />

    <!-- État vide -->
    <LinearLayout
        android:id="@+id/layoutVide"
        android:layout_width="match_parent"
        android:layout_height="match_parent"
        android:gravity="center"
        android:orientation="vertical"
        android:padding="40dp"
        android:visibility="gone"
        app:layout_behavior="@string/appbar_scrolling_view_behavior"
        tools:visibility="visible">

        <ImageView
            android:layout_width="96dp"
            android:layout_height="96dp"
            android:background="@drawable/bg_circle"
            android:contentDescription="@null"
            android:padding="24dp"
            android:src="@drawable/ic_history"
            app:tint="@color/primary" />

        <TextView
            android:layout_width="wrap_content"
            android:layout_height="wrap_content"
            android:layout_marginTop="20dp"
            android:text="@string/historique_vide_titre"
            android:textColor="@color/text_primary"
            android:textSize="20sp"
            android:textStyle="bold" />

        <TextView
            android:layout_width="wrap_content"
            android:layout_height="wrap_content"
            android:layout_marginTop="8dp"
            android:gravity="center"
            android:text="@string/historique_vide_message"
            android:textColor="@color/text_secondary"
            android:textSize="15sp" />
    </LinearLayout>

</androidx.coordinatorlayout.widget.CoordinatorLayout>
```

### 10.3 Le menu de l'écran : `res/menu/menu_historique.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<menu xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto">

    <item
        android:id="@+id/action_vider"
        android:icon="@drawable/ic_delete_sweep"
        android:title="@string/vider"
        app:iconTint="@color/on_primary"
        app:showAsAction="ifRoom" />
</menu>
```

### 10.4 L'Adapter : `ui/AnalyseAdapter.java`

```java
package com.supptic.spamguard.ui;

import android.content.res.ColorStateList;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.core.widget.ImageViewCompat;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.supptic.spamguard.R;
import com.supptic.spamguard.model.Analyse;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class AnalyseAdapter extends ListAdapter<Analyse, AnalyseAdapter.AnalyseViewHolder> {

    public AnalyseAdapter() {
        super(DIFF);
    }

    @NonNull
    @Override
    public AnalyseViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_analyse, parent, false);
        return new AnalyseViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull AnalyseViewHolder holder, int position) {
        holder.bind(getItem(position));
    }

    static class AnalyseViewHolder extends RecyclerView.ViewHolder {
        private static final SimpleDateFormat HEURE =
                new SimpleDateFormat("HH:mm", Locale.FRANCE);

        private final ImageView ivIcone;
        private final TextView tvTexte, tvVerdict, tvHeure, tvPourcentage;

        AnalyseViewHolder(@NonNull View itemView) {
            super(itemView);
            ivIcone = itemView.findViewById(R.id.ivIcone);
            tvTexte = itemView.findViewById(R.id.tvTexte);
            tvVerdict = itemView.findViewById(R.id.tvVerdict);
            tvHeure = itemView.findViewById(R.id.tvHeure);
            tvPourcentage = itemView.findViewById(R.id.tvPourcentage);
        }

        void bind(Analyse a) {
            boolean spam = a.getReponse().isSpam();
            int couleur = ContextCompat.getColor(itemView.getContext(),
                    spam ? R.color.danger : R.color.safe);
            int fond = ContextCompat.getColor(itemView.getContext(),
                    spam ? R.color.danger_container : R.color.safe_container);

            ivIcone.setImageResource(spam ? R.drawable.ic_dangerous : R.drawable.ic_check_circle);
            ivIcone.setBackgroundTintList(ColorStateList.valueOf(fond));
            ImageViewCompat.setImageTintList(ivIcone, ColorStateList.valueOf(couleur));

            tvTexte.setText(a.getTexte());
            tvVerdict.setText(spam ? R.string.verdict_spam : R.string.verdict_fiable);
            tvVerdict.setTextColor(couleur);
            tvHeure.setText("· " + HEURE.format(new Date(a.getHorodatage())));
            tvPourcentage.setText(itemView.getContext()
                    .getString(R.string.pourcentage_format, a.getReponse().getConfiance()));
            tvPourcentage.setTextColor(couleur);
        }
    }

    private static final DiffUtil.ItemCallback<Analyse> DIFF =
            new DiffUtil.ItemCallback<Analyse>() {
        @Override
        public boolean areItemsTheSame(@NonNull Analyse a, @NonNull Analyse b) {
            return a.getHorodatage() == b.getHorodatage();
        }

        @Override
        public boolean areContentsTheSame(@NonNull Analyse a, @NonNull Analyse b) {
            return a.getTexte().equals(b.getTexte());
        }
    };
}
```

### 10.5 L'activité : `ui/HistoriqueActivity.java`

```java
package com.supptic.spamguard.ui;

import android.os.Bundle;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.appbar.MaterialToolbar;
import com.supptic.spamguard.R;
import com.supptic.spamguard.viewmodel.AnalyseViewModel;

public class HistoriqueActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_historique);

        AnalyseViewModel viewModel = new ViewModelProvider(this).get(AnalyseViewModel.class);

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setNavigationOnClickListener(v -> finish());
        toolbar.setOnMenuItemClickListener(item -> {
            if (item.getItemId() == R.id.action_vider) {
                viewModel.viderHistorique();
                return true;
            }
            return false;
        });

        AnalyseAdapter adapter = new AnalyseAdapter();
        RecyclerView recycler = findViewById(R.id.recyclerHistorique);
        recycler.setLayoutManager(new LinearLayoutManager(this));
        recycler.setAdapter(adapter);

        View layoutVide = findViewById(R.id.layoutVide);
        viewModel.getHistorique().observe(this, liste -> {
            adapter.submitList(liste);
            layoutVide.setVisibility(liste.isEmpty() ? View.VISIBLE : View.GONE);
        });
    }
}
```

> **ASTUCE** — L'historique vit dans le **Repository singleton** : `MainActivity` et
> `HistoriqueActivity` observent donc la même liste. C'est pour cela qu'une analyse faite dans
> `MainActivity` apparaît immédiatement dans l'historique, sans base de données.

### 10.6 Brancher l'écran

**a)** Dans `res/menu/menu_main.xml`, remplacez le commentaire par :

```xml
<item
    android:id="@+id/action_historique"
    android:icon="@drawable/ic_history"
    android:title="@string/menu_historique"
    app:iconTint="@color/on_primary"
    app:showAsAction="always" />
```

**b)** Dans `MainActivity`, remplacez :

```java
toolbar.setOnMenuItemClickListener(item -> false);
```

par :

```java
toolbar.setOnMenuItemClickListener(item -> {
    if (item.getItemId() == R.id.action_historique) {
        startActivity(new Intent(this, HistoriqueActivity.class));
        return true;
    }
    return false;
});
```

Ajoutez l'import `android.content.Intent;`.

**c)** Dans `AndroidManifest.xml`, sous `MainActivity` :

```xml
<activity
    android:name=".ui.HistoriqueActivity"
    android:exported="false"
    android:parentActivityName=".ui.MainActivity" />
```

> **PIÈGE — L'icône d'historique n'apparaît pas dans la barre**
> Soit `app:showAsAction="always"` manque, soit `app:iconTint` n'est pas résolu, soit vous avez
> oublié `xmlns:app` dans le `<menu>`. Vérifiez les trois.

> **PIÈGE — L'écran est vide alors qu'on vient d'analyser**
> `HistoriqueActivity` crée un **nouveau** ViewModel, mais celui-ci récupère `getHistorique()` du
> **singleton** : la liste doit être là. Si elle est vide, c'est que l'analyse n'a pas réussi (état
> ERREUR) ou que vous avez tué le processus entre-temps (voir la question de cours).

### 10.7 Tester

1. Analyser 3 messages (2 arnaques, 1 normal).
2. Ouvrir l'historique : **3 lignes**, la plus récente en haut, couleurs et heures correctes.
3. Appuyer sur **Tout effacer** : l'état vide s'affiche.
4. Analyser un message de plus : il réapparaît.
5. **Fermer complètement l'app** (pas juste revenir à l'accueil : la retirer des applications
   récentes) puis la rouvrir : l'historique est **vide**. C'est le comportement attendu du MVP, et
   c'est la question de cours n°3.

> **TEST DE SORTIE ÉTAPE 5** — 3 lignes affichées, vidage fonctionnel, état vide correct.
> Prenez la capture « historique ».

### 10.8 Commit, push, Pull Request

```bash
git add android/
git commit -m "feat(android): écran historique des analyses (RecyclerView)"
git push -u origin feature/android-historique
```

PR `feature/android-historique` → `develop`. **Ne mergez pas tout de suite** : attendez que B ait
ouvert la PR de l'étape 6, comme le demande le sujet. C'est cette attente qui crée le conflit
pédagogique.

---

## 11. Étape 6 — L'écran « À propos du modèle » et les conflits Git

**Qui :** B. **Durée :** 45 min. **Branche :** `feature/android-modele`.

Cet écran rend visibles les métriques calculées à l'étape 1 : l'utilisateur sait à quel point il
peut faire confiance à l'application. C'est aussi la preuve que le modèle n'est pas une boîte noire.

```bash
git checkout develop
git pull
git checkout -b feature/android-modele
```

> **IMPORTANT** — B part de `develop` **avant** que l'historique de A soit mergé. Il ajoute donc sa
> propre entrée au même endroit que A dans `menu_main.xml`. C'est normal : le conflit est attendu.

### 11.1 Une tuile réutilisable : `res/layout/tuile_metrique.xml`

Les quatre métriques ont la même présentation : on dessine une tuile et on l'inclut quatre fois avec
`<include>`.

```xml
<?xml version="1.0" encoding="utf-8"?>
<com.google.android.material.card.MaterialCardView
    xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto"
    xmlns:tools="http://schemas.android.com/tools"
    android:layout_width="match_parent"
    android:layout_height="wrap_content"
    android:layout_margin="6dp"
    app:cardBackgroundColor="@color/surface"
    app:cardCornerRadius="18dp"
    app:cardElevation="1dp">

    <LinearLayout
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:orientation="vertical"
        android:padding="16dp">

        <TextView
            android:id="@+id/tvValeur"
            android:layout_width="wrap_content"
            android:layout_height="wrap_content"
            android:textColor="@color/primary"
            android:textSize="28sp"
            android:textStyle="bold"
            tools:text="97,8 %" />

        <TextView
            android:id="@+id/tvLibelle"
            android:layout_width="wrap_content"
            android:layout_height="wrap_content"
            android:layout_marginTop="2dp"
            android:textColor="@color/text_primary"
            android:textSize="14sp"
            android:textStyle="bold"
            tools:text="Exactitude" />

        <TextView
            android:id="@+id/tvAide"
            android:layout_width="wrap_content"
            android:layout_height="wrap_content"
            android:textColor="@color/text_secondary"
            android:textSize="12sp"
            tools:text="Messages bien classés" />

        <com.google.android.material.progressindicator.LinearProgressIndicator
            android:id="@+id/barre"
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:layout_marginTop="12dp"
            android:max="100"
            app:indicatorColor="@color/primary_light"
            app:trackColor="@color/primary_container"
            app:trackCornerRadius="4dp"
            app:trackThickness="6dp"
            tools:progress="97" />
    </LinearLayout>
</com.google.android.material.card.MaterialCardView>
```

### 11.2 L'écran : `res/layout/activity_modele.xml`

Une carte d'en-tête (algorithme et date), une grille 2 × 2 de tuiles, puis une carte sur les données.
Par-dessus : le chargement et l'erreur, comme dans MiniShop.

```xml
<?xml version="1.0" encoding="utf-8"?>
<androidx.coordinatorlayout.widget.CoordinatorLayout
    xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto"
    xmlns:tools="http://schemas.android.com/tools"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    android:background="@color/background"
    android:fitsSystemWindows="true"
    tools:context=".ui.ModeleActivity">

    <com.google.android.material.appbar.AppBarLayout
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:fitsSystemWindows="true"
        app:elevation="0dp">

        <com.google.android.material.appbar.MaterialToolbar
            android:id="@+id/toolbar"
            style="@style/Widget.SpamGuard.Toolbar"
            android:layout_width="match_parent"
            android:layout_height="?attr/actionBarSize"
            app:navigationIcon="@drawable/ic_arrow_back"
            app:title="@string/titre_modele" />
    </com.google.android.material.appbar.AppBarLayout>

    <androidx.core.widget.NestedScrollView
        android:id="@+id/contenu"
        android:layout_width="match_parent"
        android:layout_height="match_parent"
        android:visibility="invisible"
        app:layout_behavior="@string/appbar_scrolling_view_behavior"
        tools:visibility="visible">

        <LinearLayout
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:orientation="vertical"
            android:padding="10dp">

            <!-- ===== En-tête : algorithme ===== -->
            <com.google.android.material.card.MaterialCardView
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:layout_margin="6dp"
                app:cardBackgroundColor="@color/primary"
                app:cardCornerRadius="22dp"
                app:cardElevation="0dp">

                <LinearLayout
                    android:layout_width="match_parent"
                    android:layout_height="wrap_content"
                    android:gravity="center_vertical"
                    android:orientation="horizontal"
                    android:padding="20dp">

                    <ImageView
                        android:layout_width="56dp"
                        android:layout_height="56dp"
                        android:background="@drawable/bg_circle"
                        android:backgroundTint="@color/on_primary_20"
                        android:contentDescription="@null"
                        android:padding="14dp"
                        android:src="@drawable/ic_insights"
                        app:tint="@color/on_primary" />

                    <LinearLayout
                        android:layout_width="0dp"
                        android:layout_height="wrap_content"
                        android:layout_marginStart="16dp"
                        android:layout_weight="1"
                        android:orientation="vertical">

                        <TextView
                            android:id="@+id/tvAlgorithme"
                            android:layout_width="wrap_content"
                            android:layout_height="wrap_content"
                            android:textColor="@color/on_primary"
                            android:textSize="20sp"
                            android:textStyle="bold"
                            tools:text="Régression logistique" />

                        <TextView
                            android:id="@+id/tvDate"
                            android:layout_width="wrap_content"
                            android:layout_height="wrap_content"
                            android:layout_marginTop="4dp"
                            android:alpha="0.85"
                            android:drawablePadding="6dp"
                            android:gravity="center_vertical"
                            android:textColor="@color/on_primary"
                            android:textSize="13sp"
                            app:drawableStartCompat="@drawable/ic_calendar"
                            app:drawableTint="@color/on_primary"
                            tools:text="Entraîné le 2026-11-12 10:30" />
                    </LinearLayout>
                </LinearLayout>
            </com.google.android.material.card.MaterialCardView>

            <!-- ===== Grille de métriques ===== -->
            <TextView
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:layout_marginStart="10dp"
                android:layout_marginTop="18dp"
                android:layout_marginBottom="4dp"
                android:text="@string/section_performances"
                android:textAppearance="@style/TextAppearance.SpamGuard.Section" />

            <LinearLayout
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:orientation="horizontal">

                <include
                    android:id="@+id/tuileExactitude"
                    layout="@layout/tuile_metrique"
                    android:layout_width="0dp"
                    android:layout_height="wrap_content"
                    android:layout_weight="1" />

                <include
                    android:id="@+id/tuilePrecision"
                    layout="@layout/tuile_metrique"
                    android:layout_width="0dp"
                    android:layout_height="wrap_content"
                    android:layout_weight="1" />
            </LinearLayout>

            <LinearLayout
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:orientation="horizontal">

                <include
                    android:id="@+id/tuileRappel"
                    layout="@layout/tuile_metrique"
                    android:layout_width="0dp"
                    android:layout_height="wrap_content"
                    android:layout_weight="1" />

                <include
                    android:id="@+id/tuileF1"
                    layout="@layout/tuile_metrique"
                    android:layout_width="0dp"
                    android:layout_height="wrap_content"
                    android:layout_weight="1" />
            </LinearLayout>

            <!-- ===== Données ===== -->
            <TextView
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:layout_marginStart="10dp"
                android:layout_marginTop="18dp"
                android:layout_marginBottom="4dp"
                android:text="@string/section_donnees"
                android:textAppearance="@style/TextAppearance.SpamGuard.Section" />

            <com.google.android.material.card.MaterialCardView
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:layout_margin="6dp"
                app:cardBackgroundColor="@color/surface"
                app:cardCornerRadius="18dp"
                app:cardElevation="1dp">

                <LinearLayout
                    android:layout_width="match_parent"
                    android:layout_height="wrap_content"
                    android:orientation="vertical"
                    android:padding="18dp">

                    <TextView
                        android:id="@+id/tvNbEntrainement"
                        android:layout_width="wrap_content"
                        android:layout_height="wrap_content"
                        android:drawablePadding="10dp"
                        android:gravity="center_vertical"
                        android:textColor="@color/text_primary"
                        android:textSize="15sp"
                        app:drawableStartCompat="@drawable/ic_dataset"
                        app:drawableTint="@color/primary"
                        tools:text="4459 messages d’entraînement" />

                    <TextView
                        android:id="@+id/tvNbTest"
                        android:layout_width="wrap_content"
                        android:layout_height="wrap_content"
                        android:layout_marginTop="12dp"
                        android:drawablePadding="10dp"
                        android:gravity="center_vertical"
                        android:textColor="@color/text_primary"
                        android:textSize="15sp"
                        app:drawableStartCompat="@drawable/ic_check_circle"
                        app:drawableTint="@color/primary"
                        tools:text="1115 messages de test" />

                    <com.google.android.material.divider.MaterialDivider
                        android:layout_width="match_parent"
                        android:layout_height="wrap_content"
                        android:layout_marginVertical="16dp"
                        app:dividerColor="@color/outline" />

                    <TextView
                        android:layout_width="match_parent"
                        android:layout_height="wrap_content"
                        android:lineSpacingMultiplier="1.2"
                        android:text="@string/source_dataset"
                        android:textColor="@color/text_secondary"
                        android:textSize="13sp" />
                </LinearLayout>
            </com.google.android.material.card.MaterialCardView>
        </LinearLayout>
    </androidx.core.widget.NestedScrollView>

    <!-- Chargement -->
    <com.google.android.material.progressindicator.CircularProgressIndicator
        android:id="@+id/progress"
        android:layout_width="wrap_content"
        android:layout_height="wrap_content"
        android:layout_gravity="center"
        android:indeterminate="true"
        app:indicatorColor="@color/primary" />

    <!-- Erreur -->
    <LinearLayout
        android:id="@+id/layoutErreur"
        android:layout_width="match_parent"
        android:layout_height="match_parent"
        android:gravity="center"
        android:orientation="vertical"
        android:padding="40dp"
        android:visibility="gone">

        <TextView
            android:id="@+id/tvErreur"
            android:layout_width="wrap_content"
            android:layout_height="wrap_content"
            android:gravity="center"
            android:textColor="@color/text_secondary"
            android:textSize="15sp"
            tools:text="Serveur injoignable." />

        <com.google.android.material.button.MaterialButton
            android:id="@+id/btnReessayer"
            style="@style/Widget.Material3.Button.TonalButton"
            android:layout_width="wrap_content"
            android:layout_height="wrap_content"
            android:layout_marginTop="16dp"
            android:text="@string/reessayer"
            android:textAllCaps="false" />
    </LinearLayout>

</androidx.coordinatorlayout.widget.CoordinatorLayout>
```

### 11.3 L'activité : `ui/ModeleActivity.java`

Avec `<include android:id="@+id/tuileF1">`, on retrouve chaque tuile par son id, puis ses vues
internes (`tvValeur`, `barre`…) à l'intérieur de cette tuile.

```java
package com.supptic.spamguard.ui;

import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.progressindicator.LinearProgressIndicator;
import com.supptic.spamguard.R;
import com.supptic.spamguard.model.InfosModele;
import com.supptic.spamguard.viewmodel.AnalyseViewModel;

import java.util.Locale;

public class ModeleActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_modele);

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setNavigationOnClickListener(v -> finish());

        View contenu = findViewById(R.id.contenu);
        View progress = findViewById(R.id.progress);
        View layoutErreur = findViewById(R.id.layoutErreur);

        AnalyseViewModel viewModel = new ViewModelProvider(this).get(AnalyseViewModel.class);
        viewModel.getInfos().observe(this, resultat -> {
            progress.setVisibility(resultat.etat ==
                    com.supptic.spamguard.data.Resultat.Etat.CHARGEMENT
                    ? View.VISIBLE : View.GONE);
            switch (resultat.etat) {
                case CHARGEMENT:
                    layoutErreur.setVisibility(View.GONE);
                    break;
                case SUCCES:
                    contenu.setVisibility(View.VISIBLE);
                    afficher(resultat.donnees);
                    break;
                case ERREUR:
                    ((TextView) findViewById(R.id.tvErreur)).setText(resultat.message);
                    layoutErreur.setVisibility(View.VISIBLE);
                    break;
            }
        });

        findViewById(R.id.btnReessayer).setOnClickListener(v -> viewModel.chargerInfos());
        if (viewModel.getInfos().getValue() == null) viewModel.chargerInfos(); // pas après une rotation
    }

    private void afficher(InfosModele m) {
        ((TextView) findViewById(R.id.tvAlgorithme)).setText(m.getAlgorithme());
        ((TextView) findViewById(R.id.tvDate)).setText(
                getString(R.string.date_format, m.getDateEntrainement()));

        remplirTuile(R.id.tuileExactitude, R.string.metrique_exactitude,
                R.string.aide_exactitude, m.getExactitude());
        remplirTuile(R.id.tuilePrecision, R.string.metrique_precision,
                R.string.aide_precision, m.getPrecisionSpam());
        remplirTuile(R.id.tuileRappel, R.string.metrique_rappel,
                R.string.aide_rappel, m.getRappelSpam());
        remplirTuile(R.id.tuileF1, R.string.metrique_f1,
                R.string.aide_f1, m.getF1Spam());

        ((TextView) findViewById(R.id.tvNbEntrainement))
                .setText(getString(R.string.nb_entrainement_format, m.getNbEntrainement()));
        ((TextView) findViewById(R.id.tvNbTest))
                .setText(getString(R.string.nb_test_format, m.getNbTest()));
    }

    /** Remplit une tuile incluse : 0.9781 -> "97,8 %" + jauge à 98. */
    private void remplirTuile(int idTuile, int libelle, int aide, double valeur) {
        View tuile = findViewById(idTuile);
        ((TextView) tuile.findViewById(R.id.tvValeur))
                .setText(String.format(Locale.FRANCE, "%.1f %%", valeur * 100));
        ((TextView) tuile.findViewById(R.id.tvLibelle)).setText(libelle);
        ((TextView) tuile.findViewById(R.id.tvAide)).setText(aide);
        ((LinearProgressIndicator) tuile.findViewById(R.id.barre))
                .setProgressCompat((int) Math.round(valeur * 100), true);
    }
}
```

> **PIÈGE — Les tuiles sont vides / `NullPointerException` sur `tvValeur`**
> Vous avez oublié l'`android:id` sur l'un des `<include>`. Sans id, `findViewById(R.id.tuileX)`
> renvoie `null`. Les quatre includes doivent avoir `tuileExactitude`, `tuilePrecision`,
> `tuileRappel`, `tuileF1`.

> **PIÈGE — Le pourcentage s'affiche « 0,9781 % »**
> Vous avez oublié `valeur * 100` ou utilisé `%f` au lieu de `%.1f`. La méthode `remplirTuile` est
> fournie telle quelle : gardez-la.

### 11.4 Brancher l'écran

**a)** Dans `menu_main.xml`, ajoutez (à la place du commentaire) :

```xml
<item
    android:id="@+id/action_modele"
    android:icon="@drawable/ic_info"
    android:title="@string/menu_modele"
    app:iconTint="@color/on_primary"
    app:showAsAction="always" />
```

**b)** Dans `MainActivity` :

```java
toolbar.setOnMenuItemClickListener(item -> {
    if (item.getItemId() == R.id.action_modele) {
        startActivity(new Intent(this, ModeleActivity.class));
        return true;
    }
    return false;
});
```

**c)** Dans `AndroidManifest.xml`, sous `MainActivity` :

```xml
<activity
    android:name=".ui.ModeleActivity"
    android:exported="false"
    android:parentActivityName=".ui.MainActivity" />
```

```bash
git add android/
git commit -m "feat(android): écran À propos du modèle avec tuiles de métriques"
git push -u origin feature/android-modele
```

B ouvre sa PR. **Maintenant**, A merge `feature/android-historique`.

### 11.5 Les trois conflits, pas à pas

**Séquence exacte :**

1. A ouvre la PR `feature/android-historique` → `develop` et la **merge**.
2. B, sur sa branche `feature/android-modele`, récupère le nouveau `develop` :

```bash
git fetch origin
git merge origin/develop
```

Git affiche :

```
CONFLICT (content): Merge conflict in android/app/src/main/res/menu/menu_main.xml
CONFLICT (content): Merge conflict in android/app/src/main/AndroidManifest.xml
CONFLICT (content): Merge conflict in android/app/src/main/java/com/supptic/spamguard/ui/MainActivity.java
Automatic merge failed; fix conflicts and then commit the result.
```

3. **Ne paniquez pas et ne supprimez rien.** Ouvrez chaque fichier : Git a inséré des marqueurs :

```
<<<<<<< HEAD
   ... votre version (B, feature/android-modele)
=======
   ... la version de develop (A, historique)
>>>>>>> origin/develop
```

**Règle d'or** : ici, garder un seul côté serait une **erreur**. Il faut **fusionner** les deux
apports.

#### Conflit 1 — `menu_main.xml` : garder les deux items

Résultat final (supprimez tous les marqueurs `<<<<<<<`, `=======`, `>>>>>>>`) :

```xml
<?xml version="1.0" encoding="utf-8"?>
<menu xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto">

    <item
        android:id="@+id/action_historique"
        android:icon="@drawable/ic_history"
        android:title="@string/menu_historique"
        app:iconTint="@color/on_primary"
        app:showAsAction="always" />

    <item
        android:id="@+id/action_modele"
        android:icon="@drawable/ic_info"
        android:title="@string/menu_modele"
        app:iconTint="@color/on_primary"
        app:showAsAction="always" />
</menu>
```

#### Conflit 2 — `AndroidManifest.xml` : garder les deux activities

```xml
<activity
    android:name=".ui.MainActivity"
    android:exported="true"
    android:windowSoftInputMode="adjustResize">
    <intent-filter>
        <action android:name="android.intent.action.MAIN" />
        <category android:name="android.intent.category.LAUNCHER" />
    </intent-filter>
</activity>

<activity
    android:name=".ui.HistoriqueActivity"
    android:exported="false"
    android:parentActivityName=".ui.MainActivity" />

<activity
    android:name=".ui.ModeleActivity"
    android:exported="false"
    android:parentActivityName=".ui.MainActivity" />
```

#### Conflit 3 — `MainActivity.java` : fusionner les deux `if`

Ici, garder l'un **ou** l'autre est une faute : une des deux icônes ne fonctionnerait plus. Le
listener final :

```java
toolbar.setOnMenuItemClickListener(item -> {
    int id = item.getItemId();
    if (id == R.id.action_historique) {
        startActivity(new Intent(this, HistoriqueActivity.class));
        return true;
    } else if (id == R.id.action_modele) {
        startActivity(new Intent(this, ModeleActivity.class));
        return true;
    }
    return false;
});
```

4. Vérifiez qu'il ne reste **aucun marqueur** :

```powershell
Select-String -Path (Get-ChildItem -Recurse -Include *.java,*.xml,*.kts android) -Pattern "<<<<<<<|=======|>>>>>>>"
```

(La commande ne doit rien afficher, hors faux positifs éventuels dans des fichiers de build.)

5. Compilez, testez les **deux** icônes, puis :

```bash
git add .
git commit -m "merge: intègre l'historique, résout les conflits menu, Manifest et MainActivity"
git push
```

6. B's PR est maintenant mergeable. **A la relit** (il vérifie que les 3 conflits sont bien résolus
   et que les deux écrans marchent), puis merge.

> **ASTUCE — En cas de catastrophe**
> `git merge --abort` annule le merge et remet la branche dans l'état d'avant. Vous ne perdez rien.
> C'est **toujours** préférable à un `git reset --hard` improvisé.

> **PIÈGE — Vous avez commité les marqueurs `<<<<<<<`**
> Le projet ne compile plus. Rouvrez les 3 fichiers, supprimez les marqueurs, `git add .`,
> `git commit --amend` (si le commit est le dernier) ou un nouveau commit `fix: ...`. Ne forcez
> jamais un push sur une branche partagée.

> **PIÈGE — `fatal: refusing to merge unrelated histories`**
> Vous avez initialisé deux dépôts séparés. Solution ponctuelle :
> `git merge origin/develop --allow-unrelated-histories`, puis résolvez. Mieux : repartez d'un
> `git clone` propre.

> **NOTE PROF** — Le sujet insiste : « dans le Manifest ou le menu, un conflit se résout souvent en
> gardant les deux versions. Dans du code, il faut comprendre ce que fait chaque version et les
> combiner. » Vous devez savoir expliquer cela à l'oral.

### 11.6 Test complet des trois écrans

1. Deux icônes dans la barre : historique et information.
2. Analyser trois messages → historique : 3 lignes.
3. Ouvrir « À propos du modèle » : l'algorithme, la date, les 4 métriques et les nombres
   d'entraînement/test **identiques** à `ml/modele/metrics.json`.
4. Couper l'API, rouvrir « À propos du modèle » : écran d'erreur + bouton Réessayer.
5. Relancer l'API, Réessayer : les données reviennent.

> **TEST DE SORTIE ÉTAPE 6** — Les 5 tests passent, aucun marqueur de conflit, l'app compile.
> Prenez la capture « modèle ».

---

## 12. Étape 7 — Release, APK, README, livrables

**Qui :** A+B. **Durée :** 30 min.

### 12.1 Fusion finale `develop` → `main`

1. Vérifiez que `develop` contient tout et que l'application fonctionne.
2. GitHub : **Pull requests → New pull request** → base `main` ← compare `develop`.
3. Titre : `Release v1.0`. Description : fonctionnalités, métriques, tests effectués.
4. **Relue à deux** (commentaires), puis **Merge pull request**.

Puis, en local :

```bash
git checkout main
git pull
git tag -a v1.0 -m "SpamGuard v1.0 : modèle, API FastAPI et app Android"
git push origin v1.0
```

> **PIÈGE — `tag already exists`**
> Vous avez déjà créé le tag. Supprimez-le localement et à distance :
> `git tag -d v1.0` puis `git push origin :refs/tags/v1.0`, et recommencez.

### 12.2 Générer l'APK

**Option A — APK de debug (suffisant pour le TP, le plus simple)**

1. Android Studio → **Build → Build Bundle(s) / APK(s) → Build APK(s)**.
2. Attendre le message « APK(s) generated successfully » → **locate**.
3. Fichier : `android/app/build/outputs/apk/debug/app-debug.apk`.
4. Renommez la copie en `SpamGuard-v1.0.apk`.

**Option B — APK release signé (plus professionnel)**

1. **Build → Generate Signed Bundle / APK → APK → Next**.
2. **Create new…** keystore : chemin **hors du dépôt** (par ex. `C:\Users\Poupou\keystores\spamguard.jks`),
   mot de passe, alias, validité 25 ans.
3. Choisir `release`, **Finish**.
4. Fichier : `android/app/build/outputs/apk/release/app-release.apk`.

> **PIÈGE — Vous avez commité le keystore ou le mot de passe**
> C'est une faute de sécurité (et un point perdu). Le `.gitignore` fourni exclut `*.jks` et
> `*.keystore`. Si c'est déjà poussé, supprimez le fichier du dépôt et **changez le mot de passe**.

> **PIÈGE — `Keystore was tampered with, or password was incorrect`**
> Mauvais mot de passe ou mauvais fichier. Recommencez la création dans un dossier dont vous vous
> souvenez.

### 12.3 Créer la release GitHub avec l'APK

**Via le site :** dépôt → **Releases** → **Draft a new release** → tag `v1.0` → titre
`SpamGuard v1.0` → description (résumé + métriques) → **Attach binaries** → sélectionner
`SpamGuard-v1.0.apk` → **Publish release**.

**Via GitHub CLI (si installé) :**

```powershell
gh release create v1.0 "C:\chemin\vers\SpamGuard-v1.0.apk" --title "SpamGuard v1.0" --notes "Modele scikit-learn + API FastAPI + app Android. Voir README."
```

> **NOTE PROF** — Le sujet exige « une release GitHub contenant l'APK ». Un simple fichier dans le
> dépôt ne suffit pas : utilisez l'onglet **Releases**.

### 12.4 Le `README.md` final

Remplacez les `...` par **vos** valeurs et vos noms :

````markdown
# SpamGuard

Détection de SMS frauduleux : modèle scikit-learn + API FastAPI + application Android
(TP Sup'Ptic, Licence 3 IR-RC).

## 1. Entraîner le modèle

```bash
python -m venv .venv
# Windows : .venv\Scripts\activate
# Linux/macOS : source .venv/bin/activate
pip install -r requirements.txt
python ml/train.py
```

## 2. Lancer l'API

```bash
cd api
uvicorn main:app --reload --host 0.0.0.0 --port 8000
# Documentation interactive : http://localhost:8000/docs
```

## 3. Lancer l'application

Ouvrir le dossier `android/` dans Android Studio, démarrer un émulateur, cliquer sur **Run**.
L'API doit tourner. Sur un téléphone réel, remplacer `10.0.2.2` par l'IP du PC dans
`RetrofitClient.java` (voir GUIDE.md §8.8).

## Résultats obtenus (jeu de test)

| Modèle | Exactitude | Précision spam | Rappel spam | F1 spam |
|---|---|---|---|---|
| Naive Bayes | ... | ... | ... | ... |
| Régression logistique | ... | ... | ... | ... |

Modèle retenu : **...** — entraîné sur 4 459 SMS, testé sur 1 115 SMS.

## Captures

| Analyse (arnaque) | Analyse (fiable) | Historique | Modèle |
|---|---|---|---|
| ![](captures/spam.png) | ![](captures/fiable.png) | ![](captures/historique.png) | ![](captures/modele.png) |

## Structure

- `ml/` — entraînement et évaluation du modèle
- `api/` — serveur FastAPI
- `android/` — application Android (Java/XML, MVVM)
- `GUIDE.md` — guide de réalisation complet pour le binôme

## Données

Almeida, T. & Hidalgo, J. (2011). SMS Spam Collection [Dataset]. UCI Machine Learning
Repository. https://doi.org/10.24432/C5CC84 — licence CC BY 4.0.

## Auteurs

- Prénom NOM (étudiant A)
- Prénom NOM (étudiant B)
````

> **PIÈGE — Les images du README ne s'affichent pas**
> Les chemins sont sensibles à la casse et les fichiers doivent être **versionnés**. Vérifiez que
> `captures/spam.png` etc. sont bien dans le dépôt (`git ls-files captures/`).

### 12.5 Les 4 captures d'écran

Dans l'émulateur, utilisez l'icône **appareil photo** de la barre latérale (ou
`Ctrl+Shift+S`). Enregistrez dans `captures/` :

| Fichier | Contenu attendu |
|---|---|
| `captures/spam.png` | Carte rouge « Arnaque probable », jauge > 90 % |
| `captures/fiable.png` | Carte verte « Message fiable » |
| `captures/historique.png` | Au moins 3 lignes colorées |
| `captures/modele.png` | Métriques + algorithme + date |

Nommez-les **exactement** comme dans le README.

### 12.6 `Reponse-Evina-ITT3IR.md`

Créez ce fichier à la racine et recopiez les réponses du §15, avec **vos** chiffres :

```markdown
# Réponses aux questions de cours

## 1. Un modèle qui répond toujours « ham »
...

## 2. Faux positif ou faux négatif ?
...

## 3. L'historique après fermeture de l'application
...

## 4. Test d'un SMS d'arnaque en français
...
```

### 12.7 Vérification finale avant de rendre

```bash
git checkout main
git pull
git log --oneline --graph --all -20
git tag
```

- [ ] `main` contient tout, le tag `v1.0` existe et pointe sur le bon commit.
- [ ] La release GitHub contient l'APK.
- [ ] Le README affiche les captures et les vrais chiffres.
- [ ] `Reponse-Evina-ITT3IR.md` est présent.
- [ ] `git log` montre des commits des **deux** membres.
- [ ] Les 4 PR principales sont mergées et les issues fermées.
- [ ] Aucun `.venv/`, `build/`, `local.properties`, `*.jks` dans le dépôt :
      `git ls-files | Select-String -Pattern "\.venv|/build/|local.properties|\.jks"` → vide.

> **TEST DE SORTIE ÉTAPE 7** — Une personne extérieure clone le dépôt, suit le README, lance le
> modèle, l'API et l'app en moins de 15 minutes. C'est le vrai critère de réussite.

---

## 13. Tests de recette complets

Imprimez ou copiez ce tableau. Cochez au fur et à mesure. C'est votre **dossier de tests** : le
sujet demande « les tests fonctionnels et les tests de l'API ».

### 13.1 Modèle et API

| ID | Action | Résultat attendu | OK |
|---|---|---|---|
| T01 | `python ml/train.py` | 5574 messages, 2 rapports, 2 fichiers dans `ml/modele/` | ☐ |
| T02 | Ouvrir `metrics.json` | 8 clés, F1 spam > 0,90 | ☐ |
| T03 | GET `/api/sante` | 200 `{"statut":"ok"}` | ☐ |
| T04 | GET `/api/modele` | 200, valeurs identiques à `metrics.json` | ☐ |
| T05 | POST `/api/analyser` texte d'arnaque anglais | 200, `spam: true`, probabilité > 0,8 | ☐ |
| T06 | POST `/api/analyser` texte normal anglais | 200, `spam: false` | ☐ |
| T07 | POST `/api/analyser` `{"texte":"   "}` | 422 + message lisible | ☐ |
| T08 | POST `/api/analyser` `{}` | 422 + message lisible | ☐ |
| T09 | POST `/api/analyser` 1001 caractères | 422 | ☐ |
| T10 | Arrêter uvicorn, relancer | le modèle se recharge sans réentraînement | ☐ |

### 13.2 Application Android

| ID | Action | Résultat attendu | OK |
|---|---|---|---|
| T11 | Lancer l'app, API démarrée | écran d'accueil, aucun crash | ☐ |
| T12 | Champ vide → Analyser | erreur sous le champ, aucun appel réseau | ☐ |
| T13 | Chip Arnaque → Analyser | carte rouge, confiance > 90 % | ☐ |
| T14 | Chip Normal → Analyser | carte verte | ☐ |
| T15 | Copier un texte, Coller | le texte apparaît dans le champ | ☐ |
| T16 | Presse-papiers vide, Coller | Snackbar « Le presse-papiers est vide » | ☐ |
| T17 | API coupée → Analyser | Snackbar « Serveur injoignable » + Réessayer | ☐ |
| T18 | Relancer l'API → Réessayer | l'analyse aboutit | ☐ |
| T19 | Analyser 3 messages → Historique | 3 lignes, plus récente en haut | ☐ |
| T20 | Historique → Tout effacer | état vide « Aucune analyse » | ☐ |
| T21 | Analyser → À propos du modèle | chiffres = `metrics.json` | ☐ |
| T22 | API coupée → À propos du modèle | écran d'erreur + Réessayer | ☐ |
| T23 | Rotation de l'écran | résultat conservé (ViewModel) | ☐ |
| T24 | Tuer l'app puis rouvrir | historique vide (comportement MVP documenté) | ☐ |
| T25 | SMS d'arnaque en français | noter le résultat (souvent faux) pour la discussion | ☐ |

### 13.3 Git et livrables

| ID | Vérification | OK |
|---|---|---|
| T26 | `main`, `develop`, 6 branches `feature/*` visibles sur GitHub | ☐ |
| T27 | Chaque PR a au moins 1 commentaire de relecture | ☐ |
| T28 | Commits des deux membres dans `git log` | ☐ |
| T29 | Tag `v1.0` + release avec APK | ☐ |
| T30 | README avec 4 captures et résultats réels | ☐ |
| T31 | `Reponse-Evina-ITT3IR.md` présent | ☐ |
| T32 | Aucun fichier interdit versionné | ☐ |

> **ASTUCE** — Pour T30, les captures doivent être **lisibles** : augmentez la taille de police de
> l'émulateur si besoin, et évitez les captures avec la barre de notifications.

---

## 14. Dépannage : les erreurs qu'on rencontre vraiment

### 14.1 Python / environnement

**`python` ouvre le Microsoft Store**
→ Python n'est pas dans le PATH. Réinstallez depuis python.org en cochant « Add python.exe to PATH »,
ou utilisez `py -3.12`.

**`L'exécution de scripts est désactivée sur ce système` (PowerShell)**
→ `Set-ExecutionPolicy -Scope CurrentUser -ExecutionPolicy RemoteSigned`, répondre `O`, relancer
l'activation. Alternative : `cmd` + `.venv\Scripts\activate.bat`.

**`ModuleNotFoundError: No module named 'pandas'` (alors que pip install a réussi)**
→ Le venv n'est pas activé, ou pip a installé ailleurs. Vérifiez que le prompt commence par
`(.venv)` et que `python -c "import sys; print(sys.executable)"` pointe vers `.venv`.

**`pip` très lent / `SSL certificate problem`**
→ Réseau universitaire filtré. Réessayez plus tard, ou utilisez un partage de connexion. En dernier
recours : `pip install --trusted-host pypi.org --trusted-host files.pythonhosted.org -r requirements.txt`.

**`UnicodeDecodeError` au chargement du dataset**
→ `encoding="latin-1"` dans `read_csv`.

**`FileNotFoundError: SMSSpamCollection`**
→ Le fichier est dans `ml/data/` et s'appelle exactement `SMSSpamCollection` (sans `.txt`).
`Test-Path ml/data/SMSSpamCollection` doit afficher `True`.

**`InconsistentVersionWarning` (joblib)**
→ Modèle entraîné avec une autre version de scikit-learn. Réentraînez dans le venv courant, et
utilisez le **même** `requirements.txt` sur les deux machines.

**`MemoryError` ou entraînement très long**
→ Rare avec 5 574 SMS. Fermez les autres applications ; vérifiez que vous n'avez pas mis
`ngram_range=(1, 5)` ou `min_df=1` par erreur.

### 14.2 API / réseau

**`[Errno 10048] address already in use`**
→ `netstat -ano | findstr :8000` puis `taskkill /PID <pid> /F`. Ou `--port 8001`.

**`uvicorn : commande introuvable`**
→ venv non activé, ou `uvicorn` non installé : `pip install -r requirements.txt`.
Vous pouvez aussi lancer `python -m uvicorn main:app --reload`.

**Le navigateur du PC affiche l'API mais l'émulateur non**
→ uvicorn doit écouter sur `0.0.0.0` (pas `127.0.0.1`), et le pare-feu Windows doit autoriser
Python sur les réseaux privés.

**`CLEARTEXT communication to 10.0.2.2 not permitted`**
→ `android:networkSecurityConfig="@xml/network_security_config"` manquant dans le Manifest, ou
domaine absent du fichier XML.

**`Failed to connect to /10.0.2.2:8000`**
→ API arrêtée, mauvais port, ou `BASE_URL` sans `/` final. Testez
`http://localhost:8000/api/sante` sur le PC.

**`HTTP 404` sur `/api/analyser`**
→ Annotation avec slash initial (`@POST("/api/analyser")`) combinée à une `BASE_URL` qui finit par
`/` : il ne faut **pas** de slash initial.

**`HTTP 422` alors que le texte semble correct**
→ Le texte est vide après `trim()`, ou dépasse 1000 caractères, ou le JSON est mal formé
(guillemets, accents). Testez le même corps dans Swagger.

**La réponse affiche `probabilite_spam = 0` ou une confiance absurde**
→ `@SerializedName("probabilite_spam")` manquant dans `ReponseAnalyse`, ou mauvais nom de champ
côté API.

### 14.3 Android / Gradle

**`Unresolved reference: retrofit`**
→ Entrées manquantes dans `gradle/libs.versions.toml` (voir §8.1). Sync après modification.

**`Could not find androidx.lifecycle:lifecycle-viewmodel:2.11.0`**
→ Version inexistante : mettez `2.8.7` (ou la version proposée par l'IDE) pour `viewmodel` et
`livedata`.

**`Could not resolve com.android.tools.build:gradle` / Sync infini**
→ Pas de connexion, ou proxy. Vérifiez le réseau, `File → Invalidate Caches / Restart`, puis
`Build → Clean Project`.

**`SDK location not found`**
→ `local.properties` manquant (normal sur une nouvelle machine). Android Studio le régénère à
l'ouverture ; sinon, `File → Project Structure → SDK Location`.

**`Minimum supported Gradle version is ...`**
→ Le wrapper et le plugin AGP ne correspondent pas. Laissez Android Studio proposer la mise à jour
du wrapper, ou créez le projet avec la version par défaut de votre IDE.

**`Cannot resolve symbol 'R'`**
→ `Build → Clean Project` puis `Rebuild Project`. Vérifiez aussi le namespace/package.

**`InflateException` / `Resources$NotFoundException` au lancement**
→ Une ressource référencée n'existe pas (`@drawable/ic_...`, `@color/...`, `@string/...`). Ouvrez
le layout, Android Studio souligne en rouge.

**`Apostrophe not preceded by \`**
→ Échappez `'` en `\'` dans `strings.xml`, ou utilisez `’`.

**`Manifest merger failed` / « Default activity not found »**
→ `android:exported="true"` manquant sur l'activity de lancement, ou `android:name` ne correspond
plus au package après déplacement de `MainActivity`.

**L'app s'ouvre mais l'écran est blanc**
→ `setContentView` pointe vers un layout vide, ou une exception silencieuse. Regardez **Logcat**
(filtre `AndroidRuntime`), pas seulement l'écran.

**`Only the original thread that created a view hierarchy can touch its views`**
→ Vous mettez à jour l'UI depuis un thread de fond. Utilisez `runOnUiThread` ou `LiveData` (comme
dans le TP).

**L'émulateur n'a pas Internet**
→ Lancez l'émulateur avec `-dns-server 8.8.8.8`, ou redémarrez-le. L'accès à `10.0.2.2` ne dépend
pas d'Internet, seulement de l'hôte.

**L'émulateur refuse de démarrer (virtualisation)**
→ Activez VT-x/AMD-V dans le BIOS, installez WHPX (Windows) ou HAXM, et choisissez une image
`x86_64`.

**Le clavier recouvre le bouton Analyser**
→ C'est prévu : `windowSoftInputMode="adjustResize"` + `NestedScrollView`. Faites défiler.

### 14.4 Git / GitHub

**`Updates were rejected because the remote contains work...`**
→ Vous n'avez pas `pull`. `git pull --rebase origin <branche>`, résolvez, puis `push`.

**`fatal: not a git repository`**
→ Vous n'êtes pas dans le dossier du dépôt. `cd C:\Users\Poupou\SpamGuard`, puis `git status`.

**`Please tell me who you are`**
→ `git config --global user.name` et `user.email` manquants.

**Conflit à l'étape 6**
→ Voir §11.5. Ne supprimez pas les fichiers, fusionnez, `git add .`, `git commit`.

**`<<<<<<<` dans le code après un merge**
→ Marqueurs non résolus. Ouvrez chaque fichier, gardez la bonne combinaison, supprimez les
marqueurs, recompilez.

**`Permission denied (publickey)`**
→ Vous utilisez SSH sans clé configurée. Utilisez HTTPS (c'est le cas du dépôt) et connectez-vous
via Git Credential Manager, ou ajoutez une clé SSH à GitHub.

**`Authentication failed` / mot de passe refusé**
→ GitHub n'accepte plus le mot de passe. Utilisez un **token** (Settings → Developer settings →
Personal access tokens) comme mot de passe, ou `gh auth login`.

**`warning: LF will be replaced by CRLF`**
→ Normal sous Windows (`core.autocrlf`). Ne commitez pas de conversion massive. Ignorez.

**J'ai commité `.venv` / `build/`**
→ `git rm -r --cached .venv`, vérifiez `.gitignore`, puis commit. L'historique garde les fichiers :
si le dépôt est déjà poussé, prévenez le professeur plutôt que de réécrire l'historique.

**`fatal: refusing to merge unrelated histories`**
→ Dépôts initialisés séparément. `git merge origin/develop --allow-unrelated-histories`, ou
repartez d'un clone propre.

**`gh: command not found`**
→ Facultatif. Tout se fait via le site GitHub (Settings, Releases, PR).

---

## 15. Questions de cours : réponses rédigées

> **ATTENTION** — Remplacez les chiffres par **vos** résultats et reformulez avec vos mots. Le but
> est de comprendre, pas de réciter.

### 15.1 Un modèle qui répond toujours `ham`

Sur 5 574 messages, environ **13 %** sont des spams, donc environ **87 %** sont des `ham`.
Un modèle qui répond toujours `ham` aurait une exactitude d'environ **86,6 %** (4 827 / 5 574).

L'exactitude seule est trompeuse parce que le dataset est **déséquilibré** : la classe majoritaire
écrase tout. Ce modèle n'attrape **aucune** arnaque — son rappel spam est **0** — et pourtant il
« score » 86,6 %. Il donne l'illusion d'être bon. C'est pourquoi on regarde :

- la **matrice de confusion** (combien de FN ?) ;
- la **précision** et le **rappel** de la classe spam ;
- le **F1**, qui pénalise un modèle déséquilibré ;
- éventuellement le **PR-AUC** ou le **balanced accuracy**.

Conclusion : sur un problème déséquilibré, l'exactitude est une métrique de confort, pas une preuve
de qualité.

### 15.2 Faux positif ou faux négatif : lequel est le plus grave ?

Pour un filtre anti-arnaque, le **faux négatif** est le plus grave : une arnaque classée « message
fiable » passe, et l'utilisateur peut perdre de l'argent, communiquer un code PIN ou cliquer sur un
lien malveillant. Le faux positif (message légitime signalé comme spam) est gênant — l'utilisateur
est alerté à tort, peut perdre confiance et ignorer les alertes — mais il ne cause pas directement
de perte financière.

Il faut donc **surveiller en priorité le rappel (recall) de la classe spam**, tout en gardant un œil
sur la précision pour que les alertes restent crédibles. En pratique :

- viser un rappel élevé (par exemple ≥ 0,95) ;
- imposer un plancher de précision (par exemple ≥ 0,90) pour éviter le « tout spam » ;
- arbitrer avec le **F1** ;
- éventuellement **baisser le seuil** de décision sous 0,5 (le modèle déclare spam plus facilement)
  et mesurer le compromis sur le jeu de test ;
- présenter les deux chiffres dans l'application (c'est le rôle de l'écran « À propos du modèle »).

On peut aussi ponderer les erreurs : `class_weight="balanced"` (déjà utilisé) ou une matrice de
coûts qui pénalise davantage les FN.

### 15.3 L'historique après fermeture complète de l'application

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
Firebase, mais Attention aux conflits et à la confidentialité des SMS.

### 15.4 Test d'un SMS d'arnaque en français

Exemple testé : « Félicitations ! Vous avez gagné 500 000 FCFA. Cliquez sur ce lien pour réclamer
votre prix avant ce soir. » Résultat observé : **souvent `ham` (message fiable)**, avec une
probabilité faible.

Explication : le modèle a appris des **mots anglais** (`win`, `claim`, `prize`, `urgent`, `free`).
Le TF-IDF ne reconnaît presque aucun mot français : le vecteur est quasi vide, et le classifieur
retombe près de sa fréquence de base (majorité de `ham`). C'est un cas de **décalage de domaine**
(domain shift) et de **vocabulaire hors domaine** (out-of-vocabulary).

Pistes d'amélioration, par ordre de coût :

1. **Règles complémentaires** avant/après le modèle : mots-clés français (`gagné`, `FCFA`, `cliquez`,
   `code PIN`, `urgent`, `compte suspendu`, `frais`), liens raccourcis, numéros surtaxés. Hybride
   règles + modèle.
2. **Traduire** le SMS en anglais avant l'analyse (API de traduction), puis appliquer le modèle.
3. **Constituer un dataset français** (collecte annotée, messages synthétiques réalistes) et
   réentraîner ou faire du transfert d'apprentissage.
4. **Fine-tuner** un modèle multilingue (par ex. un petit transformer) — plus lourd, hors scope du TP.

Limite éthique à assumer : l'application ne doit pas promettre une détection parfaite. L'écran
« À propos du modèle » et les conseils de sécurité rappellent que le verdict est une **aide**, pas
une garantie.

---

## 16. Bonus (et ce qu'il ne faut PAS faire)

### 16.1 Les bonus rentables (par ordre de priorité)

1. **Historique persistant en SQLite** — répond directement à la question 5, réutilise un TP connu,
   et se voit tout de suite en démo. C'est le meilleur bonus.
2. **Couche de règles françaises** — quelques mots-clés + liens + numéros, exécutés avant le modèle
   ou en fusion. Résout la limite montrée en démo, sans réentraînement.
3. **Seuil réglable / probabilité affichée** — un `SeekBar` de seuil, ou simplement expliquer le
   compromis précision/rappel dans « À propos ».
4. **Mode sombre propre** — un `values-night/themes.xml` cohérent (au lieu de le supprimer).
5. **Accessibilité** — `contentDescription` sur les icônes, tailles de texte, contraste.
6. **Tests instrumentés** — un test Espresso qui vérifie l'affichage de la carte.
7. **CI GitHub Actions** — lancer `python ml/train.py` et les tests à chaque push (attention au
   temps de build).
8. **Vidéo de démonstration** (30–60 s) — très appréciée en soutenance, mais ne remplace pas l'APK.

### 16.2 Les bonus risqués (à ne tenter qu'après le MVP)

| Bonus | Risque | Conseil |
|---|---|---|
| Modèle **TFLite** dans l'app | La conversion scikit-learn → TFLite n'est pas directe ; il faut souvent réentraîner en TensorFlow/Keras | Gardez l'API ; faites-le seulement si vous avez 2 séances d'avance |
| Lire les SMS automatiquement (`READ_SMS`) | Permission sensible, politique Google Play restrictive, gestion de la vie privée | Utilisez le partage (`ACTION_SEND`) ou le presse-papiers, comme le TP |
| Firebase Auth + Firestore | Configuration longue, quotas, conflits de synchronisation | Optionnel ; ne cassez pas le mode local |
| Déploiement cloud de l'API | Coût, sécurité, latence, compte à créer | Un `ngrok` ou un hébergement gratuit suffit pour une démo, mais ce n'est pas exigé |
| Refonte du design | Temps | Le design du sujet est déjà noté ; polissez-le, ne le réinventez pas |

### 16.3 Ce qu'il ne faut surtout pas faire

- **Tout mettre dans `main` en un seul commit** : la contribution individuelle devient illisible.
- **Copier le code sans comprendre** : la soutenance comporte des questions.
- **Commit `.venv`, `build/`, `local.properties`, un keystore, un mot de passe**.
- **Inventer les métriques** dans le README : le professeur peut relancer `train.py`.
- **Modifier le dataset** pour améliorer les chiffres sans le dire.
- **Présenter un historique persistant** sans l'avoir testé après un vrai kill du processus.
- **Dire que le modèle détecte le français** : c'est faux, et c'est justement l'intérêt de la
  discussion.

---

## 17. Organisation, rôles, planning, Git au quotidien

### 17.1 Planning des trois séances (2 h chacune)

| Séance | Durée | A | B | Fin de séance |
|---|---|---|---|---|
| 1 | 20 min | Étape 0 : dépôt, venv, dataset, projet Android | Rejoint le dépôt, clone, venv | `develop` en place |
| 1 | 45 min | Étape 1 : modèle | Prépare l'écran d'analyse (ressources, layouts) | PR ML mergée |
| 1 | 30 min | Étape 2 : API | Continue les layouts | API qui tourne |
| 1 | 25 min | Tests API + PR | Tests Gradle + commits | Deux PR ouvertes |
| 2 | 40 min | Relit B, prépare l'historique | Étape 3 : réseau | Logcat SUCCES |
| 2 | 50 min | Étape 5 : historique | Étape 4 : écran d'analyse | Écrans visibles |
| 2 | 30 min | Corrige, teste | Corrige, teste | Deux PR prêtes |
| 3 | 45 min | Merge historique | Étape 6 : écran modèle | Conflits à résoudre |
| 3 | 30 min | Aide à la résolution, relit | Résout les 3 conflits | `develop` stable |
| 3 | 30 min | Release, README | Captures, `Reponse-Evina-ITT3IR.md` | Tag + APK |
| 3 | 15 min | Répétition démo | Répétition démo | Prêts |

> **ASTUCE** — Le sujet prévoit que B code l'étape 3 **pendant** les étapes 1–2 de A. Si vous
> attendez, vous perdez 45 minutes. Le contrat d'API (§7.1) suffit à B pour avancer.

### 17.2 Répartition exacte (à mettre dans la fiche projet)

| Tâche | A | B | Preuve dans Git |
|---|---|---|---|
| Dépôt, branches, invitation | ✔ | | commit `chore:` + settings |
| Environnement Python, dataset | ✔ | | commit `chore:` |
| Modèle + évaluation | ✔ | | PR `feature/ml-training` |
| API FastAPI | ✔ | | PR `feature/api` |
| Couche réseau Android | | ✔ | PR `feature/android-network` |
| Écran d'analyse | | ✔ | PR `feature/android-analyse` |
| Écran historique | ✔ | | PR `feature/android-historique` |
| Écran modèle | | ✔ | PR `feature/android-modele` |
| Conflits | | ✔ | commit `merge:` |
| Relectures croisées | ✔ | ✔ | commentaires de PR |
| README, captures, release | ✔ | ✔ | PR `Release v1.0` |

### 17.3 Le rituel Git de chaque début de séance

```bash
git checkout develop
git pull
git checkout -b feature/ma-tache
```

Et à chaque fin de séance :

```bash
git add .
git status                 # relire ce qui va être commité
git commit -m "feat(scope): description courte"
git push -u origin feature/ma-tache
```

### 17.4 Convention de commits (simple et lisible)

| Préfixe | Usage | Exemple |
|---|---|---|
| `feat` | nouvelle fonctionnalité | `feat(ml): entraînement TF-IDF` |
| `fix` | correction de bug | `fix(android): corrige l'URL de l'API` |
| `docs` | documentation | `docs: ajoute le tableau des résultats` |
| `chore` | structure, config | `chore: ajoute le .gitignore` |
| `merge` | fusion | `merge: résout les conflits du menu` |

Un commit = **une idée**. Évitez `update`, `modifs`, `test`, `final`.

### 17.5 Modèle de Pull Request

```markdown
## Objectif
Implémente l'écran d'analyse (étape 4).

## Changements
- activity_main.xml, colors, themes, strings, drawables
- MainActivity : états CHARGEMENT/SUCCES/ERREUR

## Tests effectués
- [x] Chip Arnaque → carte rouge > 90 %
- [x] Chip Normal → carte verte
- [x] API coupée → Snackbar + Réessayer

## Captures
(optionnel)

Closes #4
```

### 17.6 Check-list de relecture (pour l'autre membre)

- [ ] Le code compile chez moi, après un `git pull` propre.
- [ ] Les tests annoncés dans la PR sont reproductibles.
- [ ] Aucun secret, `.venv`, `build/`, `local.properties` ajouté.
- [ ] Les noms respectent le sujet (`probabiliteSpam`, `AnalyseRepository`, etc.).
- [ ] Les états CHARGEMENT/SUCCES/ERREUR sont tous gérés.
- [ ] Au moins un commentaire utile laissé sur la PR.

### 17.7 Le script de démonstration (5 minutes)

1. **(30 s)** Présenter le problème et les utilisateurs (vos parents, le grand public).
2. **(30 s)** Montrer l'architecture au tableau : téléphone → API → modèle.
3. **(1 min)** Coller un SMS d'arnaque anglais → carte rouge + confiance + conseil.
4. **(30 s)** Coller un SMS normal → carte verte.
5. **(30 s)** Historique : 3 analyses, puis vider.
6. **(1 min)** « À propos du modèle » : métriques, comparaison des deux modèles, F1.
7. **(30 s)** Montrer la limite : SMS français mal classé, et expliquer pourquoi.
8. **(30 s)** Git : branches, PR relues, conflit résolu, release avec APK.

### 17.8 Ce que le professeur regarde (grille implicite)

| Critère | Poids | Où le voir |
|---|---|---|
| Fonctionnalité de bout en bout | élevé | démo + APK |
| Qualité du modèle et évaluation honnête | élevé | `metrics.json`, README, `Reponse-Evina-ITT3IR.md` |
| Architecture MVVM et propreté du code | moyen | packages, Repository, ViewModel, états |
| Interface Material 3 | moyen | captures, démo |
| Git en binôme (branches, PR, issues, commits) | élevé | onglet Insights/Network, PR |
| Documentation et reproductibilité | moyen | README, GUIDE, instructions APK |
| Réponses de cours et recul critique | moyen | `Reponse-Evina-ITT3IR.md`, oral |

---

## 18. Annexes

### 18.1 Commandes Git essentielles

```bash
# Voir où on en est
git status
git branch
git log --oneline --graph --all -20

# Synchroniser
git checkout develop
git pull

# Nouvelle branche
git checkout -b feature/ma-tache

# Enregistrer
git add .
git commit -m "feat(scope): message"

# Publier
git push -u origin feature/ma-tache

# Récupérer develop dans sa branche
git fetch origin
git merge origin/develop

# Annuler un merge en cours
git merge --abort

# Voir les différences
git diff
git diff --staged

# Supprimer une branche locale déjà mergée
git branch -d feature/ma-tache
```

### 18.2 Glossaire de survie

| Terme | Définition |
|---|---|
| **APK** | Le fichier installable de l'application Android. |
| **Gradle** | L'outil de compilation Android ; « Sync » = télécharger les dépendances et configurer le projet. |
| **AGP** | Android Gradle Plugin, la version du plugin Gradle pour Android. |
| **Manifest** | Le fichier qui déclare les activités, permissions et réglages de l'app. |
| **Activity** | Un écran Android. |
| **Layout** | Le fichier XML qui décrit l'interface. |
| **Drawable** | Une ressource graphique (icône, forme, dégradé). |
| **Namespace `app:`** | Préfixe des attributs des bibliothèques AndroidX/Material. |
| **`findViewById`** | Retrouve une vue par son `android:id`. |
| **`LiveData`** | Donnée observable, compatible avec le cycle de vie. |
| **`ViewModel`** | Objet qui garde l'état d'un écran et survit aux rotations. |
| **Singleton** | Classe dont il n'existe qu'une seule instance (ici, le Repository). |
| **Callback** | Fonction appelée quand un travail asynchrone se termine. |
| **`enqueue`** | Exécute l'appel réseau en arrière-plan et prévient le callback. |
| **Sérialisation** | Convertir un objet Java en JSON (ou l'inverse : désérialisation). |
| **Keystore** | Fichier contenant la clé de signature de l'APK. |
| **Release** | Version publiée sur GitHub, avec un tag et des fichiers (APK). |
| **PR (Pull Request)** | Demande de fusion d'une branche, avec revue de code. |
| **Issue** | Tâche ou bug suivi dans GitHub. |
| **Tag** | Étiquette sur un commit (ici `v1.0`). |

### 18.3 Check-list finale (à imprimer)

**Dépôt**
- [ ] `main` + `develop` + 6 branches `feature/*`
- [ ] 4–6 PR mergées, chacune relue
- [ ] Issues fermées
- [ ] Tag `v1.0` + release avec APK
- [ ] Commits des deux membres

**Code**
- [ ] `ml/train.py` reproductible, `metrics.json` versionné
- [ ] `api/main.py` démarre, 6 tests API passent
- [ ] `android/` compile, 3 écrans fonctionnels
- [ ] États CHARGEMENT / SUCCES / ERREUR gérés partout
- [ ] Aucun secret, `.venv`, `build/`, `local.properties`

**Documentation**
- [ ] README avec installation, résultats réels, 4 captures, auteurs
- [ ] `Reponse-Evina-ITT3IR.md` avec les 4 sections
- [ ] `GUIDE.md` conservé (bonus de clarté)
- [ ] Instructions APK claires

**Démo**
- [ ] Émulateur prêt, API lancée, 3 SMS de test préparés
- [ ] Démo répétée à deux, en 5 minutes
- [ ] Chacun sait expliquer l'architecture, les métriques et le conflit Git

### 18.4 Modèle d'issue

```markdown
## Objectif
Implémenter l'écran historique (étape 5 du sujet).

## Tâches
- [ ] item_analyse.xml
- [ ] activity_historique.xml + menu_historique.xml
- [ ] AnalyseAdapter (ListAdapter + DiffUtil)
- [ ] HistoriqueActivity
- [ ] Entrée de menu + Manifest

## Critère de done
3 analyses visibles, bouton Tout effacer fonctionnel, état vide affiché.

## Assigné à
A
```

### 18.5 Le mot de la fin

Vous n'avez pas besoin d'être excellents en Android pour réussir ce TP : vous avez besoin d'être
**méthodiques**. Une étape, une branche, un test, une PR. Si quelque chose casse, revenez à la
dernière étape verte et relisez le §14. Le jour de la soutenance, votre dépôt racontera une
histoire : celle de deux étudiants qui ont construit, testé et compris leur application.

Bon courage — et montrez fièrement le résultat à vos parents.




### Vérification avant chaque publication

Avant de pousser une modification, vérifier les fichiers concernés avec `git status`, contrôler les changements avec `git diff` et s'assurer que les tests associés sont correctement exécutés.