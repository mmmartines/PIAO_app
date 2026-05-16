package adapters;

import android.content.Context;
import android.support.v7.widget.RecyclerView;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import com.example.tads.piao.R;

import java.util.List;

public class LinhaAdapter extends RecyclerView.Adapter<LinhaAdapter.LinhasViewHolder>{
    protected static final String TAG = "recyclerView";
    private final List<Linha> linhas;
    private final Context context;

    public LinhaAdapter(Context context, List<Linha> linhas, LinhaOnClickListener onClickListener, LinhaOnLongClickListener onLongClickListener){
        this.context = context;
        this.linhas = linhas;
        this.onClickListener = onClickListener;
        this.onLongClickListener = onLongClickListener;
    }

    private final LinhaOnClickListener onClickListener;
    public interface LinhaOnClickListener{
        public void onClickLinha(View view, int idx);
    }

    private final LinhaOnLongClickListener onLongClickListener;
    public interface LinhaOnLongClickListener{
        public void onClickLinha(View view, int idx);
    }

    @Override
    public LinhasViewHolder onCreateViewHolder(ViewGroup viewGroup, int viewType){
        //Este método cria uma subclasse de RecyclerView.ViewHolder
        //Infla a view do layout
        View view = LayoutInflater.from(context).inflate(R.layout.adapter_linha, viewGroup, false);
        //Cria a classe do ViewHolder
        LinhasViewHolder holder = new LinhasViewHolder(view);
        return holder;
    }

    @Override
    public void onBindViewHolder(final LinhasViewHolder holder, final int position){
        //Este método recebe o índice do elemento, e atualiza as views que estão dentro do ViewHolder
        if(linhas.size() > 0) {
            Linha c = linhas.get(position);
            //Atualiza os valores nas views
            holder.tNome.setText(c.getNome());
            if (c.getFavorito())
                holder.img.setImageResource(android.support.design.R.drawable.abc_btn_rating_star_on_mtrl_alpha);
            else
                holder.img.setImageResource(android.support.design.R.drawable.abc_btn_rating_star_off_mtrl_alpha);

            //Click
            if (onClickListener != null) {
                holder.itemView.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        //Chama o listener para informar que clicou no Linha
                        onClickListener.onClickLinha(holder.view, position);
                    }
                });
            }

            //LongClick
            if (onLongClickListener != null) {
                holder.itemView.setOnLongClickListener(new View.OnLongClickListener() {
                    @Override
                    public boolean onLongClick(View view) {
                        //Chama o listener para informar que clicou no Linha
                        onLongClickListener.onClickLinha(holder.view, position);
                        return true;
                    }
                });
            }
        }else{
            holder.tNome.setText("Você não possui linhas favoritas");
        }
    }

    @Override
    public int getItemCount(){
        return this.linhas != null ? this.linhas.size() : 0;
    }

    public static class LinhasViewHolder extends RecyclerView.ViewHolder{
        TextView tNome;
        ImageView img;
        //ProgressBar progress;
        private final View view;

        public LinhasViewHolder(View view){
            super(view);
            this.view = view;
            //Cria as views para salvar no ViewHolder
            tNome = (TextView) view.findViewById(R.id.tNome);
            img = (ImageView) view.findViewById(R.id.img);
            //progress = (ProgressBar) view.findViewById(R.id.progress);
        }
    }
}