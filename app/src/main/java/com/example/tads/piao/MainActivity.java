package com.example.tads.piao;

import android.app.AlertDialog;
import android.app.FragmentManager;
import android.app.FragmentTransaction;
import android.app.ProgressDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.AsyncTask;
import android.os.Bundle;
import android.speech.tts.TextToSpeech;
import android.support.design.widget.FloatingActionButton;
import android.support.design.widget.NavigationView;
import android.support.design.widget.Snackbar;
import android.support.v4.view.GravityCompat;
import android.support.v4.widget.DrawerLayout;
import android.support.v7.app.ActionBarDrawerToggle;
import android.support.v7.app.AppCompatActivity;
import android.support.v7.widget.Toolbar;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.TextView;
import android.widget.Toast;

import com.google.android.gms.vision.Frame;

import org.apache.http.HttpResponse;
import org.apache.http.NameValuePair;
import org.apache.http.client.HttpClient;
import org.apache.http.client.entity.UrlEncodedFormEntity;
import org.apache.http.client.methods.HttpGet;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.impl.client.DefaultHttpClient;
import org.apache.http.message.BasicNameValuePair;
import org.apache.http.params.BasicHttpParams;
import org.apache.http.params.HttpConnectionParams;
import org.apache.http.params.HttpParams;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.Locale;

import adapters.Itinerario;
import adapters.Linha;
import fragments.FragmentItinerario;
import fragments.FragmentLinhas;
import fragments.FragmentMapa;
import fragments.FragmentMenuP;
import fragments.FragmentMenuS;
import fragments.FragmentPerfil;

