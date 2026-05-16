package adapters;

public class Rua {
    private int id;
    private String nome;

    public Rua(int id, String nome){
        this.id = id;
        this.nome = nome;
    }

    public int getId() {
        return id;
    }

    public String getNome() {
        return nome;
    }
}