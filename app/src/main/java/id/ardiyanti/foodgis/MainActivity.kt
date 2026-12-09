package id.ardiyanti.foodgis

import android.Manifest
import android.annotation.SuppressLint
import android.app.Activity
import android.content.ContentValues
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationManager
import android.location.LocationListener
import android.os.Bundle
import android.os.Looper
import android.webkit.JavascriptInterface
import android.webkit.WebChromeClient
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.webkit.WebViewAssetLoader
import org.json.JSONArray
import org.json.JSONObject
import java.security.MessageDigest
import java.security.SecureRandom
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

class MainActivity : AppCompatActivity() {
    private lateinit var web: WebView
    private lateinit var store: FoodDatabase
    private val locationPermission = registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { result ->
        val granted = result.values.any { it }
        web.evaluateJavascript("window.onNativeLocationPermission && window.onNativeLocationPermission($granted)", null)
    }

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        store = FoodDatabase(this)
        web = WebView(this)
        web.settings.javaScriptEnabled = true
        web.settings.domStorageEnabled = true
        web.settings.setGeolocationEnabled(false)
        web.webViewClient = WebViewClient()
        web.webChromeClient = WebChromeClient()
        web.addJavascriptInterface(FoodBridge(this, store), "NativeFoodGIS")
        val loader = WebViewAssetLoader.Builder()
            .addPathHandler("/assets/", WebViewAssetLoader.AssetsPathHandler(this))
            .build()
        web.webViewClient = object : WebViewClient() {
            override fun shouldInterceptRequest(view: WebView, request: android.webkit.WebResourceRequest) = loader.shouldInterceptRequest(request.url)
        }
        setContentView(web)
        web.loadUrl("https://appassets.androidplatform.net/assets/index.html")
    }

    fun askLocationPermission() {
        locationPermission.launch(arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION))
    }
    fun requestLocationPermission() = runOnUiThread { askLocationPermission() }

    @Suppress("DEPRECATION")
    fun requestOneLocation() {
        val manager = getSystemService(Context.LOCATION_SERVICE) as LocationManager
        val provider = try {
            when {
                manager.isProviderEnabled(LocationManager.GPS_PROVIDER) -> LocationManager.GPS_PROVIDER
                manager.isProviderEnabled(LocationManager.NETWORK_PROVIDER) -> LocationManager.NETWORK_PROVIDER
                else -> null
            }
        } catch (_: Exception) { null }
        if (provider == null) {
            web.evaluateJavascript("window.onNativeLocationError && window.onNativeLocationError('Aktifkan layanan lokasi perangkat lalu coba lagi.')", null)
            return
        }
        var active = true
        var listener: LocationListener? = null
        val timeout = object : Runnable {
            override fun run() {
                if (!active) return
                active = false
                listener?.let { manager.removeUpdates(it) }
                web.evaluateJavascript("window.onNativeLocationError && window.onNativeLocationError('GPS belum mendapat posisi terbaru. Pastikan layanan lokasi aktif lalu coba lagi.')", null)
            }
        }
        val handler = android.os.Handler(Looper.getMainLooper())
        listener = object : LocationListener {
            override fun onLocationChanged(location: Location) {
                if (!active) return
                active = false
                handler.removeCallbacks(timeout)
                manager.removeUpdates(this)
                web.evaluateJavascript("window.onNativeLocationFix && window.onNativeLocationFix(${location.latitude},${location.longitude},${location.accuracy})", null)
            }
            override fun onProviderEnabled(provider: String) = Unit
            override fun onProviderDisabled(provider: String) = Unit
        }
        try {
            manager.requestLocationUpdates(provider, 0L, 0f, listener!!, Looper.getMainLooper())
            handler.postDelayed(timeout, 20000L)
        } catch (_: SecurityException) {
            active = false
            web.evaluateJavascript("window.onNativeLocationError && window.onNativeLocationError('Izin lokasi belum diberikan.')", null)
        }
    }
}

