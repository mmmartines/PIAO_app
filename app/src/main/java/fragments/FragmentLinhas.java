package fragments;

import android.app.Fragment;
import android.content.Context;
import android.os.Bundle;
import android.support.v7.widget.DefaultItemAnimator;
import android.support.v7.widget.LinearLayoutManager;
import android.support.v7.widget.RecyclerView;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import com.example.tads.piao.MainActivity;
import com.example.tads.piao.R;

import java.util.List;

import adapters.Linha;
import adapters.LinhaAdapter;

public class FragmentLinhas extends Fragment {
    private RecyclerView recyclerView;
    private List<Linha> linhas;
    private Context context;
    private TextView semLinhas;

    public void setLinha(Linha linha){
        this.linhas = linha.getLinhas();
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_linhas, container, false);

        semLinhas = (TextView) view.findViewById(R.id.semLinhas);
        if(linhas.size() == 0){
            semLinhas.setVisibility(View.VISIBLE);
        }

        return view;
    }

    @Override
    public void onViewCreated(View view, Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        context = getActivity();


        //recyclerView = (RecyclerView) getActivity().findViewById(R.id.recyclerView);
        recyclerView = (RecyclerView) view.findViewById(R.id.recyclerView);
        //Permite ao RecyclerView ter o mesmo comportamento do ListView, organizando as views na vertical ou horizontal
        //outras opções: GridLayoutManager e StaggeredGridLayoutManager
        recyclerView.setLayoutManager(new LinearLayoutManager(context));
        //Adiciona as animações
        recyclerView.setItemAnimator(new DefaultItemAnimator());
        recyclerView.setHasFixedSize(true);
        //Adiciona o AdapterLinha à RecyclerView
        recyclerView.setAdapter(new LinhaAdapter(context, linhas, this.onClickLinha(), this.onLongClickLinha()));
    }

    private MainActivity m;
    public void setMain(MainActivity m){
        this.m = m;
    }
    //OnClickLinha
    private LinhaAdapter.LinhaOnClickListener onClickLinha(){
        return new LinhaAdapter.LinhaOnClickListener(){
            @Override
            public void onClickLinha(View view, int idx){
                Linha obj = linhas.get(idx);
                Toast.makeText(getActivity().getBaseContext(), obj.getNome(), Toast.LENGTH_SHORT).show();

                //m.construirRota(obj);
                m.abrirItinerario(obj);
            }
        };
    }
    //OnLongClickLinha
    private LinhaAdapter.LinhaOnLongClickListener onLongClickLinha(){
        return new LinhaAdapter.LinhaOnLongClickListener(){
            @Override
            public void onClickLinha(View view, int idx){
                Linha obj = linhas.get(idx);
                Toast.makeText(getActivity().getBaseContext(), obj.getNome(), Toast.LENGTH_SHORT).show();

                //m.construirRota(obj);
                m.favoritar(obj);
            }
        };
    }


    /*@Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_recycler_view, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();
        if(id == R.id.action_linear_layout){
            //Troca o modo de visualização para lista
            recyclerView.setLayoutManager(new LinearLayoutManager(this));
            return true;
        }else if(id == R.id.action_grid_layout){
            //Troca o modo de visualização para Grid
            recyclerView.setLayoutManager(new GridLayoutManager(this, 2));
            return true;
        }
        return super.onOptionsItemSelected(item);
    }*/
}
