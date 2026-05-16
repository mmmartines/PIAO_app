package com.example.tads.piao;

import android.app.ProgressDialog;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.AsyncTask;
import android.os.Bundle;
import android.speech.tts.TextToSpeech;
import android.support.design.widget.FloatingActionButton;
import android.support.design.widget.Snackbar;
import android.support.v7.app.AppCompatActivity;
import android.support.v7.widget.Toolbar;
import android.util.Log;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.EditText;
import android.widget.Toast;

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

public class LoginActivity extends AppCompatActivity {
    private final String IP = "192.168.1.102"; //192.168.11.165
    private SharedPreferences prefs;
    private EditText edtLogin;
    private EditText edtSenha;

    private final Context context = this;
    private final Intent i = new Intent();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        prefs = getSharedPreferences("Dados", MODE_PRIVATE);
        String login = prefs.getString("login", "");

        if(!login.equals("")) {
            i.setClass(context, MainActivity.class);
            startActivity(i);
            this.finish();
        }else{
            setContentView(R.layout.activity_login);
            edtLogin = (EditText) findViewById(R.id.login);
            edtSenha = (EditText) findViewById(R.id.senha);
        }
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        // Inflate the menu; this adds items to the action bar if it is present.
        getMenuInflater().inflate(R.menu.menu_login, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        // Handle action bar item clicks here. The action bar will
        // automatically handle clicks on the Home/Up button, so long
        // as you specify a parent activity in AndroidManifest.xml.
        int id = item.getItemId();

        /*//noinspection SimplifiableIfStatement
        if (id == R.id.dados) {
            Intent intent = new Intent(this, Dados.class);
            startActivity(intent);
        }*/

        return super.onOptionsItemSelected(item);
    }

    //Função que manda
    public void logar(View view) {
        String login = edtLogin.getText().toString();
        String senha = edtSenha.getText().toString();

        try{
            if (!login.equals("") && !senha.equals("")) {
                JSONObject obj = new JSONObject();
                try {
                    obj.put("cadastro", login);
                    obj.put("senha", senha);
                } catch (JSONException e) {
                    e.printStackTrace();
                }
                WebServiceTask wst = new WebServiceTask(WebServiceTask.POST_TASK, this, "Logando");
                wst.addNameValuePair("usuario", obj.toString());

                wst.execute("http://" + IP + ":8080/WSPiao/server/buscarUsuario");
            }
        }catch(Exception e){
            Toast.makeText(this, "Login/Senha incorretos", Toast.LENGTH_SHORT).show();
        }
    }

    //Função que recebe
    public void handleResponse(String resposta){
        try{
            JSONArray vetor = new JSONArray(resposta);

            JSONObject novo = null;

            Usuario u = null;
            try {
                novo = vetor.getJSONObject(0);

                if(!novo.getString("codigo").equals("")){
                    u = new Usuario(
                            novo.getInt("id"),
                            novo.getString("codigo"),
                            novo.getString("nome"),
                            novo.getString("senha"),
                            novo.getString("tipoCartao")
                    );

                    SharedPreferences.Editor editor = prefs.edit();
                    editor.putInt("id", u.getId());
                    editor.putString("login", u.getLogin());
                    editor.putString("senha", u.getSenha());
                    editor.putString("nome", u.getNome());
                    editor.putString("tipoCartao", u.getTipoCartao());
                    editor.apply();

//                    Toast.makeText(this, prefs.getString("login", null), Toast.LENGTH_SHORT).show();

                    i.setClass(context, MainActivity.class);
                    startActivity(i);
                    this.finish();
                }else{
                    Toast.makeText(this, "Dados inválidos", Toast.LENGTH_SHORT).show();
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }catch (Exception e){
            Toast.makeText(this, "Erro na conexão", Toast.LENGTH_SHORT).show();
            e.printStackTrace();
        }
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