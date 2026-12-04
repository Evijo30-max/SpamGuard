package com.supptic.spamguard.data;

import android.content.Context;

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
    private volatile ModeleLocal modeleLocal;

    public static synchronized AnalyseRepository getInstance() {
        if (instance == null) instance = new AnalyseRepository();
        return instance;
    }

    public LiveData<List<Analyse>> getHistorique() {
        return historique;
    }

    public void analyser(Context context, String texte, Rappel<ReponseAnalyse> rappel) {
        final String message = texte;
        executer(api.analyser(new RequeteAnalyse(message)), resultat -> {
            if (resultat.etat == Resultat.Etat.SUCCES) {
                enregistrer(message, resultat.donnees);
                rappel.surResultat(resultat);
            } else {
                // Fallback hors-ligne : le modèle embarqué donne le même verdict que l'API.
                try {
                    ReponseAnalyse locale = local(context).analyser(message);
                    enregistrer(message, locale);
                    rappel.surResultat(Resultat.succes(locale));
                } catch (Exception e) {
                    rappel.surResultat(resultat);
                }
            }
        });
    }

    public void infosModele(Context context, Rappel<InfosModele> rappel) {
        executer(api.infosModele(), resultat -> {
            if (resultat.etat == Resultat.Etat.SUCCES) {
                rappel.surResultat(resultat);
            } else {
                try {
                    rappel.surResultat(Resultat.succes(local(context).getInfos()));
                } catch (Exception e) {
                    rappel.surResultat(resultat);
                }
            }
        });
    }

    public void viderHistorique() {
        historique.setValue(new ArrayList<>());
    }

    private void enregistrer(String texte, ReponseAnalyse reponse) {
        List<Analyse> liste = new ArrayList<>(historique.getValue());
        liste.add(0, new Analyse(texte, reponse));
        historique.setValue(liste);
    }

    private ModeleLocal local(Context context) {
        if (modeleLocal == null) {
            modeleLocal = ModeleLocal.get(context.getApplicationContext());
        }
        return modeleLocal;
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
