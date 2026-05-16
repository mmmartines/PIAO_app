package adapters;

import android.content.Context;
import android.support.v7.widget.RecyclerView;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import com.example.tads.piao.R;

import java.util.List;

public class ItinerarioAdapter extends RecyclerView.Adapter<ItinerarioAdapter.RuasViewHolder>{
    protected static final String TAG = "recyclerView";
    private final List<Rua> ruas;
    private final Context context;

    public ItinerarioAdapter(Context context, List<Rua> ruas, RuaOnClickListener onClickListener){
        this.context = context;
        this.ruas = ruas;
        this.onClickListener = onClickListener;
    }

    private final RuaOnClickListener onClickListener;
    public interface RuaOnClickListener{
        public void onClickRua(View view, int idx);
    }

    @Override
    public RuasViewHolder onCreateViewHolder(ViewGroup viewGroup, int viewType){
        //Este método cria uma subclasse de RecyclerView.ViewHolder
        //Infla a view do layout
        View view = LayoutInflater.from(context).inflate(R.layout.adapter_itinerario, viewGroup, false);
        //Cria a classe do ViewHolder
        RuasViewHolder holder = new RuasViewHolder(view);
        return holder;
    }

    @Override
    public void onBindViewHolder(final RuasViewHolder holder, final int position){
        //Este método recebe o índice do elemento, e atualiza as views que estão dentro do ViewHolder
        Rua c = ruas.get(position);
        //Atualiza os valores nas views
        holder.nomeRua.setText(c.getNome());
        //Click
        if(onClickListener != null){
            holder.itemView.setOnClickListener(new View.OnClickListener(){
                @Override
                public void onClick(View v){
                    //Chama o listener para informar que clicou no Rua
                    onClickListener.onClickRua(holder.view, position);
                }
            });
        }
    }

    @Override
    public int getItemCount(){
        return this.ruas != null ? this.ruas.size() : 0;
    }

    public static class RuasViewHolder extends RecyclerView.ViewHolder{
        TextView nomeRua;
        private final View view;

        public RuasViewHolder(View view){
            super(view);
            this.view = view;
            //Cria as views para salvar no ViewHolder
            nomeRua = (TextView) view.findViewById(R.id.nomeRua);
        }
    }
}