public class MainActivity extends AppCompatActivity implements NavigationView.OnNavigationItemSelectedListener, TextToSpeech.OnInitListener {
    private final String IP = "192.168.1.102"; //192.168.11.165
    private TextView cv1tv;
    private TextView cv2tv;
    private final Context context = this;
    private TextToSpeech tts;

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_main, menu);

        cv1tv = (TextView) findViewById(R.id.cv1tv);
        cv2tv = (TextView) findViewById(R.id.cv2tv);

        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();

        //noinspection SimplifiableIfStatement
        if (id == R.id.action_settings) {
            falar("Suas definições de vírus foram atualizadas!");
            return true;
        }

        return super.onOptionsItemSelected(item);
    }

    private SharedPreferences prefs;
    private Usuario u;
    private FragmentManager fm;
    private FragmentTransaction ft;

    private FrameLayout sumirMenuS;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        TextToSpeech.OnInitListener listener = this;
        tts = new TextToSpeech(context, listener);

        Toolbar toolbar = (Toolbar) findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        DrawerLayout drawer = (DrawerLayout) findViewById(R.id.drawer_layout);
        ActionBarDrawerToggle toggle = new ActionBarDrawerToggle(
                this, drawer, toolbar, R.string.navigation_drawer_open, R.string.navigation_drawer_close);
        drawer.setDrawerListener(toggle);
        toggle.syncState();

        NavigationView navigationView = (NavigationView) findViewById(R.id.nav_view);
        navigationView.setNavigationItemSelectedListener(this);

        prefs = getSharedPreferences("Dados", MODE_PRIVATE);
        u = new Usuario(
                prefs.getInt("id", 0),
                prefs.getString("login", ""),
                prefs.getString("nome", ""),
                prefs.getString("senha", ""),
                prefs.getString("tipoCartao", "")
        );
        fm = getFragmentManager();
        //Exemplo declarar um fragment colocado previamente no xml
        //FragmentMenuP fragMenuP = (FragmentMenuP) fm.findFragmentById(R.id.menu_p);
        //fragMenuP.metodoQualquer(); //...

        //Colocando os Fragments na Tela
        if(savedInstanceState == null){
            sumirMenuS = (FrameLayout) findViewById(R.id.fragmentDois);

            ft = fm.beginTransaction();

            FragmentMenuP fragMenuP = new FragmentMenuP();
            ft.add(R.id.fragmentUm, fragMenuP, "Menu Principal");

            FragmentMenuS fragMenuS = new FragmentMenuS();
            ft.add(R.id.fragmentDois, fragMenuS, "Menu Secundário");
            sumirMenuS.setVisibility(View.GONE);

            ft.commit();
        }
    }

    @Override
    public void onBackPressed() {
        DrawerLayout drawer = (DrawerLayout) findViewById(R.id.drawer_layout);
        if (drawer.isDrawerOpen(GravityCompat.START)) {
            drawer.closeDrawer(GravityCompat.START);
        } else {
            super.onBackPressed();
        }
    }

    @SuppressWarnings("StatementWithEmptyBody")
    @Override
    public boolean onNavigationItemSelected(MenuItem item) {
        // Handle navigation view item clicks here.
        int id = item.getItemId();

        if (id == R.id.mapa) {
            abrirMapa(null);
        } else if (id == R.id.perfil) {
            abrirPerfil(null);
        } else if (id == R.id.linhasFav) {
            abrirLinhasFav(null);
        } else if (id == R.id.linhas) {
            abrirLinhas(null);
        } else if (id == R.id.sair) {
            u = null;
            SharedPreferences.Editor editor = prefs.edit();
            editor.putString("login", "");
            editor.apply();

            falar("Até logo!");

            Intent i = new Intent();
            i.setClass(context, LoginActivity.class);
            startActivity(i);
            this.finish();
        }else if(id == R.id.mudo){
            if(item.getTitle().equals("Desativar áudio")){
                tts.shutdown();
                item.setTitle("Ativar áudio");
            }else{
                tts = new TextToSpeech(context, this);
                item.setTitle("Desativar áudio");
            }
        }else if(id == R.id.info){
            ajuda(null);
        }

        //Toast.makeText(this, "Hue", Toast.LENGTH_SHORT).show();
        DrawerLayout drawer = (DrawerLayout) findViewById(R.id.drawer_layout);
        drawer.closeDrawer(GravityCompat.START);
        return true;
    }
    
    private void sumirMenu(){
        try {
            sumirMenuS.setVisibility(View.VISIBLE);
        }catch(Exception e){
            sumirMenuS = (FrameLayout) findViewById(R.id.fragmentDois);
            sumirMenu();
        }
    }

    public void abrirMapa(View view){
        cv1tv.setText("Perfil");
        cv2tv.setText("Menu");

        ft = fm.beginTransaction();

        falar("Abrindo Mapa");
        FragmentMapa fragMapa = new FragmentMapa();
        fragMapa.setMain(this);
        ft.replace(R.id.fragmentUm, fragMapa, "Mapa");

        ft.commit();
        sumirMenu();
    }

    public void abrirPerfil(View view){
        cv1tv.setText("Mapa");
        cv2tv.setText("Menu");

        ft = fm.beginTransaction();

        falar("Abrindo Perfil");

        FragmentPerfil fragPerfil = new FragmentPerfil();
        fragPerfil.setUsuario(u);
        ft.replace(R.id.fragmentUm, fragPerfil, "Perfil");

        ft.commit();
        sumirMenu();
    }

    private Linha linha;
    public void abrirLinhas(View view){
        nomeFuncao = "consultarLinhas";

        falar("Consultando Linhas");

        abrirLinhas();
    }

    public void abrirLinhasFav(View view){
        nomeFuncao = "consultarFavoritas";

        falar("Consultando Linhas favoritas");

        abrirLinhas();
    }

    private void abrirLinhas(){
        cv2tv.setText("Menu");

        linha = new Linha();

        JSONObject obj = new JSONObject();
        try {
            obj.put("id", u.getId());
        } catch (JSONException e) {
            e.printStackTrace();
        }
        WebServiceTask wst = new WebServiceTask(WebServiceTask.POST_TASK, this, "Consultando Linhas");
        wst.addNameValuePair("usuario", obj.toString());
        wst.execute("http://" + IP + ":8080/WSPiao/server/" + nomeFuncao);
    }

    public void abrirMenu(View view){
        cv1tv.setText("Mapa");
        cv2tv.setText("Perfil");

        ft = fm.beginTransaction();

        FragmentMenuP fragMenuP = new FragmentMenuP();
        ft.replace(R.id.fragmentUm, fragMenuP, "Menu Principal");
        sumirMenuS.setVisibility(View.GONE);

        ft.commit();
    }

