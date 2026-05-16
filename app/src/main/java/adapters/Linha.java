package adapters;


import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

public class Linha {
    private int id;
    private String nome;
    private int numero;
    private boolean favorito;
    private List<Linha> linhas = new ArrayList<>();
    private Itinerario itinerario;

    public Linha(){}

    private Linha(int id, String nome, int numero, boolean favorito){
        this.id = id;
        this.nome = nome;
        this.numero = numero;
        this.favorito = favorito;
    }

    public List<Linha> getLinhas(){
        //pegar do banco
        /*List<Linha> linhas = new ArrayList<>();
        linhas.add(new Linha("Linha 102 - SOHAB", true));
        linhas.add(new Linha("Linha 325 - Jardim Guarapuava", false));
        linhas.add(new Linha("Linha 50 - Vila A via Paraná", false));
        linhas.add(new Linha("Linha 70 - Cidade Nova", true));
        linhas.add(new Linha("Linha 65 - Universitária", false));*/
        return this.linhas;
    }

    public void setLinhas(JSONArray vetor){
        for (int i = 0; i < vetor.length(); i++){
            JSONObject novo = null;
            try {
                novo = vetor.getJSONObject(i);

                Linha l = new Linha(novo.getInt("id"), novo.getString("nome"), novo.getInt("numero"), novo.getBoolean("favorito")); //novo.getBoolean("favorito")
                linhas.add(l);
            } catch (Exception e) {
                e.printStackTrace();
            }
            //Toast.makeText(this, r.toString() , Toast.LENGTH_LONG).show();
        }
    }

    public int getId() {
        return id;
    }

    public String getNome(){
        return this.nome;
    }

    public boolean getFavorito(){
        return this.favorito;
    }

    public void setFavorito(boolean favorito){ this.favorito = favorito; }

    public int getNumero() {
        return numero;
    }

    public Itinerario getItinerario() {
        return itinerario;
    }

    public void setItinerario(Itinerario itinerario) {
        this.itinerario = itinerario;
    }
}
