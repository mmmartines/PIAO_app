package adapters;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

public class Itinerario {
    private int id;
    private List<Rua> ruas = new ArrayList<>();
    private int idLinha;

    public List<Rua> getRuas(){
        return this.ruas;
    }

    public void setRuas(JSONArray vetor){
        JSONObject novo = null;
        try {
            novo = vetor.getJSONObject(0);

            this. id = novo.getInt("id");
            String[] nomeRuas = novo.getString("itinerario").split("; ");
            for (int i = 0; i < nomeRuas.length; i++){
                Rua r = new Rua(i, nomeRuas[i]);

                ruas.add(r);
            }
            this.idLinha = novo.getInt("idLinha");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public int getId() {
        return id;
    }

    public int getIdLinha() {
        return idLinha;
    }
}
