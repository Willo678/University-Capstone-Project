package com.example.multidevicechessapp.game.singleplayer;

import android.app.Service;
import android.content.Intent;
import android.os.IBinder;

public class AI_Service extends Service {
    public AI_Service() {
    }

    @Override
    public IBinder onBind(Intent intent) {
        // TODO: Return the communication channel to the service.
        throw new UnsupportedOperationException("Not yet implemented");
    }
}