//    private String texto;
    public void ajuda(View view){
        LayoutInflater li = LayoutInflater.from(context);
        View customDialog = li.inflate(R.layout.ajuda, null);

        final AlertDialog.Builder dialog = new AlertDialog.Builder(context);

        // set prompts.xml to alertdialog builder
        dialog.setView(customDialog);
        // custom dialog
        dialog.setTitle("Informações");

//        TextView ajuda = (TextView) customDialog.findViewById(R.id.ajuda);
//        texto = ajuda.getText().toString();
//        dialog.setNeutralButton("Falar", new DialogInterface.OnClickListener() {
//            public void onClick(DialogInterface dialog, int id) {
//                falar(texto);
//            }
//        });

        // if button is clicked, close the custom dialog
        dialog.setNegativeButton("OK", new DialogInterface.OnClickListener() {
            public void onClick(DialogInterface dialog, int id) {
                dialog.cancel();
                falar("");
            }
        });

        dialog.show();
    }

    public void mudar(View view){
        TextView txt = null;
        if(view.getId() == R.id.cv1) {
            txt = cv1tv;
        }else if(view.getId() == R.id.cv2){
            txt = cv2tv;
        }
        String texto = txt.getText().toString();

        if(texto.equals("Mapa")){
            abrirMapa(null);
        }else if(texto.equals("Menu")) {
            abrirMenu(null);
        }else if(texto.equals("Perfil")) {
            abrirPerfil(null);
        }
    }

    private String nomeFuncao = "";
    //Função que manda
    public void construirRota(View view) {
        //this.linha = linha;

        nomeFuncao = "buscarPontosRota";

        JSONObject obj = new JSONObject();
        try {
            obj.put("idLinha", linha.getId());
        } catch (JSONException e) {
            e.printStackTrace();
        }

        falar("Buscando Rota");
        WebServiceTask wst = new WebServiceTask(WebServiceTask.POST_TASK, this, "Buscando Rota");
        wst.addNameValuePair("linha", obj.toString());
        //wst.execute(new String[]{"http://192.168.11.165:8080/WSPiao/server/buscarPontosRota"});
        wst.execute("http://" + IP + ":8080/WSPiao/server/" + nomeFuncao);
    }

    public void abrirItinerario(Linha linha){
        this.linha = linha;

        nomeFuncao = "buscarItinerario";

        JSONObject obj = new JSONObject();
        try {
            obj.put("idLinha", linha.getId());
        } catch (JSONException e) {
            e.printStackTrace();
        }

        falar("Buscando Itinerário da Linha " + linha.getNome());
        WebServiceTask wst = new WebServiceTask(WebServiceTask.POST_TASK, this, "Buscando Itinerário");
        wst.addNameValuePair("linha", obj.toString());

        wst.execute("http://" + IP + ":8080/WSPiao/server/" + nomeFuncao);
    }

    public void favoritar(Linha linha){
        this.linha = linha;
        nomeFuncao = "favorito";

        JSONObject obj = new JSONObject();
        try {
            obj.put("idLinha", linha.getId());
            obj.put("idUsuario", u.getId());
        } catch (JSONException e) {
            e.printStackTrace();
        }

        String acao = "";
        if(linha.getFavorito()) acao = "Desfavoritando";
        else acao = "Favoritando";

        falar(acao + " " + linha.getNome());
        WebServiceTask wst = new WebServiceTask(WebServiceTask.POST_TASK, this, acao);
        wst.addNameValuePair("param", obj.toString());

        wst.execute("http://" + IP + ":8080/WSPiao/server/" + nomeFuncao);
    }

    //Função que recebe
    public void handleResponse(String resposta){
        try{
            JSONArray vetor = new JSONArray(resposta);

            ft = fm.beginTransaction();

            if(nomeFuncao.equals("buscarPontosRota")){
                cv1tv.setText("Menu");
                cv2tv.setText("Perfil");

                FragmentMapa fragMapa = new FragmentMapa();
                fragMapa.setAcao(nomeFuncao);
                fragMapa.setVetor(vetor);
                fragMapa.setLinha(linha);
                fragMapa.setMain(this);
                System.out.println("--------------------------------------------" + this);
                ft.replace(R.id.fragmentUm, fragMapa, "Mapa");

            }else if(nomeFuncao.equals("consultarLinhas") || nomeFuncao.equals("consultarFavoritas") || nomeFuncao.equals("favorito")){
                linha.setLinhas(vetor);

                FragmentLinhas fragLinhas = new FragmentLinhas();
                fragLinhas.setMain(this);
                fragLinhas.setLinha(linha);
                ft.replace(R.id.fragmentUm, fragLinhas, "Linhas");

            }else if(nomeFuncao.equals("buscarItinerario")){
                linha.setItinerario(new Itinerario());
                linha.getItinerario().setRuas(vetor);

                FragmentItinerario fragItinerario = new FragmentItinerario();
                fragItinerario.setMain(this);
                fragItinerario.setItinerario(linha.getItinerario());
                ft.replace(R.id.fragmentUm, fragItinerario, "Itinerário");

            }
//            else if(nomeFuncao.equals("favorito")){
//                ft = fm.beginTransaction();
//
//                FragmentLinhas fragLinhas = new FragmentLinhas();
//                fragLinhas.setMain(this);
//                fragLinhas.setLinha(linha);
//                for(int c = 0; c < linha.getLinhas().size(); c++){
//                    System.out.println("--------------------------------- " + linha.getLinhas().get(c).getNome());
//                }
//                ft.replace(R.id.fragmentUm, fragLinhas, "Linhas");
//                System.out.println("------------------------------------------ 2" );
//                ft.commit();
//            }

            ft.commit();
            sumirMenu();

            nomeFuncao = "";
        }catch (Exception e){
            falar("Erro na conexão");
            Toast.makeText(this, "Erro na conexão", Toast.LENGTH_SHORT).show();
            e.printStackTrace();
        }
    }

    @Override
    public void onInit(int status) {
        if(status == TextToSpeech.SUCCESS){
            tts.setLanguage(new Locale("pt-BR"));
        }
    }

    public void falar(String texto){
        tts.speak(texto, TextToSpeech.QUEUE_FLUSH, null);
    }

    private class WebServiceTask extends AsyncTask<String, Integer, String> {
        public static final int POST_TASK = 1;
        public static final int GET_TASK = 2;

        private static final String TAG = "WebServiceTask";

        // connection timeout, in milliseconds (waiting to connect)
        private static final int CONN_TIMEOUT = 3000;

        // socket timeout, in milliseconds (waiting for data)
        private static final int SOCKET_TIMEOUT = 5000;

        private int taskType = GET_TASK;
        private Context mContext = null;
        private String processMessage = "Processing...";

        private ArrayList<NameValuePair> params = new ArrayList<NameValuePair>();

        private ProgressDialog pDlg = null;

        public WebServiceTask(int taskType, Context mContext, String processMessage) {
            this.taskType = taskType;
            this.mContext = mContext;
            this.processMessage = processMessage;
        }

        public void addNameValuePair(String name, String value) {
            params.add(new BasicNameValuePair(name, value));
        }

        private void showProgressDialog() {
            pDlg = new ProgressDialog(mContext);
            pDlg.setMessage(processMessage);
            pDlg.setProgressDrawable(mContext.getWallpaper());
            pDlg.setProgressStyle(ProgressDialog.STYLE_SPINNER);
            pDlg.setCancelable(false);
            pDlg.show();
        }

        @Override
        protected void onPreExecute() {
            showProgressDialog();
        }

        protected String doInBackground(String... urls) {
            String url = urls[0];
            String result = "";

            HttpResponse response = doResponse(url);

            if (response == null) {
                return result;
            } else {
                try {
                    result = inputStreamToString(response.getEntity().getContent());
                } catch (IllegalStateException e) {
                    Log.e(TAG, e.getLocalizedMessage(), e);
                } catch (IOException e) {
                    Log.e(TAG, e.getLocalizedMessage(), e);
                }
            }

            return result;
        }

        @Override
        protected void onPostExecute(String response) {
            handleResponse(response);
            pDlg.dismiss();
        }

        // Establish connection and socket (data retrieval) timeouts
        private HttpParams getHttpParams() {

            HttpParams htpp = new BasicHttpParams();

            HttpConnectionParams.setConnectionTimeout(htpp, CONN_TIMEOUT);
            HttpConnectionParams.setSoTimeout(htpp, SOCKET_TIMEOUT);

            return htpp;
        }

        private HttpResponse doResponse(String url) {
            // Use our connection and data timeouts as parameters for our
            // DefaultHttpClient
            HttpClient httpclient = new DefaultHttpClient(getHttpParams());
            HttpResponse response = null;

            try {
                switch (taskType) {
                    case POST_TASK:
                        HttpPost httppost = new HttpPost(url);
                        // Add parameters
                        httppost.setEntity(new UrlEncodedFormEntity(params));

                        response = httpclient.execute(httppost);
                        break;
                    case GET_TASK:
                        HttpGet httpget = new HttpGet(url);
                        response = httpclient.execute(httpget);
                        break;
                }
            } catch (Exception e) {
                Log.e(TAG, e.getLocalizedMessage(), e);
            }

            return response;
        }

        private String inputStreamToString(InputStream is) {
            String line = "";
            StringBuilder total = new StringBuilder();

            // Wrap a BufferedReader around the InputStream
            BufferedReader rd = new BufferedReader(new InputStreamReader(is));

            try {
                // Read response until the end
                while ((line = rd.readLine()) != null) {
                    total.append(line);
                }
            } catch (IOException e) {
                Log.e(TAG, e.getLocalizedMessage(), e);
            }

            // Return full string
            return total.toString();
        }

    }
}