private class FoodBridge(private val activity: MainActivity, private val db: FoodDatabase) {
    @JavascriptInterface fun getAllData(userId: Int): String = db.allData(userId).toString()
    @JavascriptInterface fun register(name: String, email: String, password: String, role: String): String = db.register(name, email, password, role)
    @JavascriptInterface fun login(email: String, password: String): String = db.login(email, password)
    @JavascriptInterface fun placeOrder(payload: String): String = db.placeOrder(payload)
    @JavascriptInterface fun claimOrder(orderId: Int, userId: Int): String = db.claimOrder(orderId, userId)
    @JavascriptInterface fun updateOrder(orderId: Int, userId: Int, status: String): String = db.updateOrder(orderId, userId, status)
    @JavascriptInterface fun saveCourierLocation(orderId: Int, userId: Int, latitude: Double, longitude: Double): String = db.saveCourierLocation(orderId, userId, latitude, longitude)
    @JavascriptInterface fun requestLocationPermission() = activity.requestLocationPermission()
    @JavascriptInterface fun requestFreshLocation(): String {
        val context = activity
        val granted = context.checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED ||
            context.checkSelfPermission(Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
        if (!granted) return JSONObject().put("permission", true).toString()
        activity.requestOneLocation()
        return JSONObject().put("pending", true).toString()
    }
    @JavascriptInterface fun currentLocation(): String {
        val context = activity
        val granted = context.checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED ||
            context.checkSelfPermission(Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
        if (!granted) return JSONObject().put("permission", "required").toString()
        return try {
            val manager = context.getSystemService(Context.LOCATION_SERVICE) as LocationManager
            val location: Location? = listOf(LocationManager.GPS_PROVIDER, LocationManager.NETWORK_PROVIDER)
                .asSequence().mapNotNull { provider -> try { manager.getLastKnownLocation(provider) } catch (_: SecurityException) { null } }
                .maxByOrNull { it.time }
            if (location == null) { activity.requestOneLocation(); JSONObject().put("pending", true).toString() }
            else JSONObject().put("latitude", location.latitude).put("longitude", location.longitude).put("accuracy", location.accuracy).toString()
        } catch (_: Exception) { JSONObject().put("error", "Lokasi tidak tersedia pada perangkat ini.").toString() }
    }
}

private class FoodDatabase(context: Context) : android.database.sqlite.SQLiteOpenHelper(context, "ardiyanti_food_gis.db", null, 3) {
    override fun onConfigure(db: android.database.sqlite.SQLiteDatabase) { super.onConfigure(db); db.setForeignKeyConstraintsEnabled(true) }
    override fun onCreate(db: android.database.sqlite.SQLiteDatabase) {
        db.execSQL("CREATE TABLE users(user_id INTEGER PRIMARY KEY AUTOINCREMENT, name TEXT NOT NULL, email TEXT UNIQUE NOT NULL, password_hash TEXT NOT NULL, role TEXT NOT NULL DEFAULT 'customer')")
        db.execSQL("CREATE TABLE restaurants(restaurant_id INTEGER PRIMARY KEY, name TEXT NOT NULL, category TEXT NOT NULL, address TEXT NOT NULL, latitude REAL NOT NULL, longitude REAL NOT NULL, rating REAL NOT NULL, open_now INTEGER NOT NULL DEFAULT 1)")
        db.execSQL("CREATE TABLE foods(food_id INTEGER PRIMARY KEY, restaurant_id INTEGER NOT NULL REFERENCES restaurants(restaurant_id), name TEXT NOT NULL, description TEXT NOT NULL, price INTEGER NOT NULL, emoji TEXT NOT NULL, photo TEXT NOT NULL)")
        db.execSQL("CREATE TABLE orders(order_id INTEGER PRIMARY KEY AUTOINCREMENT, user_id INTEGER NOT NULL REFERENCES users(user_id), restaurant_id INTEGER NOT NULL REFERENCES restaurants(restaurant_id), created_at TEXT NOT NULL, total INTEGER NOT NULL, address TEXT NOT NULL, latitude REAL, longitude REAL, status TEXT NOT NULL, courier_id INTEGER REFERENCES users(user_id), items_summary TEXT NOT NULL DEFAULT '')")
        db.execSQL("CREATE TABLE order_details(detail_id INTEGER PRIMARY KEY AUTOINCREMENT, order_id INTEGER NOT NULL REFERENCES orders(order_id), food_id INTEGER NOT NULL REFERENCES foods(food_id), quantity INTEGER NOT NULL, price INTEGER NOT NULL)")
        db.execSQL("CREATE TABLE couriers(courier_id INTEGER PRIMARY KEY, name TEXT NOT NULL, phone TEXT NOT NULL)")
        db.execSQL("CREATE TABLE delivery_locations(delivery_id INTEGER PRIMARY KEY AUTOINCREMENT, order_id INTEGER NOT NULL REFERENCES orders(order_id), latitude REAL NOT NULL, longitude REAL NOT NULL, timestamp TEXT NOT NULL)")
        seedRestaurants(db)
        seedFoods(db)
        seedAdditionalFoods(db)
        db.execSQL("INSERT INTO couriers(courier_id,name,phone) VALUES(1,'Raka Pratama','081200000101'),(2,'Nisa Putri','081200000102')")
    }
    override fun onUpgrade(db: android.database.sqlite.SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        if (oldVersion < 2) seedAdditionalFoods(db)
        if (oldVersion < 3) {
            db.execSQL("ALTER TABLE orders ADD COLUMN courier_id INTEGER REFERENCES users(user_id)")
            db.execSQL("ALTER TABLE orders ADD COLUMN items_summary TEXT NOT NULL DEFAULT ''")
            db.execSQL("UPDATE orders SET status='Dalam perjalanan mengantar' WHERE status='Dalam perjalanan'")
            db.execSQL("UPDATE orders SET status='Selesai diantarkan' WHERE status='Selesai'")
        }
    }

    private fun seedRestaurants(db: android.database.sqlite.SQLiteDatabase) {
        val rows = listOf(
            arrayOf(1,"Dago Kitchen","Nusantara","Jl. Ir. H. Juanda, Dago",-6.8848,107.6134,4.8),
            arrayOf(2,"Kopi & Nasi Cikapayang","Kopi, Rice Bowl","Jl. Cikapayang, Dago",-6.8918,107.6122,4.7),
            arrayOf(3,"Warung Sari Sunda","Sunda","Jl. Tubagus Ismail, Coblong",-6.8857,107.6170,4.6),
            arrayOf(4,"Mie Kocok Ciumbuleuit","Mi, Sup","Jl. Ciumbuleuit, Hegarmanah",-6.8729,107.6068,4.7),
            arrayOf(5,"Ayam Bakar Taman Sari","Ayam, Nusantara","Jl. Tamansari, Bandung Wetan",-6.8990,107.6087,4.5),
            arrayOf(6,"Bowl Sehat Setiabudi","Sehat, Rice Bowl","Jl. Setiabudi, Hegarmanah",-6.8739,107.5968,4.8),
            arrayOf(7,"Roti Bakar Ganesha","Roti, Camilan","Jl. Ganesha, Coblong",-6.8910,107.6100,4.6),
            arrayOf(8,"Bakso Merapi Dago","Bakso, Mi","Jl. Hasanudin, Lebak Gede",-6.8951,107.6151,4.5),
            arrayOf(9,"Sate Maranggi Pahlawan","Sate, Sunda","Jl. Pahlawan, Cibeunying Kaler",-6.9002,107.6303,4.7),
            arrayOf(10,"Nasi Goreng Dipatiukur","Nasi, Chinese","Jl. Dipatiukur, Lebak Gede",-6.8892,107.6154,4.4)
        )
        rows.forEach { r -> db.execSQL("INSERT INTO restaurants VALUES(?,?,?,?,?,?,?,1)", r) }
    }
    private fun seedFoods(db: android.database.sqlite.SQLiteDatabase) {
        val items = listOf(
            arrayOf(1,1,"Nasi Ayam Lengkuas","Ayam goreng, nasi hangat, sambal",28000,"🍗"), arrayOf(2,1,"Soto Bandung","Soto daging dan lobak",30000,"🍲"),
            arrayOf(3,2,"Rice Bowl Sambal Matah","Ayam crispy dan sambal segar",27000,"🍚"), arrayOf(4,2,"Es Kopi Susu Gula Aren","Kopi susu dingin",19000,"🧋"),
            arrayOf(5,3,"Nasi Liwet Komplit","Nasi liwet dan lauk Sunda",32000,"🍛"), arrayOf(6,3,"Karedok Segar","Sayuran dan bumbu kacang",22000,"🥗"),
            arrayOf(7,4,"Mie Kocok Spesial","Kikil, mi, dan kuah kaldu",30000,"🍜"), arrayOf(8,4,"Batagor Kuah","Batagor dengan kuah gurih",24000,"🥣"),
            arrayOf(9,5,"Ayam Bakar Madu","Ayam bakar dengan nasi",31000,"🍗"), arrayOf(10,5,"Tahu Gejrot","Tahu dengan kuah gula aren",16000,"🥢"),
            arrayOf(11,6,"Bowl Ayam Teriyaki","Ayam, sayur, dan nasi merah",33000,"🥙"), arrayOf(12,6,"Smoothie Pisang","Pisang dan yoghurt",21000,"🍌"),
            arrayOf(13,7,"Roti Bakar Cokelat Keju","Roti panggang isi cokelat dan keju",23000,"🍞"), arrayOf(14,7,"Pisang Keju","Pisang panggang dan keju",20000,"🍌"),
            arrayOf(15,8,"Bakso Urat","Bakso sapi dan mi",27000,"🍲"), arrayOf(16,8,"Yamin Manis","Mi ayam kecap khas Bandung",26000,"🍜"),
            arrayOf(17,9,"Sate Maranggi","Sate sapi dengan sambal tomat",35000,"🍢"), arrayOf(18,9,"Nasi Tutug Oncom","Nasi oncom dan ayam goreng",29000,"🍱"),
            arrayOf(19,10,"Nasi Goreng Kampung","Nasi goreng dan telur",25000,"🍳"), arrayOf(20,10,"Kwetiau Goreng","Kwetiau, sayur, dan telur",28000,"🍝")
        )
        items.forEach { f -> db.execSQL("INSERT INTO foods VALUES(?,?,?,?,?,?,?)", f + "images/food/food-${(f[1] as Int).toString().padStart(2, '0')}.jpg") }
    }
    private fun seedAdditionalFoods(db: android.database.sqlite.SQLiteDatabase) {
        val items = listOf(
            arrayOf(21,1,"Lotek Bandung","Sayuran, tahu, dan bumbu kacang khas Sunda",24000,"🥗"),
            arrayOf(22,2,"Cuanki Bandung","Bakso, tahu, siomai, dan pangsit dalam kuah kaldu",22000,"🍲"),
            arrayOf(23,3,"Surabi Oncom Pedas","Surabi tepung beras dengan topping oncom",18000,"🥞"),
            arrayOf(24,4,"Seblak Ceker","Kerupuk, telur, ceker, dan kuah kencur pedas",25000,"🌶️"),
            arrayOf(25,5,"Kupat Tahu Bandung","Ketupat, tahu, tauge, dan saus kacang",22000,"🥜"),
            arrayOf(26,6,"Cireng Bumbu Rujak","Aci goreng kenyal dengan sambal rujak",16000,"🍘"),
            arrayOf(27,7,"Colenak Peuyeum","Peuyeum bakar dengan kelapa dan gula",20000,"🍠"),
            arrayOf(28,8,"Batagor Bandung","Bakso tahu goreng dengan saus kacang",28000,"🥟"),
            arrayOf(29,9,"Nasi Timbel Komplit","Nasi daun pisang, ayam, tahu, tempe, dan lalapan",32000,"🍱"),
            arrayOf(30,10,"Es Goyobod Bandung","Minuman dingin santan, alpukat, dan hunkwe",18000,"🥤")
        )
        items.forEach { f -> db.execSQL("INSERT OR IGNORE INTO foods VALUES(?,?,?,?,?,?,?)", f + "images/food/food-${(f[1] as Int).toString().padStart(2, '0')}.jpg") }
    }

    fun allData(userId: Int): JSONObject {
        val result = JSONObject()
        result.put("restaurants", rows("SELECT * FROM restaurants"))
        result.put("foods", rows("SELECT * FROM foods"))
        val courier = readableDatabase.rawQuery("SELECT role FROM users WHERE user_id=?", arrayOf(userId.toString())).use { it.moveToFirst() && it.getString(0) == "courier" }
        val orderSql = "SELECT o.*,r.name AS restaurant_name,u.name AS customer_name,c.name AS courier_name FROM orders o JOIN restaurants r ON r.restaurant_id=o.restaurant_id JOIN users u ON u.user_id=o.user_id LEFT JOIN users c ON c.user_id=o.courier_id ${if (courier) "WHERE o.courier_id IS NULL OR o.courier_id=?" else "WHERE o.user_id=?"} ORDER BY o.order_id DESC"
        result.put("orders", rows(orderSql, arrayOf(userId.toString())))
        result.put("couriers", rows("SELECT * FROM couriers"))
        val locationSql = "SELECT * FROM delivery_locations WHERE order_id IN (SELECT order_id FROM orders WHERE ${if (courier) "courier_id=?" else "user_id=?"}) ORDER BY delivery_id DESC"
        result.put("deliveryLocations", rows(locationSql, arrayOf(userId.toString())))
        return result
    }
    private fun rows(sql: String, args: Array<String>? = null): JSONArray {
        val arr = JSONArray(); readableDatabase.rawQuery(sql, args).use { c ->
            while (c.moveToNext()) { val o = JSONObject(); for (i in 0 until c.columnCount) { val v: Any? = when(c.getType(i)) { android.database.Cursor.FIELD_TYPE_INTEGER -> c.getLong(i); android.database.Cursor.FIELD_TYPE_FLOAT -> c.getDouble(i); android.database.Cursor.FIELD_TYPE_BLOB -> c.getBlob(i).toString(); android.database.Cursor.FIELD_TYPE_NULL -> JSONObject.NULL; else -> c.getString(i) }; o.put(c.getColumnName(i), v) }; arr.put(o) }
        }; return arr
    }
    @Synchronized fun register(name: String, email: String, password: String, role: String): String = try {
        if (name.trim().length < 2 || password.length < 6 || role !in setOf("customer", "courier")) throw IllegalArgumentException()
        val cv = ContentValues().apply { put("name", name.trim()); put("email", email.trim().lowercase()); put("password_hash", hash(password)); put("role", role) }
        val id = writableDatabase.insertOrThrow("users", null, cv); JSONObject().put("ok", true).put("userId", id).put("name", name.trim()).put("role", role).toString()
    } catch (_: Exception) { JSONObject().put("error", "Email sudah terdaftar atau data belum valid.").toString() }
    @Synchronized fun login(email: String, password: String): String = readableDatabase.rawQuery("SELECT user_id,name,email,role,password_hash FROM users WHERE email=?", arrayOf(email.trim().lowercase())).use { c ->
        if (c.moveToFirst() && verifyPassword(password, c.getString(4))) JSONObject().put("ok", true).put("userId", c.getInt(0)).put("name", c.getString(1)).put("email", c.getString(2)).put("role", c.getString(3)).toString()
        else JSONObject().put("error", "Email atau kata sandi belum cocok.").toString()
    }
    @Synchronized fun placeOrder(payload: String): String {
      return try {
        val x = JSONObject(payload); val userId=x.getInt("userId"); val restaurantId=x.getInt("restaurantId"); val address=x.getString("address"); val cart=x.getJSONArray("items")
        if (cart.length()==0 || address.isBlank()) JSONObject().put("error","Keranjang dan alamat wajib diisi.").toString() else {
        val db=writableDatabase; db.beginTransaction()
        try {
            db.rawQuery("SELECT role FROM users WHERE user_id=?", arrayOf(userId.toString())).use { c -> if (!c.moveToFirst() || c.getString(0)!="customer") throw IllegalArgumentException() }
            var total=0
            val itemNames=mutableListOf<String>()
            val verifiedItems=mutableListOf<Triple<Int,Int,Int>>()
            for(i in 0 until cart.length()) { val item=cart.getJSONObject(i); val foodId=item.getInt("foodId"); val q=item.getInt("quantity"); if(q<1 || q>99) throw IllegalArgumentException(); val food=db.rawQuery("SELECT name,price FROM foods WHERE food_id=? AND restaurant_id=?", arrayOf(foodId.toString(),restaurantId.toString())).use { c -> if(c.moveToFirst()) Pair(c.getString(0),c.getInt(1)) else throw IllegalArgumentException() }; total+=q*food.second; itemNames.add("${food.first} ×$q"); verifiedItems.add(Triple(foodId,q,food.second)) }
            total+=7000
            val order=ContentValues().apply { put("user_id",userId); put("restaurant_id",restaurantId); put("created_at",java.time.Instant.now().toString()); put("total",total); put("address",address); if(x.has("latitude")) put("latitude",x.getDouble("latitude")); if(x.has("longitude")) put("longitude",x.getDouble("longitude")); put("status","Pesanan diterima"); put("items_summary",itemNames.joinToString(", ")) }
            val orderId=db.insertOrThrow("orders",null,order)
            verifiedItems.forEach { (foodId,quantity,price) -> val row=ContentValues().apply { put("order_id",orderId); put("food_id",foodId); put("quantity",quantity); put("price",price) }; db.insertOrThrow("order_details",null,row) }
            db.setTransactionSuccessful(); JSONObject().put("ok",true).put("orderId",orderId).put("total",total).toString()
        } finally { db.endTransaction() }
        }
      } catch (_: Exception) { JSONObject().put("error","Pesanan belum dapat disimpan. Periksa pilihan menu dan data alamat.").toString() }
    }
    @Synchronized fun claimOrder(id: Int,userId: Int): String {
        return try {
            val isCourier=readableDatabase.rawQuery("SELECT role FROM users WHERE user_id=?",arrayOf(userId.toString())).use{it.moveToFirst()&&it.getString(0)=="courier"}
            if(!isCourier) JSONObject().put("error","Hanya akun kurir yang dapat mengambil pesanan.").toString()
            else {
                val current=readableDatabase.rawQuery("SELECT status,courier_id FROM orders WHERE order_id=?",arrayOf(id.toString())).use{if(it.moveToFirst()) Pair(it.getString(0),if(it.isNull(1)) null else it.getInt(1)) else null}
                when {
                    current==null -> JSONObject().put("error","Pesanan tidak ditemukan.").toString()
                    current.first=="Selesai diantarkan" -> JSONObject().put("error","Pengantaran pesanan ini sudah selesai.").toString()
                    current.second!=null&&current.second!=userId -> JSONObject().put("error","Pesanan sudah diambil kurir lain.").toString()
                    current.second==userId -> JSONObject().put("ok",true).put("orderId",id).put("courierId",userId).toString()
                    else -> {
                        val cv=ContentValues().apply { put("courier_id",userId) }
                        val changed=writableDatabase.update("orders",cv,"order_id=? AND courier_id IS NULL AND status<>'Selesai diantarkan'",arrayOf(id.toString()))
                        if(changed>0) JSONObject().put("ok",true).put("orderId",id).put("courierId",userId).toString() else JSONObject().put("error","Pesanan sudah diambil kurir lain atau sudah selesai.").toString()
                    }
                }
            }
        } catch (_:Exception) { JSONObject().put("error","Pesanan tidak dapat diambil.").toString() }
    }
    @Synchronized fun updateOrder(id: Int,userId: Int,status: String): String {
        val steps=listOf("Pesanan diterima","Sedang disiapkan","Kurir menuju restoran","Kurir tiba di restoran","Pesanan diambil kurir","Dalam perjalanan mengantar","Kurir tiba di lokasi pengantaran","Selesai diantarkan")
        val isCourier=readableDatabase.rawQuery("SELECT role FROM users WHERE user_id=?",arrayOf(userId.toString())).use{it.moveToFirst()&&it.getString(0)=="courier"}
        if(!isCourier) return JSONObject().put("error","Hanya akun kurir yang dapat memperbarui pesanan.").toString()
        val current=readableDatabase.rawQuery("SELECT status,courier_id FROM orders WHERE order_id=?",arrayOf(id.toString())).use{if(it.moveToFirst()) Pair(it.getString(0),if(it.isNull(1)) null else it.getInt(1)) else null}
            ?: return JSONObject().put("error","Pesanan tidak ditemukan.").toString()
        if(current.second!=userId) return JSONObject().put("error","Ambil pesanan ini sebelum memperbarui tahap.").toString()
        val index=steps.indexOf(current.first)
        if(index<0||steps.getOrNull(index+1)!=status) return JSONObject().put("error","Perbarui tahap satu per satu sesuai alur.").toString()
        val cv=ContentValues().apply { put("status",status) }
        val changed=writableDatabase.update("orders",cv,"order_id=? AND courier_id=? AND status=?",arrayOf(id.toString(),userId.toString(),current.first))
        return JSONObject().put("ok",changed>0).put("status",status).toString()
    }
    @Synchronized fun saveCourierLocation(orderId: Int,userId: Int,lat:Double,lng:Double):String = try {
        val isCourier=readableDatabase.rawQuery("SELECT role FROM users WHERE user_id=?",arrayOf(userId.toString())).use{it.moveToFirst()&&it.getString(0)=="courier"}
        if(!isCourier) throw SecurityException()
        val assigned=readableDatabase.rawQuery("SELECT courier_id,status FROM orders WHERE order_id=?",arrayOf(orderId.toString())).use{it.moveToFirst()&&!it.isNull(0)&&it.getInt(0)==userId&&it.getString(1)!="Selesai diantarkan"}
        if(!assigned) throw SecurityException()
        require(lat in -90.0..90.0 && lng in -180.0..180.0)
        val cv=ContentValues().apply { put("order_id",orderId); put("latitude",lat); put("longitude",lng); put("timestamp",java.time.Instant.now().toString()) }
        writableDatabase.insert("delivery_locations",null,cv); JSONObject().put("ok",true).toString()
    } catch (_:Exception) { JSONObject().put("error","Lokasi kurir tidak berhasil disimpan.").toString() }
    private fun hash(password: String): String {
        val salt=ByteArray(16).also { SecureRandom().nextBytes(it) }
        val key=SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(PBEKeySpec(password.toCharArray(),salt,120000,256)).encoded
        return salt.toHex()+":"+key.toHex()
    }
    private fun verifyPassword(password: String, saved: String): Boolean = try {
        val parts=saved.split(":"); if(parts.size!=2) false else {
            val salt=parts[0].hexToBytes(); val expected=parts[1].hexToBytes()
            val actual=SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(PBEKeySpec(password.toCharArray(),salt,120000,256)).encoded
            MessageDigest.isEqual(expected,actual)
        }
    } catch (_: Exception) { false }
    private fun ByteArray.toHex()=joinToString(""){"%02x".format(it)}
    private fun String.hexToBytes()=chunked(2).map{it.toInt(16).toByte()}.toByteArray()
}
