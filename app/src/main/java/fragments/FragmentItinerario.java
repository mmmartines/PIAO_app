package fragments;

import android.app.Fragment;
import android.content.Context;
import android.os.Bundle;
import android.support.design.widget.FloatingActionButton;
import android.support.design.widget.Snackbar;
import android.support.v7.widget.DefaultItemAnimator;
import android.support.v7.widget.LinearLayoutManager;
import android.support.v7.widget.RecyclerView;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import com.example.tads.piao.MainActivity;
import com.example.tads.piao.R;

import java.util.List;

import adapters.Itinerario;
import adapters.ItinerarioAdapter;
import adapters.Rua;

public class FragmentItinerario extends Fragment{
    private RecyclerView recyclerView;
    private List<Rua> ruas;
    private Context context;

    public void setItinerario(Itinerario itinerario){
        this.ruas = itinerario.getRuas();
    }
    
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_itinerario, container, false);

        FloatingActionButton fab = (FloatingActionButton) view.findViewById(R.id.fab);
        /*fab.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Snackbar.make(view, "Replace with your own action", Snackbar.LENGTH_LONG)
                        .setAction("Action", null).show();
            }
        });*/

        return view;
    }@Override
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
        //Adiciona o AdapterItinerario à RecyclerView
        recyclerView.setAdapter(new ItinerarioAdapter(context, ruas, this.onClickItinerario()));
    }

    private MainActivity m;
    public void setMain(MainActivity m){
        this.m = m;
    }
    //OnClickItinerario
    private ItinerarioAdapter.RuaOnClickListener onClickItinerario(){
        return new ItinerarioAdapter.RuaOnClickListener(){
            @Override
            public void onClickRua(View view, int idx){
                Rua obj = ruas.get(idx);
                Toast.makeText(getActivity().getBaseContext(), obj.getNome(), Toast.LENGTH_SHORT).show();
                m.falar(obj.getNome());

                //m.abrirItinerario(obj);
            }
        };
    }
}
