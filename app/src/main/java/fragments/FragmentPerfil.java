package fragments;

import android.app.Fragment;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;

import com.example.tads.piao.R;
import com.example.tads.piao.Usuario;

public class FragmentPerfil extends Fragment{
    private EditText nome;
    private EditText cadastro;
    private EditText tipo;
    private Usuario u;

    public void setUsuario(Usuario u){
        this.u = u;
    }

//    private String n,c,t;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_perfil, container, false);

        nome = (EditText) view.findViewById(R.id.nome);
        cadastro = (EditText) view.findViewById(R.id.cadastro);
        tipo = (EditText) view.findViewById(R.id.tipo);

        if(u != null){
            nome.setText(u.getNome());
            cadastro.setText(u.getLogin());
            tipo.setText(u.getTipoCartao());
        }

//        if( savedInstanceState != null ) {
//            nome.setText(n);
//            cadastro.setText(c);
//            tipo.setText(t);
//        }

        return view;
    }

    /*
    //Não apaga os dados quando vira a tela
    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putString(n, nome.getText().toString());
        outState.putString(c, cadastro.getText().toString());
        outState.putString(t, tipo.getText().toString());

    }*/
}
