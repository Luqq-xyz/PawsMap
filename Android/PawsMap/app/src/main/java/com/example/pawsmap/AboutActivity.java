package com.example.pawsmap;

import android.os.Bundle;
import android.text.method.LinkMovementMethod;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class AboutActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_about);
        SystemBarInsets.apply(this, findViewById(R.id.aboutRoot), null, false);

        TextView githubLink = findViewById(R.id.tvGithubLink);
        githubLink.setMovementMethod(LinkMovementMethod.getInstance());
    }
}
