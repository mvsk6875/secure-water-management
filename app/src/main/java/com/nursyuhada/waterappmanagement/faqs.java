package com.nursyuhada.waterappmanagement;

import androidx.appcompat.app.AppCompatActivity;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import com.google.android.material.card.MaterialCardView;

public class faqs extends BaseActivity {

    // FIX: Removed card6, ans6, arrow6 as they don't exist in the XML
    MaterialCardView card1, card2, card3, card4, card5;
    TextView ans1, ans2, ans3, ans4, ans5;
    ImageView arrow1, arrow2, arrow3, arrow4, arrow5;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_faqs);

        // 1. Hook the views
        card1 = findViewById(R.id.card_faq1);
        ans1 = findViewById(R.id.answer1);
        arrow1 = findViewById(R.id.arrow1);

        card2 = findViewById(R.id.card_faq2);
        ans2 = findViewById(R.id.answer2);
        arrow2 = findViewById(R.id.arrow2);

        card3 = findViewById(R.id.card_faq3);
        ans3 = findViewById(R.id.answer3);
        arrow3 = findViewById(R.id.arrow3);

        card4 = findViewById(R.id.card_faq4);
        ans4 = findViewById(R.id.answer4);
        arrow4 = findViewById(R.id.arrow4);

        card5 = findViewById(R.id.card_faq5);
        ans5 = findViewById(R.id.answer5);
        arrow5 = findViewById(R.id.arrow5);

        // FIX: Removed the hooks for card6, which would cause a crash
        // card6 = findViewById(R.id.card_faq6); ans6 = findViewById(R.id.answer6); arrow6 = findViewById(R.id.arrow6);

        // 2. Set the "Accordion" logic for each card
        setExpandLogic(card1, ans1, arrow1);
        setExpandLogic(card2, ans2, arrow2);
        setExpandLogic(card3, ans3, arrow3);
        setExpandLogic(card4, ans4, arrow4);
        setExpandLogic(card5, ans5, arrow5);

        // FIX: Removed the logic call for the non-existent card6
        // setExpandLogic(card6, ans6, arrow6);
    }

    /**
     * Sets the click listener for a card to expand/collapse its answer.
     * @param card The MaterialCardView that will be clicked.
     * @param answer The TextView containing the answer to show/hide.
     * @param arrow The ImageView arrow to rotate.
     */
    private void setExpandLogic(MaterialCardView card, TextView answer, ImageView arrow) {
        card.setOnClickListener(v -> {
            if (answer.getVisibility() == View.GONE) {
                // EXPAND
                answer.setVisibility(View.VISIBLE);
                arrow.setRotation(180); // Point Up
            } else {
                // COLLAPSE
                answer.setVisibility(View.GONE);
                arrow.setRotation(0); // Point Down
            }
        });
    }

    // This method is linked to your "Back" button in the XML via android:onClick
    public void BackFaqs(View view) {
        finish(); // Closes this activity and returns to the previous one
    }
}
