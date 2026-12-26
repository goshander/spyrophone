package local.kids;

import android.app.Activity;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;

public class Rail extends Activity {
    private static final String[] NAMES = {"Поляна", "Осень", "Ночь", "Снег", "Море"};
    private final ImageView[] medals = new ImageView[3];
    private RailJourney journey;
    private Railway scene;
    private Tile name;

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        SharedPreferences saved = getPreferences(MODE_PRIVATE);
        journey = new RailJourney(saved.getLong("seed", System.currentTimeMillis()),
                saved.getInt("route", 0), saved.getInt("leg", 0),
                saved.getInt("seats", 0), saved.getFloat("distance", 0), saved.getInt("stars", 0));
        journey.restoreMotion(saved.getInt("pass", -1), saved.getBoolean("visitor", false),
                saved.getFloat("visitorX", 0), saved.getFloat("farewell", -1),
                new float[]{saved.getFloat("hop0", 0), saved.getFloat("hop1", 0), saved.getFloat("hop2", 0)},
                saved.getFloat("speed", 0));
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(0xff171452);
        setContentView(root);

        LinearLayout bar = new LinearLayout(this);
        bar.setGravity(Gravity.CENTER_VERTICAL);
        bar.setPadding(4, 0, 4, 0);
        root.addView(bar, new LinearLayout.LayoutParams(-1, 44));
        Tile back = new Tile(this);
        back.setText("Назад");
        back.setTextSize(0, 16);
        back.setBackgroundResource(R.drawable.frame2);
        back.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { onBackPressed(); }
        });
        bar.addView(back, new LinearLayout.LayoutParams(78, 40));
        name = new Tile(this);
        name.setSingleLine(true);
        name.setTextSize(0, 17);
        name.setFocusable(false);
        name.setTextColor(0xffffeabe);
        bar.addView(name, new LinearLayout.LayoutParams(0, -1, 1));
        for (int i = 0; i < medals.length; i++) {
            ImageView star = medals[i] = new ImageView(this);
            star.setImageResource(R.drawable.gem3);
            star.setPadding(1, 1, 1, 1);
            bar.addView(star, new LinearLayout.LayoutParams(23, 24));
        }

        scene = new Railway(this, journey);
        root.addView(scene, new LinearLayout.LayoutParams(-1, 0, 1));
        updatePanel();
    }

    void updatePanel() {
        name.setText(NAMES[journey.route]);
        name.setContentDescription(NAMES[journey.route] + ", поездка " + (journey.leg + 1)
                + " из " + journey.legs());
        for (int i = 0; i < medals.length; i++) medals[i].setAlpha(journey.hasStar(i) ? 255 : 62);
        scene.setContentDescription(journey.phase == RailJourney.BOARD ? "Нажми на зверят"
                : journey.phase == RailJourney.RIDE ? "Лови звезды и нажимай на Титипо для гудка"
                : "Приехали");
    }

    @Override public void onBackPressed() {
        Sound.tap();
        super.onBackPressed();
    }

    @Override protected void onPause() {
        scene.pause();
        getPreferences(MODE_PRIVATE).edit().putInt("route", journey.route).putInt("leg", journey.leg)
                .putInt("seats", journey.passengers()).putFloat("distance", journey.distance)
                .putInt("pass", journey.pass).putBoolean("visitor", journey.consist != null)
                .putFloat("visitorX", journey.visitorX).putFloat("speed", journey.speed)
                .putFloat("farewell", journey.phase == RailJourney.GOODBYE ? journey.farewell : -1)
                .putFloat("hop0", journey.hop[0]).putFloat("hop1", journey.hop[1]).putFloat("hop2", journey.hop[2])
                .putInt("stars", journey.found).putLong("seed", journey.seed).apply();
        Sound.pause();
        super.onPause();
    }

    @Override protected void onResume() {
        super.onResume();
        Sound.resume(this);
        updatePanel();
        scene.start();
    }
}
