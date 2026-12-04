package com.example.barista_app;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.barista_app.adapters.BrewHistoryAdapter;
import com.example.barista_app.data.local.BrewEntry;
import com.example.barista_app.data.local.BrewHistoryRepository;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

import java.util.List;

public class BrewHistoryActivity extends AppCompatActivity implements BrewHistoryAdapter.Listener {

    private BrewHistoryRepository historyRepository;
    private BrewHistoryAdapter adapter;
    private TextView emptyTextView;
    private TextView countTextView;
    private Button clearButton;
    private String ownerId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_brew_history);

        View header = findViewById(R.id.historyHeader);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, 0, systemBars.right, systemBars.bottom);
            header.setPadding(header.getPaddingLeft(),
                    systemBars.top + getResources().getDimensionPixelSize(R.dimen.spacing_card),
                    header.getPaddingRight(), header.getPaddingBottom());
            return insets;
        });

        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user == null) {
            finish();
            return;
        }
        ownerId = user.getUid();
        historyRepository = new BrewHistoryRepository(this);

        emptyTextView = findViewById(R.id.historyEmpty);
        countTextView = findViewById(R.id.historyCount);
        clearButton = findViewById(R.id.historyClearButton);
        RecyclerView list = findViewById(R.id.historyList);
        list.setLayoutManager(new LinearLayoutManager(this));
        adapter = new BrewHistoryAdapter(this);
        list.setAdapter(adapter);

        findViewById(R.id.historyBackButton).setOnClickListener(v -> finish());
        clearButton.setOnClickListener(v -> confirmClear());

        loadHistory();
    }

    private void loadHistory() {
        historyRepository.load(ownerId, this::showEntries);
    }

    private void showEntries(List<BrewEntry> entries) {
        adapter.setEntries(entries);
        boolean empty = entries.isEmpty();
        emptyTextView.setVisibility(empty ? View.VISIBLE : View.GONE);
        clearButton.setVisibility(empty ? View.GONE : View.VISIBLE);
        countTextView.setText(getResources().getQuantityString(R.plurals.history_count, entries.size(), entries.size()));
    }

    @Override
    public void onEntryDelete(BrewEntry entry) {
        historyRepository.delete(entry, () -> {
            Toast.makeText(this, R.string.history_entry_deleted, Toast.LENGTH_SHORT).show();
            loadHistory();
        });
    }

    private void confirmClear() {
        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.history_clear_dialog_title)
                .setMessage(R.string.history_clear_dialog_message)
                .setPositiveButton(R.string.history_clear_dialog_confirm, (dialog, which) ->
                        historyRepository.clear(ownerId, () -> {
                            Toast.makeText(this, R.string.history_cleared, Toast.LENGTH_SHORT).show();
                            loadHistory();
                        }))
                .setNegativeButton(R.string.recipe_delete_dialog_cancel, null)
                .show();
    }
}
