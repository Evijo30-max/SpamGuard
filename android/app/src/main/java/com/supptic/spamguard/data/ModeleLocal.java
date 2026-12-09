package com.supptic.spamguard.data;

import android.content.Context;

import com.google.gson.Gson;
import com.google.gson.annotations.SerializedName;
import com.supptic.spamguard.model.InfosModele;
import com.supptic.spamguard.model.ReponseAnalyse;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Classifieur local : exécute exactement le même modèle que l'API (TF-IDF 1-2 grams
 * + Naive Bayes), mais sans serveur. Les paramètres sont exportés depuis ml/train.py
 * dans android/app/src/main/assets/model.json.
 */
public class ModeleLocal {

    // Équivalent portable de (?u)\b\w\w+\b sans Pattern.UNICODE_CHARACTER_CLASS (non supporté sur Android)
    private static final Pattern MOTS = Pattern.compile("\\b[\\p{L}\\p{N}_]{2,}\\b");

    private static ModeleLocal instance;

    private final Map<String, Integer> vocabulaire;
    private final double[] idf;
    private final double[] logProbHam;
    private final double[] logProbSpam;
    private final double priorHam;
    private final double priorSpam;
    private final InfosModele infos;

    private ModeleLocal(Params p) {
        vocabulaire = new HashMap<>();
        for (Map.Entry<String, Integer> e : p.vocab.entrySet()) {
            vocabulaire.put(e.getKey().toLowerCase(Locale.ROOT), e.getValue());
        }
        idf = p.idf;
        logProbHam = p.featureLogProb[0];
        logProbSpam = p.featureLogProb[1];
        priorHam = p.classLogPrior[0];
        priorSpam = p.classLogPrior[1];
        Params.Metriques m = p.metrics;
        infos = new InfosModele(m.algorithme, m.exactitude, m.precisionSpam, m.rappelSpam,
                m.f1Spam, m.nbEntrainement, m.nbTest, m.dateEntrainement);
    }

    public static synchronized ModeleLocal get(Context context) {
        if (instance == null) {
            try (InputStream in = context.getAssets().open("model.json")) {
                Params p = new Gson().fromJson(new InputStreamReader(in, StandardCharsets.UTF_8), Params.class);
                instance = new ModeleLocal(p);
            } catch (IOException e) {
                throw new IllegalStateException("Modèle embarqué introuvable", e);
            }
        }
        return instance;
    }

    public InfosModele getInfos() {
        return infos;
    }

    /** Analyse un texte et renvoie le même format JSON que /api/analyser. */
    public ReponseAnalyse analyser(String texte) {
        String bas = texte == null ? "" : texte.toLowerCase(Locale.ROOT);
        Map<Integer, Double> tf = new HashMap<>();
        Matcher m = MOTS.matcher(bas);
        String motPrecedent = null;
        while (m.find()) {
            String mot = m.group();
            ajouter(tf, mot);
            if (motPrecedent != null) {
                ajouter(tf, motPrecedent + " " + mot);
            }
            motPrecedent = mot;
        }

        // TF-IDF puis normalisation L2 (identique à TfidfVectorizer de scikit-learn)
        Map<Integer, Double> vecteur = new HashMap<>();
        double norme = 0;
        for (Map.Entry<Integer, Double> e : tf.entrySet()) {
            int index = e.getKey();
            if (index < 0 || index >= idf.length) continue;
            double valeur = e.getValue() * idf[index];
            vecteur.put(index, valeur);
            norme += valeur * valeur;
        }
        norme = Math.sqrt(norme);
        if (norme > 0) {
            for (Map.Entry<Integer, Double> e : vecteur.entrySet()) {
                e.setValue(e.getValue() / norme);
            }
        }

        // MultinomialNB : score = log(prior) + somme(x_i * log(P(word_i | classe)))
        double scoreHam = priorHam;
        double scoreSpam = priorSpam;
        for (Map.Entry<Integer, Double> e : vecteur.entrySet()) {
            int index = e.getKey();
            scoreHam += e.getValue() * logProbHam[index];
            scoreSpam += e.getValue() * logProbSpam[index];
        }

        double pSpam = probabiliteSpam(scoreHam, scoreSpam);
        boolean spam = pSpam >= 0.5;
        return new ReponseAnalyse(spam, spam ? "spam" : "ham", Math.round(pSpam * 10000.0) / 10000.0);
    }

    private void ajouter(Map<Integer, Double> tf, String terme) {
        Integer index = vocabulaire.get(terme);
        if (index != null) {
            tf.put(index, tf.getOrDefault(index, 0d) + 1);
        }
    }

    private static double probabiliteSpam(double scoreHam, double scoreSpam) {
        double max = Math.max(scoreHam, scoreSpam);
        double eHam = Math.exp(scoreHam - max);
        double eSpam = Math.exp(scoreSpam - max);
        return eSpam / (eHam + eSpam);
    }

    // Structure du fichier exporté par ml/train.py (voir export_modele.py)
    private static class Params {
        String[] classes;
        Map<String, Integer> vocab;
        double[] idf;
        @SerializedName("class_log_prior")
        double[] classLogPrior;
        @SerializedName("feature_log_prob")
        double[][] featureLogProb;
        Metriques metrics;

        static class Metriques {
            String algorithme;
            double exactitude;
            @SerializedName("precision_spam")
            double precisionSpam;
            @SerializedName("rappel_spam")
            double rappelSpam;
            @SerializedName("f1_spam")
            double f1Spam;
            @SerializedName("nb_entrainement")
            int nbEntrainement;
            @SerializedName("nb_test")
            int nbTest;
            @SerializedName("date_entrainement")
            String dateEntrainement;
        }
    }
}
