package com.example.nexo;

import android.content.Intent;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.EditText;
import android.widget.GridLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.ArrayList;
import java.util.List;

public class Store extends AppCompatActivity {

    private GridLayout gridProducts;
    private EditText etSearch;
    private TextView tvCartCount;
    private int cartCount = 0;
    
    private List<Product> allProducts = new ArrayList<>();
    private String currentCategory = "Todo";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_store);
        
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        initViews();
        setupData();
        setupCategories();
        setupSearch();
        setupNavigation();
        displayProducts();
    }

    private void initViews() {
        gridProducts = findViewById(R.id.grid_products);
        etSearch = findViewById(R.id.et_search);
        tvCartCount = findViewById(R.id.tv_cart_count);
        findViewById(R.id.btn_back).setOnClickListener(v -> finish());
    }

    private void setupData() {
        allProducts.add(new Product("MacBook Air M3", "Chip M3, 8GB RAM, 256GB SSD", 22499.1, 24999.0, 4.9, "Laptops", R.drawable.ic_laptop));
        allProducts.add(new Product("iPhone 15 Pro", "256GB, Titanio Natural", 21999.0, 0, 4.8, "Celulares", R.drawable.ic_phone));
        allProducts.add(new Product("PlayStation 5", "Slim Edition, 1TB SSD", 18500.0, 20000.0, 4.7, "Consolas", R.drawable.ic_console));
        allProducts.add(new Product("iPad Pro M2", "11 pulg, 128GB Wi-Fi", 15999.0, 0, 4.9, "Laptops", R.drawable.ic_laptop));
        allProducts.add(new Product("Samsung S24 Ultra", "Titanium Gray, 512GB", 23499.0, 25999.0, 4.8, "Celulares", R.drawable.ic_phone));
        allProducts.add(new Product("Nintendo Switch", "OLED Model, White", 12500.0, 0, 4.6, "Consolas", R.drawable.ic_console));
        allProducts.add(new Product("AirPods Pro 2", "MagSafe (USB-C)", 5499.0, 6299.0, 4.9, "Accesorios", R.drawable.ic_headset));
        allProducts.add(new Product("Apple Watch S9", "GPS, 45mm Aluminum", 8999.0, 0, 4.7, "Accesorios", R.drawable.ic_time));
    }

    private void setupCategories() {
        View.OnClickListener catListener = v -> {
            resetCategoryButtons();
            
            v.setBackgroundResource(R.drawable.filter_chip_selected);
            TextView tv = (TextView) ((LinearLayout) v).getChildAt(0);
            tv.setTextColor(Color.BLACK);
            tv.setTypeface(null, Typeface.BOLD);
            
            currentCategory = tv.getText().toString();
            displayProducts();
        };

        findViewById(R.id.cat_all).setOnClickListener(catListener);
        findViewById(R.id.cat_laptops).setOnClickListener(catListener);
        findViewById(R.id.cat_phones).setOnClickListener(catListener);
        findViewById(R.id.cat_consoles).setOnClickListener(catListener);
    }

    private void resetCategoryButtons() {
        int grayColor = ContextCompat.getColor(this, R.color.text_gray);
        
        LinearLayout[] cats = {findViewById(R.id.cat_all), findViewById(R.id.cat_laptops), 
                               findViewById(R.id.cat_phones), findViewById(R.id.cat_consoles)};
        
        for (LinearLayout cat : cats) {
            cat.setBackgroundResource(R.drawable.filter_chip_unselected);
            TextView tv = (TextView) cat.getChildAt(0);
            tv.setTextColor(grayColor);
            tv.setTypeface(null, Typeface.NORMAL);
        }
    }

    private void setupSearch() {
        etSearch.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                displayProducts();
            }
            @Override public void afterTextChanged(Editable s) {}
        });
    }

    private void displayProducts() {
        if (gridProducts == null) return;
        gridProducts.removeAllViews();
        String query = etSearch.getText().toString().toLowerCase();

        for (Product p : allProducts) {
            boolean matchesCategory = currentCategory.equals("Todo") || p.category.equals(currentCategory);
            boolean matchesQuery = p.name.toLowerCase().contains(query) || p.description.toLowerCase().contains(query);

            if (matchesCategory && matchesQuery) {
                addProductView(p);
            }
        }
    }

    private void addProductView(Product product) {
        View view = LayoutInflater.from(this).inflate(R.layout.item_product, gridProducts, false);
        
        ImageView ivImage = view.findViewById(R.id.iv_product_image);
        TextView tvName = view.findViewById(R.id.tv_product_name);
        TextView tvDesc = view.findViewById(R.id.tv_product_desc);
        TextView tvPrice = view.findViewById(R.id.tv_price);
        TextView tvOldPrice = view.findViewById(R.id.tv_old_price);
        TextView tvRating = view.findViewById(R.id.tv_rating);
        TextView tvDiscount = view.findViewById(R.id.tv_discount);
        View btnAdd = view.findViewById(R.id.btn_add_to_cart);
        ImageView ivHeart = view.findViewById(R.id.iv_heart);

        if (ivImage != null) ivImage.setImageResource(product.imageRes);
        if (tvName != null) tvName.setText(product.name);
        if (tvDesc != null) tvDesc.setText(product.description);
        if (tvPrice != null) tvPrice.setText("$" + product.price);
        if (tvRating != null) tvRating.setText(String.valueOf(product.rating));

        if (tvOldPrice != null && product.oldPrice > 0) {
            tvOldPrice.setVisibility(View.VISIBLE);
            tvOldPrice.setText("$" + product.oldPrice);
            tvOldPrice.setPaintFlags(tvOldPrice.getPaintFlags() | Paint.STRIKE_THRU_TEXT_FLAG);
            
            if (tvDiscount != null) {
                int disc = (int) ((1 - (product.price / product.oldPrice)) * 100);
                tvDiscount.setVisibility(View.VISIBLE);
                tvDiscount.setText("-" + disc + "%");
            }
        }

        if (ivHeart != null) {
            ivHeart.setOnClickListener(v -> {
                ivHeart.setColorFilter(Color.RED);
                Toast.makeText(this, "Agregado a favoritos", Toast.LENGTH_SHORT).show();
            });
        }

        if (btnAdd != null) {
            btnAdd.setOnClickListener(v -> {
                cartCount++;
                if (tvCartCount != null) tvCartCount.setText(String.valueOf(cartCount));
                Toast.makeText(this, product.name + " agregado al carrito", Toast.LENGTH_SHORT).show();
            });
        }

        gridProducts.addView(view);
    }

    private void setupNavigation() {
        findViewById(R.id.nav_inicio).setOnClickListener(v -> {
            startActivity(new Intent(this, Dashboard_Personal.class));
            finish();
        });
        findViewById(R.id.nav_servicios).setOnClickListener(v -> {
            startActivity(new Intent(this, Mis_Reparaciones.class));
            finish();
        });
        findViewById(R.id.nav_citas).setOnClickListener(v -> {
            startActivity(new Intent(this, Agendar_Citas.class));
            finish();
        });
        findViewById(R.id.nav_perfil).setOnClickListener(v -> {
            startActivity(new Intent(this, Perfil.class));
            finish();
        });
    }

    private static class Product {
        String name, description, category;
        double price, oldPrice, rating;
        int imageRes;

        Product(String name, String description, double price, double oldPrice, double rating, String category, int imageRes) {
            this.name = name;
            this.description = description;
            this.price = price;
            this.oldPrice = oldPrice;
            this.rating = rating;
            this.category = category;
            this.imageRes = imageRes;
        }
    }
}
