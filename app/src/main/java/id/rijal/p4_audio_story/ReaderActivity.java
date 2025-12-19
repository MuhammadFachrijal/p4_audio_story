package id.rijal.p4_audio_story;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.media.MediaPlayer;
import android.os.Bundle;
import android.speech.tts.TextToSpeech;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

import java.io.IOException;
import java.io.InputStream;
import java.util.Locale;

public class ReaderActivity extends AppCompatActivity implements TextToSpeech.OnInitListener {

    private Story story;
    private int currentPage = 0;

    private TextView tvContent, tvPageNumber;
    private ImageView imgScene; // Ganti dari TextView Emoji
    private LinearLayout layoutMain;
    private Button btnNext, btnPrev;
    private ImageButton btnTTS, btnMusic;

    private TextToSpeech tts;
    private MediaPlayer mediaPlayer;
    private boolean isMusicPlaying = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_reader);

        story = (Story) getIntent().getSerializableExtra("STORY_DATA");

        layoutMain = findViewById(R.id.layoutMain);
        tvContent = findViewById(R.id.tvContent);
        imgScene = findViewById(R.id.imgScene); // Bind ImageView
        tvPageNumber = findViewById(R.id.tvPageNumber);
        btnNext = findViewById(R.id.btnNext);
        btnPrev = findViewById(R.id.btnPrev);
        btnTTS = findViewById(R.id.btnTTS);
        btnMusic = findViewById(R.id.btnMusic);

        try {
            layoutMain.setBackgroundColor(Color.parseColor(story.themeColor));
        } catch (Exception e) {
            layoutMain.setBackgroundColor(Color.WHITE);
        }

        tts = new TextToSpeech(this, this);

        // Setup Music (Safe check)
        try {
            int resId = getResources().getIdentifier("bg_music", "raw", getPackageName());
            if (resId != 0) {
                mediaPlayer = MediaPlayer.create(this, resId);
                mediaPlayer.setLooping(true);
                mediaPlayer.setVolume(0.5f, 0.5f);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        btnNext.setOnClickListener(v -> navigatePage(1));
        btnPrev.setOnClickListener(v -> navigatePage(-1));
        btnTTS.setOnClickListener(v -> speakCurrentPage());

        btnMusic.setOnClickListener(v -> {
            if (mediaPlayer == null) {
                Toast.makeText(this, "Musik tidak ditemukan", Toast.LENGTH_SHORT).show();
                return;
            }
            if (isMusicPlaying) {
                mediaPlayer.pause();
                btnMusic.setImageResource(android.R.drawable.ic_lock_silent_mode_off);
            } else {
                mediaPlayer.start();
                btnMusic.setImageResource(android.R.drawable.ic_media_play);
            }
            isMusicPlaying = !isMusicPlaying;
        });

        updateUI();
    }

    private void updateUI() {
        if (story == null || story.pages == null || story.pages.isEmpty()) return;

        Story.Page page = story.pages.get(currentPage);

        // Load Image Asset
        try {
            InputStream ims = getAssets().open("images/" + page.image);
            Bitmap bmp = BitmapFactory.decodeStream(ims);
            imgScene.setImageBitmap(bmp);
            ims.close();
        } catch (IOException e) {
            e.printStackTrace();
            // Tampilkan gambar default jika file tidak ditemukan
            imgScene.setImageResource(android.R.drawable.ic_menu_gallery);
        }

        tvContent.setText(page.text);
        tvPageNumber.setText((currentPage + 1) + " / " + story.pages.size());

        btnPrev.setEnabled(currentPage > 0);
        btnNext.setText(currentPage == story.pages.size() - 1 ? "SELESAI" : "LANJUT");

        if (tts.isSpeaking()) {
            tts.stop();
        }
    }

    private void navigatePage(int direction) {
        if (direction == 1 && currentPage < story.pages.size() - 1) {
            currentPage++;
            updateUI();
        } else if (direction == -1 && currentPage > 0) {
            currentPage--;
            updateUI();
        } else if (direction == 1 && currentPage == story.pages.size() - 1) {
            finish();
        }
    }

    private void speakCurrentPage() {
        if (story == null) return;
        String text = story.pages.get(currentPage).text;
        tts.speak(text, TextToSpeech.QUEUE_FLUSH, null, null);
    }

    @Override
    public void onInit(int status) {
        if (status == TextToSpeech.SUCCESS) {
            tts.setLanguage(new Locale("id", "ID"));
        }
    }

    @Override
    protected void onDestroy() {
        if (tts != null) {
            tts.stop();
            tts.shutdown();
        }
        if (mediaPlayer != null) {
            mediaPlayer.release();
        }
        super.onDestroy();
    }
}