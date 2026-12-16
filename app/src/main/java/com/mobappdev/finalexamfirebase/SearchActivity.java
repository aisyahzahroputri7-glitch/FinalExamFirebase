package com.mobappdev.finalexamfirebase;

import android.content.Intent;
import android.os.Bundle;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import java.util.*;

public class SearchActivity extends AppCompatActivity {
    FirebaseFirestore db;
    FirebaseAuth auth;
    EditText etKeyword, etMin, etMax;
    Spinner spType;
    List<ProductModel> results = new ArrayList<>();
    List<String> labels = new ArrayList<>();
    ArrayAdapter<String> listAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_search);

        db = FirebaseFirestore.getInstance();
        auth = FirebaseAuth.getInstance();
        etKeyword = findViewById(R.id.etKeyword);
        etMin = findViewById(R.id.etMin);
        etMax = findViewById(R.id.etMax);
        spType = findViewById(R.id.spType);
        Button btnSearch = findViewById(R.id.btnSearch);
        Button btnWishlist = findViewById(R.id.btnWishlist);
        ListView lvProducts = findViewById(R.id.lvProducts);

        spType.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item,
                new String[]{"All", "gadget", "fashion", "food"}));
        listAdapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, labels);
        lvProducts.setAdapter(listAdapter);

        seedIfEmpty();

        btnSearch.setOnClickListener(v -> search());
        btnWishlist.setOnClickListener(v -> startActivity(new Intent(this, WishlistActivity.class)));
        lvProducts.setOnItemClickListener((parent, view, position, id) -> addToWishlist(results.get(position)));
    }

    private void seedIfEmpty() {
        db.collection("Products").limit(1).get().addOnSuccessListener(snap -> {
            if (!snap.isEmpty()) return;
            Object[][] data = {
                    {"Earphone", 1500, "gadget"}, {"Smartwatch", 8000, "gadget"},
                    {"Laptop Pro", 90000, "gadget"}, {"Gaming Console", 120000, "gadget"},
                    {"T-Shirt", 1200, "fashion"}, {"Sneakers", 15000, "fashion"},
                    {"Backpack", 7000, "fashion"}, {"Coffee Beans", 3000, "food"},
                    {"Chocolate Box", 2500, "food"}
            };
            for (int i = 0; i < data.length; i++) {
                Map<String, Object> m = new HashMap<>();
                m.put("name", data[i][0]);
                m.put("price", data[i][1]);
                m.put("type", data[i][2]);
                db.collection("Products").document("p" + (i + 1)).set(m);
            }
        });
    }

    private void search() {
        String kw = etKeyword.getText().toString().trim().toLowerCase();
        String minS = etMin.getText().toString().trim();
        String maxS = etMax.getText().toString().trim();
        String type = spType.getSelectedItem().toString();
        long min = minS.isEmpty() ? 0 : Long.parseLong(minS);
        long max = maxS.isEmpty() ? Long.MAX_VALUE : Long.parseLong(maxS);

        db.collection("Products").get().addOnSuccessListener(snap -> {
            results.clear();
            labels.clear();
            for (QueryDocumentSnapshot d : snap) {
                ProductModel p = d.toObject(ProductModel.class);
                p.setId(d.getId());
                boolean ok = p.getName().toLowerCase().contains(kw)
                        && p.getPrice() >= min && p.getPrice() <= max
                        && (type.equals("All") || p.getType().equals(type));
                if (ok) {
                    results.add(p);
                    labels.add(p.getName() + " - " + p.getPrice() + " (" + p.getType() + ")");
                }
            }
            listAdapter.notifyDataSetChanged();
            if (results.isEmpty()) {
                Toast.makeText(this, "No results found", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, "Tap an item to add it to the wishlist", Toast.LENGTH_SHORT).show();
            }
        }).addOnFailureListener(e ->
                Toast.makeText(this, "Failed: " + e.getMessage(), Toast.LENGTH_LONG).show());
    }

    private void addToWishlist(ProductModel p) {
        String uid = auth.getCurrentUser().getUid();
        Map<String, Object> m = new HashMap<>();
        m.put("uid", uid);
        m.put("productId", p.getId());
        m.put("name", p.getName());
        m.put("price", p.getPrice());
        m.put("type", p.getType());
        db.collection("Wishlist").document(uid + "_" + p.getId()).set(m)
                .addOnSuccessListener(x -> Toast.makeText(this, "Added to wishlist", Toast.LENGTH_SHORT).show())
                .addOnFailureListener(e -> Toast.makeText(this, "Failed: " + e.getMessage(), Toast.LENGTH_LONG).show());
    }
}