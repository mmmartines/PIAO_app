package com.example.tads.piao;

import android.content.Context;
import android.content.Intent;
import android.graphics.drawable.AnimationDrawable;
import android.os.Handler;
import android.speech.tts.TextToSpeech;
import android.support.v7.app.AppCompatActivity;
import android.os.Bundle;
import android.view.animation.Animation;
import android.view.animation.TranslateAnimation;
import android.widget.ImageView;

import java.util.Locale;

public class AnimActivity extends AppCompatActivity implements TextToSpeech.OnInitListener {
    private ImageView imageView;
    private TextToSpeech tts;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_anim);
        imageView = (ImageView) findViewById(R.id.animacao);
        imageView.setBackgroundResource(R.drawable.animacao);

        AnimationDrawable animation = (AnimationDrawable) imageView.getBackground();
        animation.start();

        Animation deslocamento = new TranslateAnimation(0, 1000, 0, 0);
        deslocamento.setDuration(5000);
        imageView.startAnimation(deslocamento);

        TextToSpeech.OnInitListener listener = this;
        tts = new TextToSpeech(this, listener);

        tts.speak("Bem-vindo ao Pião!", TextToSpeech.QUEUE_FLUSH, null);
        new Handler().postDelayed(new Runnable() {
            @Override
            public void run() {
                Intent i = new Intent();
                i.setClass(AnimActivity.this, LoginActivity.class);
                startActivity(i);
                AnimActivity.this.finish();
            }
        }, 4000);
    }

    @Override
    public void onInit(int status) {
        if(status == TextToSpeech.SUCCESS){
            tts.setLanguage(new Locale("pt-BR"));
        }
    }
}
