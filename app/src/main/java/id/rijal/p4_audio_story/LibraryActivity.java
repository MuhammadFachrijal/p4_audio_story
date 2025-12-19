package id.rijal.p4_audio_story;

import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;

public class LibraryActivity extends AppCompatActivity {

    private RecyclerView recyclerView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_library);

        // --- Fitur Share & Rate ---
        setupHeaderActions();

        recyclerView = findViewById(R.id.recyclerView);
        recyclerView.setLayoutManager(new GridLayoutManager(this, 2));

        String json = loadJSONFromAsset();
        List<Story> storyList = Story.parseJson(json);
        recyclerView.setAdapter(new StoryAdapter(storyList));
    }

    private void setupHeaderActions() {
        ImageButton btnShare = findViewById(R.id.btnShareApp);
        ImageButton btnRate = findViewById(R.id.btnRateApp);

        btnShare.setOnClickListener(v -> {
            Intent sendIntent = new Intent();
            sendIntent.setAction(Intent.ACTION_SEND);
            sendIntent.putExtra(Intent.EXTRA_TEXT, "Ayo baca cerita seru di aplikasi Dunia Cerita! Download sekarang.");
            sendIntent.setType("text/plain");
            Intent shareIntent = Intent.createChooser(sendIntent, "Bagikan Aplikasi");
            startActivity(shareIntent);
        });

        btnRate.setOnClickListener(v -> {
            // Karena aplikasi belum di playstore, kita arahkan ke pencarian google play atau dummy
            try {
                startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse("market://details?id=" + getPackageName())));
            } catch (android.content.ActivityNotFoundException anfe) {
                startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse("https://play.google.com/store/apps/details?id=" + getPackageName())));
            }
        });
    }

    private String loadJSONFromAsset() {
        String json;
        try {
            InputStream is = getAssets().open("stories.json");
            int size = is.available();
            byte[] buffer = new byte[size];
            is.read(buffer);
            is.close();
            json = new String(buffer, StandardCharsets.UTF_8);
        } catch (IOException ex) {
            ex.printStackTrace();
            return "[]";
        }
        return json;
    }

    class StoryAdapter extends RecyclerView.Adapter<StoryAdapter.ViewHolder> {
        private final List<Story> stories;

        public StoryAdapter(List<Story> stories) {
            this.stories = stories;
        }

        @NonNull
        @Override
        public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.item_story_card, parent, false);
            return new ViewHolder(view);
        }

        @Override
        public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
            Story story = stories.get(position);
            holder.tvTitle.setText(story.title);

            try {
                holder.cardBg.setBackgroundColor(Color.parseColor(story.themeColor));
            } catch (Exception e) {
                holder.cardBg.setBackgroundColor(Color.WHITE);
            }

            // Load Image from Assets
            try {
                // Asumsi file ada di folder assets/images/
                InputStream ims = getAssets().open("images/" + story.coverImage);
                Bitmap bmp = BitmapFactory.decodeStream(ims);
                holder.imgCover.setImageBitmap(bmp);
                ims.close();
            } catch (IOException e) {
                e.printStackTrace();
                // Set default icon if image missing
                holder.imgCover.setImageResource(android.R.drawable.ic_menu_gallery);
            }

            holder.itemView.setOnClickListener(v -> {
                Intent intent = new Intent(LibraryActivity.this, ReaderActivity.class);
                intent.putExtra("STORY_DATA", story);
                startActivity(intent);
            });
        }

        @Override
        public int getItemCount() {
            return stories.size();
        }

        class ViewHolder extends RecyclerView.ViewHolder {
            ImageView imgCover; // Ganti jadi ImageView
            TextView tvTitle;
            LinearLayout cardBg;

            public ViewHolder(@NonNull View itemView) {
                super(itemView);
                imgCover = itemView.findViewById(R.id.imgStoryCover);
                tvTitle = itemView.findViewById(R.id.tvCardTitle);
                cardBg = itemView.findViewById(R.id.layoutCardBg);
            }
        }
    }
}