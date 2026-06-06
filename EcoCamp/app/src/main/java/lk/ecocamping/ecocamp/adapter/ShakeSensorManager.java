package lk.ecocamping.ecocamp.adapter;

import android.content.Context;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;

public class ShakeSensorManager implements SensorEventListener {

    private final SensorManager sensorManager;
    private final Sensor accelerometer;
    private OnShakeListener shakeListener;
    private float accel = 0.0f;
    private float accelCurrent = SensorManager.GRAVITY_EARTH;
    private float accelLast = SensorManager.GRAVITY_EARTH;

    public interface OnShakeListener {
        void onShake();
    }

    public ShakeSensorManager(Context context) {
        sensorManager = (SensorManager) context.getSystemService(Context.SENSOR_SERVICE);
        accelerometer = sensorManager != null ? sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER) : null;
    }

    public void setOnShakeListener(OnShakeListener listener) {
        this.shakeListener = listener;
    }

    public void start() {
        if (accelerometer != null) {
            sensorManager.registerListener(this, accelerometer, SensorManager.SENSOR_DELAY_UI);
        }
    }

    public void stop() {
        sensorManager.unregisterListener(this);
    }

    @Override
    public void onSensorChanged(SensorEvent event) {
        float x = event.values[0];
        float y = event.values[1];
        float z = event.values[2];

        accelLast = accelCurrent;
        accelCurrent = (float) Math.sqrt(x * x + y * y + z * z);
        float delta = accelCurrent - accelLast;
        accel = accel * 0.9f + delta;

        if (accel > 12 && shakeListener != null) {
            shakeListener.onShake();
        }
    }

    @Override
    public void onAccuracyChanged(Sensor sensor, int accuracy) {
    }
}

