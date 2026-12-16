package com.mobappdev.finalexamfirebase;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import java.util.ArrayList;
import java.util.List;

public class WishlistActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_wishlist);

        ListView lvWishlist = findViewById(R.id.lvWishlist);
        String uid = FirebaseAuth.getInstance().getCurrentUser().getUid();

        FirebaseFirestore.getInstance().collection("Wishlist")
                .whereEqualTo("uid", uid).get()
                .addOnSuccessListener(snap -> {
                    List<String> labels = new ArrayList<>();
                    for (QueryDocumentSnapshot d : snap) {
                        labels.add(d.getString("name") + " - " + d.get("price") + " (" + d.getString("type") + ")");
                    }
                    lvWishlist.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, labels));
                    if (labels.isEmpty()) {
                        Toast.makeText(this, "Your wishlist is empty", Toast.LENGTH_SHORT).show();
                    }
                })
                .addOnFailureListener(e -> Toast.makeText(this, "GFailed:  " + e.getMessage(), Toast.LENGTH_LONG).show());
    }
}