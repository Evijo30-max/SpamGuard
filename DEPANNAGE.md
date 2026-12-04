<!-- DÉPANNAGE RAPIDE — erreur « Serveur injoignable » -->

L'application fonctionne **sans serveur** : le modèle est embarqué dans l'APK (`assets/model.json`).
L'API FastAPI reste disponible mais elle est **optionnelle** : si elle est démarrée, elle est utilisée ;
sinon, l'application analyse directement le SMS avec le même modèle Naive Bayes.

## 1. Depuis la release GitHub (le plus simple)

1. Télécharge `SpamGuard-v1.0.apk` sur https://github.com/Evijo30-max/SpamGuard/releases/tag/v1.0
2. Installe-le sur ton téléphone Android (autorise « Sources inconnues »).
3. Ouvre l'appli, colle un SMS (ou utilise un exemple), appuie sur **Analyser le message**.

## 2. Depuis le dépôt (Android Studio)

1. `git clone https://github.com/Evijo30-max/SpamGuard.git`
2. Ouvre le dossier `android/` dans Android Studio.
3. **Run** sur un émulateur ou un téléphone.
4. Aucun `uvicorn` n'est nécessaire.

## 3. API optionnelle

```bash
python -m venv .venv
.venv\Scripts\pip install -r requirements.txt
cd api && ..\.venv\Scripts\python.exe -m uvicorn main:app --host 0.0.0.0 --port 8000
```

- Émulateur : l'API est joignable sur `10.0.2.2:8000`.
- Téléphone réel : `adb reverse tcp:8000 tcp:8000` + URL `http://127.0.0.1:8000/` dans `RetrofitClient.java`,
  ou remplace `10.0.2.2` par l'IP du PC dans `RetrofitClient.java` et `network_security_config.xml`.

L'application affiche « API connectée » ou « Mode hors-ligne » dans le menu (icône ℹ).

## 4. Vérifier que ça marche

- Rustine rouge « Arnaque probable » avec un SMS genre `WINNER!! You have won a cash prize...`
- Rustine verte « Message fiable » avec un SMS normal.
- Historique : au moins 3 analyses.
- Écran modèle : 98,7 % / 99,3 % / 91,3 % / 95,1 % et `Naive Bayes`.

Si l'API est arrêtée, les analyses doivent **quand même** fonctionner : c'est le mode hors-ligne.
