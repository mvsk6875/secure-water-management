package com.nursyuhada.waterappmanagement;

import androidx.appcompat.app.AppCompatActivity;
import android.app.ActivityOptions;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.util.Pair;
import android.view.View;
import android.view.WindowManager;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.ImageView;
import android.widget.TextView;

// --- 1. IMPORT FIREBASE AUTH ---
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

public class mainactivity extends AppCompatActivity {

    private static final int SPLASH_SCREEN = 2000; // Reduced to 2 seconds for better user experience
    //variable
    Animation topAnim, bottomAnim;
    ImageView img;
    TextView logo;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN,WindowManager.LayoutParams.FLAG_FULLSCREEN );
        setContentView(R.layout.activity_main);

        //animation
        topAnim = AnimationUtils.loadAnimation(this, R.anim.top_animation);
        bottomAnim = AnimationUtils.loadAnimation(this, R.anim.bottom_animation);

        //Hooks
        img= findViewById(R.id.imageView);
        logo= findViewById(R.id.textView);

        img.setAnimation(topAnim);
        logo.setAnimation(bottomAnim);

        new Handler().postDelayed(() -> {
            // --- 2. CHECK FOR PERSISTENT SESSION ---
            FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();

            // Check if user is already logged in
            if (currentUser != null) {
                // User is already logged in, go directly to the homepage
                Intent intent = new Intent(mainactivity.this, HomepageActivity.class);
                startActivity(intent);
            } else {
                // No user is logged in, go to the sign-in screen with animation
                Intent intent = new Intent(mainactivity.this, signinactivity.class);

                Pair<View, String>[] pairs = new Pair[2];
                pairs[0] = new Pair<>(img, "logo_image");
                pairs[1] = new Pair<>(logo, "logo_text");

                ActivityOptions options = ActivityOptions.makeSceneTransitionAnimation(mainactivity.this, pairs);
                startActivity(intent, options.toBundle());
            }

            // Finish the splash screen so it's not in the back stack
            finish();

        }, SPLASH_SCREEN);
    }
}
