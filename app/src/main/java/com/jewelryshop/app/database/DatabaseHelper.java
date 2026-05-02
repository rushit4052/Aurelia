package com.jewelryshop.app.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import com.jewelryshop.app.models.CartItem;
import com.jewelryshop.app.models.Order;
import com.jewelryshop.app.models.Product;
import com.jewelryshop.app.models.User;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class DatabaseHelper extends SQLiteOpenHelper {
    private static final String DATABASE_NAME = "jewelry_shop.db";
    private static final int DATABASE_VERSION = 4;
    private static DatabaseHelper instance;
    private Context context;

    public static synchronized DatabaseHelper getInstance(Context context) {
        if (instance == null) instance = new DatabaseHelper(context.getApplicationContext());
        return instance;
    }

    private DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
        this.context = context;
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE users (id INTEGER PRIMARY KEY AUTOINCREMENT, name TEXT NOT NULL, email TEXT NOT NULL UNIQUE, password TEXT NOT NULL, phone TEXT)");
        db.execSQL("CREATE TABLE products (id INTEGER PRIMARY KEY AUTOINCREMENT, name TEXT NOT NULL, category TEXT NOT NULL, image_name TEXT, weight REAL NOT NULL, price_per_gram REAL NOT NULL, final_price REAL NOT NULL, description TEXT, stock INTEGER DEFAULT 10, is_featured INTEGER DEFAULT 0, is_new_arrival INTEGER DEFAULT 0)");
        db.execSQL("CREATE TABLE cart (id INTEGER PRIMARY KEY AUTOINCREMENT, user_id INTEGER NOT NULL, product_id INTEGER NOT NULL, quantity INTEGER DEFAULT 1)");
        db.execSQL("CREATE TABLE orders (id INTEGER PRIMARY KEY AUTOINCREMENT, user_id INTEGER NOT NULL, address TEXT NOT NULL, phone TEXT NOT NULL, total_amount REAL NOT NULL, status TEXT DEFAULT 'Placed', date_time TEXT NOT NULL)");
        db.execSQL("CREATE TABLE order_items (id INTEGER PRIMARY KEY AUTOINCREMENT, order_id INTEGER NOT NULL, product_id INTEGER, product_name TEXT, quantity INTEGER, price REAL)");
        db.execSQL("CREATE TABLE wishlist (id INTEGER PRIMARY KEY AUTOINCREMENT, user_id INTEGER NOT NULL, product_id INTEGER NOT NULL, UNIQUE(user_id, product_id))");
        db.execSQL("CREATE TABLE recently_viewed (id INTEGER PRIMARY KEY AUTOINCREMENT, user_id INTEGER NOT NULL, product_id INTEGER NOT NULL, viewed_at TEXT NOT NULL, UNIQUE(user_id, product_id))");
        seedProducts(db);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS recently_viewed");
        db.execSQL("DROP TABLE IF EXISTS wishlist");
        db.execSQL("DROP TABLE IF EXISTS order_items");
        db.execSQL("DROP TABLE IF EXISTS orders");
        db.execSQL("DROP TABLE IF EXISTS cart");
        db.execSQL("DROP TABLE IF EXISTS products");
        db.execSQL("DROP TABLE IF EXISTS users");
        onCreate(db);
    }

    private void seedProducts(SQLiteDatabase db) {
        String[][] rings = {
            {"Eternal Solitaire Ring", "4500", "A timeless solitaire set in 18K gold with a brilliant center stone.", "3.2", "1", "1"},
            {"Rose Gold Band", "8900", "Minimalist rose gold band with brushed finish.", "4.0", "0", "1"},
            {"Twisted Vine Ring", "12500", "Intricate vine design in white gold with diamond accents.", "5.1", "1", "0"},
            {"Classic Signet Ring", "7800", "Bold signet ring in polished yellow gold.", "6.0", "0", "0"},
            {"Pavé Eternity Ring", "18500", "Full circle of pavé-set diamonds in platinum.", "3.8", "1", "1"},
            {"Pearl Cluster Ring", "6200", "Freshwater pearl cluster on sterling silver.", "4.5", "0", "1"},
            {"Art Deco Ring", "15000", "Vintage-inspired geometric design with emerald accents.", "5.5", "1", "0"}
        };
        String[][] necklaces = {
            {"Aurelia Pendant Necklace", "22000", "Signature Aurelia pendant in 22K gold.", "8.0", "1", "1"},
            {"Layered Chain Necklace", "9500", "Three-layer delicate chain in gold plating.", "6.2", "0", "1"},
            {"Diamond Drop Necklace", "35000", "Pear-shaped diamond drop on platinum chain.", "5.0", "1", "0"},
            {"Pearl Strand Necklace", "14500", "Classic single strand of cultured pearls.", "12.0", "0", "0"},
            {"Choker Necklace", "7200", "Modern choker with adjustable gold chain.", "4.8", "1", "1"},
            {"Emerald Pendant", "28000", "Natural emerald pendant in white gold setting.", "6.5", "0", "0"},
            {"Bar Necklace", "5500", "Minimalist horizontal bar on fine chain.", "3.5", "0", "1"}
        };
        String[][] bracelets = {
            {"Tennis Bracelet", "42000", "Classic diamond tennis bracelet in 18K white gold.", "10.0", "1", "0"},
            {"Gold Cuff Bracelet", "18000", "Wide cuff bracelet with hammered gold texture.", "15.0", "1", "1"},
            {"Charm Bracelet", "8500", "Sterling silver bracelet with 5 signature charms.", "12.0", "0", "1"},
            {"Bangle Set", "11000", "Set of 3 thin bangles in tri-color gold.", "9.0", "0", "0"},
            {"Chain Link Bracelet", "15500", "Bold chain link design in yellow gold.", "14.0", "1", "0"},
            {"Pearl Bracelet", "7800", "Freshwater pearl bracelet with gold clasp.", "8.0", "0", "1"},
            {"Leather Wrap Bracelet", "4200", "Italian leather with gold accent beads.", "6.0", "0", "0"}
        };
        String[][] earrings = {
            {"Diamond Stud Earrings", "25000", "Classic 0.5ct each diamond studs in platinum.", "2.5", "1", "1"},
            {"Gold Hoop Earrings", "9800", "Medium hoops in 22K yellow gold.", "5.0", "1", "0"},
            {"Drop Pearl Earrings", "6500", "Elegant pearl drops on gold hooks.", "3.2", "0", "1"},
            {"Chandelier Earrings", "18000", "Statement chandelier design with crystal accents.", "6.8", "1", "0"},
            {"Huggie Earrings", "7200", "Small huggie hoops with pavé diamonds.", "2.8", "0", "1"},
            {"Ear Cuff Set", "4500", "Set of 3 minimalist ear cuffs in gold.", "1.5", "0", "0"},
            {"Jhumka Earrings", "12000", "Traditional jhumka design in antique gold.", "7.5", "1", "1"}
        };
        String[][] pendants = {
            {"Heart Pendant", "8500", "Polished heart pendant in rose gold.", "3.0", "0", "1"},
            {"Cross Pendant", "11000", "Diamond-studded cross in white gold.", "4.2", "1", "0"},
            {"Evil Eye Pendant", "5200", "Blue enamel evil eye with gold frame.", "2.8", "0", "1"},
            {"Initial Pendant", "6800", "Custom initial letter in 18K gold.", "3.5", "0", "0"},
            {"Moonstone Pendant", "9500", "Rainbow moonstone cabochon in silver setting.", "5.0", "1", "0"},
            {"Lotus Pendant", "7200", "Delicate lotus flower design in gold.", "3.8", "1", "1"},
            {"Locket Pendant", "13000", "Vintage oval locket in yellow gold.", "6.0", "0", "0"}
        };
        String[][] chains = {
            {"Box Chain 18K", "15000", "Classic box chain in 18K yellow gold.", "8.0", "1", "1"},
            {"Rope Chain", "12500", "Twisted rope design in gold.", "10.0", "0", "0"},
            {"Figaro Chain", "9800", "Italian figaro pattern in sterling silver.", "7.5", "0", "1"},
            {"Cuban Link Chain", "22000", "Bold Cuban link in heavy gold.", "18.0", "1", "0"},
            {"Snake Chain", "7500", "Sleek snake chain in polished silver.", "5.0", "0", "1"},
            {"Singapore Chain", "6200", "Twisted Singapore design in gold plate.", "4.5", "0", "0"},
            {"Wheat Chain", "11000", "Woven wheat pattern in yellow gold.", "9.0", "1", "0"}
        };

        String[][][] allData = {rings, necklaces, bracelets, earrings, pendants, chains};
        String[] categories = {"Rings", "Necklaces", "Bracelets", "Earrings", "Pendants", "Chains"};
        String[] imgNames = {"ring_product", "necklace_product", "bracelet_product", "earring_product", "pendant_product", "chain_product"};

        for (int c = 0; c < allData.length; c++) {
            for (int p = 0; p < allData[c].length; p++) {
                String[] d = allData[c][p];
                String img = imgNames[c];
                double price = Double.parseDouble(d[1]);
                double weight = Double.parseDouble(d[3]);
                ContentValues v = new ContentValues();
                v.put("name", d[0]);
                v.put("category", categories[c]);
                v.put("image_name", img);
                v.put("weight", weight);
                v.put("price_per_gram", price / weight);
                v.put("final_price", price);
                v.put("description", d[2]);
                v.put("stock", 5 + (p * 2));
                v.put("is_featured", Integer.parseInt(d[4]));
                v.put("is_new_arrival", Integer.parseInt(d[5]));
                db.insert("products", null, v);
            }
        }
    }

    // === USER ===
    public long registerUser(User user) {
        ContentValues v = new ContentValues();
        v.put("name", user.getName()); v.put("email", user.getEmail());
        v.put("password", user.getPassword()); v.put("phone", user.getPhone());
        return getWritableDatabase().insert("users", null, v);
    }
    public User loginUser(String email, String password) {
        Cursor c = getReadableDatabase().query("users", null, "email=? AND password=?", new String[]{email, password}, null, null, null);
        User u = null; if (c.moveToFirst()) u = cursorToUser(c); c.close(); return u;
    }
    public User getUserById(int id) {
        Cursor c = getReadableDatabase().query("users", null, "id=?", new String[]{String.valueOf(id)}, null, null, null);
        User u = null; if (c.moveToFirst()) u = cursorToUser(c); c.close(); return u;
    }
    public boolean isEmailExists(String email) {
        Cursor c = getReadableDatabase().query("users", new String[]{"id"}, "email=?", new String[]{email}, null, null, null);
        boolean e = c.getCount() > 0; c.close(); return e;
    }
    private User cursorToUser(Cursor c) {
        return new User(c.getInt(c.getColumnIndexOrThrow("id")), c.getString(c.getColumnIndexOrThrow("name")),
            c.getString(c.getColumnIndexOrThrow("email")), c.getString(c.getColumnIndexOrThrow("password")),
            c.getString(c.getColumnIndexOrThrow("phone")));
    }
    public void updateUser(int userId, String name, String phone) {
        ContentValues v = new ContentValues(); v.put("name", name); v.put("phone", phone);
        getWritableDatabase().update("users", v, "id=?", new String[]{String.valueOf(userId)});
    }

    // === PRODUCTS ===
    public List<Product> getAllProducts() { return queryProducts(null, null, "name"); }
    public Product getProductById(int id) {
        Cursor c = getReadableDatabase().query("products", null, "id=?", new String[]{String.valueOf(id)}, null, null, null);
        Product p = null; if (c.moveToFirst()) p = cursorToProduct(c); c.close(); return p;
    }
    public List<Product> getProductsByCategory(String cat) { return queryProducts("category=?", new String[]{cat}, "name"); }
    public List<Product> searchProducts(String q) { return queryProducts("name LIKE ?", new String[]{"%" + q + "%"}, "name"); }
    public List<Product> getPopularProducts(int limit) { return queryProducts(null, null, "stock ASC", limit); }
    public List<Product> getFeaturedProducts() { return queryProducts("is_featured=1", null, "name"); }
    public List<Product> getNewArrivals() { return queryProducts("is_new_arrival=1", null, "id DESC"); }
    public List<Product> getBestSellers() { return queryProducts(null, null, "stock ASC", 8); }
    public List<Product> getProductsSorted(String sort) {
        String o; switch(sort) { case "price_asc": o="final_price ASC"; break; case "price_desc": o="final_price DESC"; break; case "name_asc": o="name ASC"; break; default: o="stock ASC"; }
        return queryProducts(null, null, o);
    }
    public List<Product> getProductsByCategorySorted(String cat, String sort) {
        String o; switch(sort) { case "price_asc": o="final_price ASC"; break; case "price_desc": o="final_price DESC"; break; case "name_asc": o="name ASC"; break; default: o="stock ASC"; }
        return queryProducts("category=?", new String[]{cat}, o);
    }
    public List<String> getAllCategories() {
        List<String> cats = new ArrayList<>();
        Cursor c = getReadableDatabase().rawQuery("SELECT DISTINCT category FROM products ORDER BY category", null);
        while (c.moveToNext()) cats.add(c.getString(0)); c.close(); return cats;
    }
    public void reduceStock(int productId, int qty) {
        getWritableDatabase().execSQL("UPDATE products SET stock = stock - ? WHERE id = ? AND stock >= ?",
            new Object[]{qty, productId, qty});
    }
    private List<Product> queryProducts(String sel, String[] args, String order) { return queryProducts(sel, args, order, 0); }
    private List<Product> queryProducts(String sel, String[] args, String order, int limit) {
        List<Product> list = new ArrayList<>();
        Cursor c = getReadableDatabase().query("products", null, sel, args, null, null, order, limit > 0 ? String.valueOf(limit) : null);
        while (c.moveToNext()) list.add(cursorToProduct(c)); c.close(); return list;
    }
    private Product cursorToProduct(Cursor c) {
        int featIdx = c.getColumnIndex("is_featured");
        int newIdx = c.getColumnIndex("is_new_arrival");
        return new Product(c.getInt(c.getColumnIndexOrThrow("id")), c.getString(c.getColumnIndexOrThrow("name")),
            c.getString(c.getColumnIndexOrThrow("category")), c.getString(c.getColumnIndexOrThrow("image_name")),
            c.getDouble(c.getColumnIndexOrThrow("weight")), c.getDouble(c.getColumnIndexOrThrow("price_per_gram")),
            c.getDouble(c.getColumnIndexOrThrow("final_price")), c.getString(c.getColumnIndexOrThrow("description")),
            c.getInt(c.getColumnIndexOrThrow("stock")), featIdx >= 0 ? c.getInt(featIdx) : 0, newIdx >= 0 ? c.getInt(newIdx) : 0);
    }

    // === CART ===
    public long addToCart(int userId, int productId) { return addToCartWithQuantity(userId, productId, 1); }
    public long addToCartWithQuantity(int userId, int productId, int quantity) {
        SQLiteDatabase db = getWritableDatabase();
        Cursor c = db.query("cart", null, "user_id=? AND product_id=?", new String[]{String.valueOf(userId), String.valueOf(productId)}, null, null, null);
        if (c.moveToFirst()) {
            int q = c.getInt(c.getColumnIndexOrThrow("quantity")); int cid = c.getInt(c.getColumnIndexOrThrow("id")); c.close();
            ContentValues v = new ContentValues(); v.put("quantity", q + quantity);
            return db.update("cart", v, "id=?", new String[]{String.valueOf(cid)});
        }
        c.close(); ContentValues v = new ContentValues(); v.put("user_id", userId); v.put("product_id", productId); v.put("quantity", quantity);
        return db.insert("cart", null, v);
    }
    public List<CartItem> getCartItems(int userId) {
        List<CartItem> items = new ArrayList<>();
        Cursor c = getReadableDatabase().rawQuery("SELECT c.id,c.user_id,c.product_id,c.quantity,p.name,p.category,p.image_name,p.weight,p.price_per_gram,p.final_price,p.description,p.stock FROM cart c INNER JOIN products p ON c.product_id=p.id WHERE c.user_id=?", new String[]{String.valueOf(userId)});
        while (c.moveToNext()) {
            CartItem item = new CartItem(); item.setId(c.getInt(0)); item.setUserId(c.getInt(1)); item.setProductId(c.getInt(2)); item.setQuantity(c.getInt(3));
            Product p = new Product(); p.setId(item.getProductId()); p.setName(c.getString(4)); p.setCategory(c.getString(5)); p.setImageName(c.getString(6));
            p.setWeight(c.getDouble(7)); p.setPricePerGram(c.getDouble(8)); p.setFinalPrice(c.getDouble(9)); p.setDescription(c.getString(10)); p.setStock(c.getInt(11));
            item.setProduct(p); items.add(item);
        }
        c.close(); return items;
    }
    public int updateCartQuantity(int cartId, int qty) { ContentValues v = new ContentValues(); v.put("quantity", qty); return getWritableDatabase().update("cart", v, "id=?", new String[]{String.valueOf(cartId)}); }
    public int removeFromCart(int cartId) { return getWritableDatabase().delete("cart", "id=?", new String[]{String.valueOf(cartId)}); }
    public void clearCart(int userId) { getWritableDatabase().delete("cart", "user_id=?", new String[]{String.valueOf(userId)}); }
    public int getCartItemCount(int userId) {
        Cursor c = getReadableDatabase().rawQuery("SELECT SUM(quantity) FROM cart WHERE user_id=?", new String[]{String.valueOf(userId)});
        int n = 0; if (c.moveToFirst()) n = c.getInt(0); c.close(); return n;
    }
    public double getCartTotal(int userId) { double t = 0; for (CartItem i : getCartItems(userId)) t += i.getItemTotal(); return t; }

    // === WISHLIST ===
    public void toggleWishlist(int userId, int productId) {
        if (isInWishlist(userId, productId)) getWritableDatabase().delete("wishlist", "user_id=? AND product_id=?", new String[]{String.valueOf(userId), String.valueOf(productId)});
        else { ContentValues v = new ContentValues(); v.put("user_id", userId); v.put("product_id", productId); getWritableDatabase().insertWithOnConflict("wishlist", null, v, SQLiteDatabase.CONFLICT_IGNORE); }
    }
    public boolean isInWishlist(int userId, int productId) {
        Cursor c = getReadableDatabase().query("wishlist", new String[]{"id"}, "user_id=? AND product_id=?", new String[]{String.valueOf(userId), String.valueOf(productId)}, null, null, null);
        boolean e = c.getCount() > 0; c.close(); return e;
    }
    public List<Product> getWishlistProducts(int userId) {
        List<Product> list = new ArrayList<>();
        Cursor c = getReadableDatabase().rawQuery("SELECT p.* FROM products p INNER JOIN wishlist w ON p.id=w.product_id WHERE w.user_id=?", new String[]{String.valueOf(userId)});
        while (c.moveToNext()) list.add(cursorToProduct(c)); c.close(); return list;
    }
    public int getWishlistCount(int userId) { Cursor c = getReadableDatabase().rawQuery("SELECT COUNT(*) FROM wishlist WHERE user_id=?", new String[]{String.valueOf(userId)}); int n = 0; if (c.moveToFirst()) n = c.getInt(0); c.close(); return n; }

    // === RECENTLY VIEWED ===
    public void addRecentlyViewed(int userId, int productId) {
        SQLiteDatabase db = getWritableDatabase();
        db.delete("recently_viewed", "user_id=? AND product_id=?", new String[]{String.valueOf(userId), String.valueOf(productId)});
        ContentValues v = new ContentValues(); v.put("user_id", userId); v.put("product_id", productId);
        v.put("viewed_at", new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(new Date()));
        db.insert("recently_viewed", null, v);
        db.execSQL("DELETE FROM recently_viewed WHERE user_id=? AND id NOT IN (SELECT id FROM recently_viewed WHERE user_id=? ORDER BY viewed_at DESC LIMIT 10)", new String[]{String.valueOf(userId), String.valueOf(userId)});
    }
    public List<Product> getRecentlyViewed(int userId, int limit) {
        List<Product> list = new ArrayList<>();
        Cursor c = getReadableDatabase().rawQuery("SELECT p.* FROM products p INNER JOIN recently_viewed r ON p.id=r.product_id WHERE r.user_id=? ORDER BY r.viewed_at DESC LIMIT ?", new String[]{String.valueOf(userId), String.valueOf(limit)});
        while (c.moveToNext()) list.add(cursorToProduct(c)); c.close(); return list;
    }

    // === ORDERS ===
    public long placeOrder(int userId, String address, String phone) {
        SQLiteDatabase db = getWritableDatabase(); db.beginTransaction(); long orderId = -1;
        try {
            List<CartItem> items = getCartItems(userId); if (items.isEmpty()) return -1;
            double total = 0; for (CartItem i : items) total += i.getItemTotal();
            ContentValues ov = new ContentValues(); ov.put("user_id", userId); ov.put("address", address); ov.put("phone", phone);
            ov.put("total_amount", total); ov.put("status", "Placed");
            ov.put("date_time", new SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault()).format(new Date()));
            orderId = db.insert("orders", null, ov); if (orderId == -1) return -1;
            for (CartItem i : items) {
                ContentValues iv = new ContentValues(); iv.put("order_id", orderId); iv.put("product_id", i.getProductId());
                iv.put("product_name", i.getProduct().getName()); iv.put("quantity", i.getQuantity()); iv.put("price", i.getProduct().getFinalPrice());
                db.insert("order_items", null, iv);
                reduceStock(i.getProductId(), i.getQuantity());
            }
            db.delete("cart", "user_id=?", new String[]{String.valueOf(userId)}); db.setTransactionSuccessful();
        } finally { db.endTransaction(); }
        return orderId;
    }
    public List<Order> getOrdersByUser(int userId) {
        List<Order> orders = new ArrayList<>();
        Cursor c = getReadableDatabase().query("orders", null, "user_id=?", new String[]{String.valueOf(userId)}, null, null, "date_time DESC");
        while (c.moveToNext()) {
            Order o = new Order(c.getInt(c.getColumnIndexOrThrow("id")), c.getInt(c.getColumnIndexOrThrow("user_id")),
                c.getString(c.getColumnIndexOrThrow("address")), c.getString(c.getColumnIndexOrThrow("phone")),
                c.getDouble(c.getColumnIndexOrThrow("total_amount")), c.getString(c.getColumnIndexOrThrow("status")),
                c.getString(c.getColumnIndexOrThrow("date_time")));
            o.setOrderItems(getOrderItems(o.getId())); orders.add(o);
        } c.close(); return orders;
    }
    public List<Order.OrderItem> getOrderItems(int orderId) {
        List<Order.OrderItem> items = new ArrayList<>();
        Cursor c = getReadableDatabase().query("order_items", null, "order_id=?", new String[]{String.valueOf(orderId)}, null, null, null);
        while (c.moveToNext()) items.add(new Order.OrderItem(c.getInt(c.getColumnIndexOrThrow("id")), c.getInt(c.getColumnIndexOrThrow("order_id")),
            c.getInt(c.getColumnIndexOrThrow("product_id")), c.getString(c.getColumnIndexOrThrow("product_name")),
            c.getInt(c.getColumnIndexOrThrow("quantity")), c.getDouble(c.getColumnIndexOrThrow("price"))));
        c.close(); return items;
    }
    public int getOrderCount(int userId) { Cursor c = getReadableDatabase().rawQuery("SELECT COUNT(*) FROM orders WHERE user_id=?", new String[]{String.valueOf(userId)}); int n = 0; if (c.moveToFirst()) n = c.getInt(0); c.close(); return n; }

    // === ADMIN ===
    public int getTotalProductCount() { Cursor c = getReadableDatabase().rawQuery("SELECT COUNT(*) FROM products", null); int n = 0; if (c.moveToFirst()) n = c.getInt(0); c.close(); return n; }
    public int getTotalOrderCount() { Cursor c = getReadableDatabase().rawQuery("SELECT COUNT(*) FROM orders", null); int n = 0; if (c.moveToFirst()) n = c.getInt(0); c.close(); return n; }
    public int getTotalUserCount() { Cursor c = getReadableDatabase().rawQuery("SELECT COUNT(*) FROM users", null); int n = 0; if (c.moveToFirst()) n = c.getInt(0); c.close(); return n; }

    public List<Order> getAllOrders() {
        List<Order> orders = new ArrayList<>();
        Cursor c = getReadableDatabase().query("orders", null, null, null, null, null, "id DESC");
        while (c.moveToNext()) {
            Order o = new Order(c.getInt(c.getColumnIndexOrThrow("id")), c.getInt(c.getColumnIndexOrThrow("user_id")),
                c.getString(c.getColumnIndexOrThrow("address")), c.getString(c.getColumnIndexOrThrow("phone")),
                c.getDouble(c.getColumnIndexOrThrow("total_amount")), c.getString(c.getColumnIndexOrThrow("status")),
                c.getString(c.getColumnIndexOrThrow("date_time")));
            o.setOrderItems(getOrderItems(o.getId())); orders.add(o);
        } c.close(); return orders;
    }

    public List<User> getAllUsers() {
        List<User> users = new ArrayList<>();
        Cursor c = getReadableDatabase().query("users", null, null, null, null, null, "id DESC");
        while (c.moveToNext()) users.add(cursorToUser(c));
        c.close(); return users;
    }

    public void updateOrderStatus(int orderId, String status) {
        ContentValues v = new ContentValues(); v.put("status", status);
        getWritableDatabase().update("orders", v, "id=?", new String[]{String.valueOf(orderId)});
    }

    public long adminAddProduct(String name, String category, double price, String description, String imageName) {
        ContentValues v = new ContentValues();
        v.put("name", name); v.put("category", category); v.put("image_name", imageName);
        v.put("weight", 5.0); v.put("price_per_gram", price / 5.0); v.put("final_price", price);
        v.put("description", description); v.put("stock", 10);
        v.put("is_featured", 0); v.put("is_new_arrival", 1);
        return getWritableDatabase().insert("products", null, v);
    }

    public int adminUpdateProduct(int id, String name, String category, double price, String description) {
        ContentValues v = new ContentValues();
        v.put("name", name); v.put("category", category); v.put("final_price", price);
        v.put("price_per_gram", price / 5.0); v.put("description", description);
        return getWritableDatabase().update("products", v, "id=?", new String[]{String.valueOf(id)});
    }

    public int adminDeleteProduct(int id) {
        return getWritableDatabase().delete("products", "id=?", new String[]{String.valueOf(id)});
    }

    public int adminDeleteUser(int userId) {
        SQLiteDatabase d = getWritableDatabase();
        d.delete("cart", "user_id=?", new String[]{String.valueOf(userId)});
        d.delete("wishlist", "user_id=?", new String[]{String.valueOf(userId)});
        d.delete("recently_viewed", "user_id=?", new String[]{String.valueOf(userId)});
        return d.delete("users", "id=?", new String[]{String.valueOf(userId)});
    }

    public int getPendingOrderCount() { Cursor c = getReadableDatabase().rawQuery("SELECT COUNT(*) FROM orders WHERE status='Placed'", null); int n=0; if(c.moveToFirst()) n=c.getInt(0); c.close(); return n; }
    public int getCompletedOrderCount() { Cursor c = getReadableDatabase().rawQuery("SELECT COUNT(*) FROM orders WHERE status='Delivered'", null); int n=0; if(c.moveToFirst()) n=c.getInt(0); c.close(); return n; }
    public double getTotalRevenue() { Cursor c = getReadableDatabase().rawQuery("SELECT COALESCE(SUM(total_amount),0) FROM orders WHERE status='Delivered'", null); double n=0; if(c.moveToFirst()) n=c.getDouble(0); c.close(); return n; }
}
