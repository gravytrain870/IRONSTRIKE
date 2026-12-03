package com.ironstrike.game;

import android.app.Activity;
import android.os.Bundle;
import android.view.View;
import android.view.WindowManager;

public final class MainActivity extends Activity {
    private GameView game;
    @Override public void onCreate(Bundle state){
        super.onCreate(state);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        game=new GameView(this);setContentView(game);immersive();
    }
    private void immersive(){getWindow().getDecorView().setSystemUiVisibility(5894|View.SYSTEM_UI_FLAG_LAYOUT_STABLE);}
    @Override public void onWindowFocusChanged(boolean focus){super.onWindowFocusChanged(focus);if(focus)immersive();else if(game!=null)game.suspend();}
    @Override protected void onPause(){if(game!=null)game.suspend();super.onPause();}
    @Override public void onBackPressed(){if(game!=null&&game.handleBack())return;super.onBackPressed();}
}
