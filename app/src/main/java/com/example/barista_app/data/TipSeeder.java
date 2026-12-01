package com.example.barista_app.data;

import android.util.Log;

import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.WriteBatch;

import java.util.HashMap;
import java.util.Map;

public class TipSeeder {

    private static final String COLLECTION_TIPS = "coffee_tips";

    private static final String[][] TIPS = {
            {"prensa_1", "prensa", "técnica", "Dejá reposar el café 4 minutos antes de presionar el émbolo."},
            {"prensa_2", "prensa", "molienda", "Usá una molienda gruesa: si es fina, la prensa se traba y el café queda amargo."},
            {"moka_1", "moka", "técnica", "Llená la base con agua caliente para que el café no se queme mientras la moka se calienta."},
            {"moka_2", "moka", "molienda", "No aprietes el café en el filtro: dejalo nivelado y suelto."},
            {"filtro_1", "filtro", "técnica", "Mojá el filtro de papel antes de usarlo para sacarle el gusto a papel."},
            {"filtro_2", "filtro", "temperatura", "El agua entre 92 y 96 °C da la mejor extracción."},
            {"v60_1", "v60", "técnica", "Hacé un primer vertido corto y esperá 30 segundos para que el café libere gases."},
            {"v60_2", "v60", "técnica", "Verté en espiral desde el centro hacia afuera, sin tocar las paredes del filtro."},
            {"chemex_1", "chemex", "técnica", "Usá los filtros propios de Chemex: son más gruesos y dan una taza más limpia."},
            {"chemex_2", "chemex", "molienda", "Si el agua tarda demasiado en pasar, molé un poco más grueso."},
            {"expreso_1", "expreso", "técnica", "Apuntá a una extracción de entre 25 y 30 segundos."},
            {"expreso_2", "expreso", "técnica", "Compactá el café de forma pareja para evitar que el agua pase solo por un costado."},
            {"aeropress_1", "aeropress", "técnica", "Probá el método invertido para controlar mejor el tiempo de contacto."},
            {"aeropress_2", "aeropress", "técnica", "Mojá el filtro de papel antes de armar la AeroPress."},
            {"general_1", "", "agua", "Usá agua filtrada: el 98% de la taza es agua."},
            {"general_2", "", "frescura", "Molé el café justo antes de prepararlo: pierde aroma muy rápido."},
            {"general_3", "", "almacenamiento", "Guardá los granos en un frasco hermético, lejos de la luz y del calor."},
            {"general_4", "", "temperatura", "No uses el agua recién hervida: dejala reposar unos 30 segundos."},
            {"general_5", "", "precisión", "Pesá el café y el agua: una balanza da más constancia que las cucharas."}
    };

    public void seed() {
        FirebaseFirestore database = FirebaseFirestore.getInstance();
        WriteBatch batch = database.batch();

        for (String[] tip : TIPS) {
            Map<String, Object> data = new HashMap<>();
            data.put("methodId", tip[1]);
            data.put("category", tip[2]);
            data.put("text", tip[3]);
            batch.set(database.collection(COLLECTION_TIPS).document(tip[0]), data);
        }

        batch.commit()
                .addOnSuccessListener(unused -> Log.d("TipSeeder", "Tips cargados: " + TIPS.length))
                .addOnFailureListener(e -> Log.e("TipSeeder", "Error al cargar tips", e));
    }
}