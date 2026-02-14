package com.example.pulperia

import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.ListView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.example.pulperia.Configuracion.Transacciones
import com.example.pulperia.SQLiteconexiones.SQLiteconexion

class Resumen : AppCompatActivity() {

    private lateinit var conexion: SQLiteconexion
    private lateinit var txtTotal: TextView
    private lateinit var listTopProducts: ListView
    private lateinit var listaProductos: ArrayList<String>
    private lateinit var btnRegresar: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_resumen)

        conexion = SQLiteconexion(this, Transacciones.dbname, null, Transacciones.dbversion)
        txtTotal = findViewById(R.id.textView)
        listTopProducts = findViewById(R.id.tblresumen)
        btnRegresar = findViewById(R.id.btnRegresar)

        mostrarResumen()

        btnRegresar.setOnClickListener {
            finish() // Cierra la actividad actual y regresa a la anterior (MainActivity)
        }
    }

    private fun mostrarResumen() {
        val db = conexion.readableDatabase

        val totalQuery = "SELECT SUM(${Transacciones.price} * ${Transacciones.stock}) FROM ${Transacciones.tbProducts}"
        db.rawQuery(totalQuery, null)?.use { cursorTotal ->
            var total = 0.0
            if (cursorTotal.moveToFirst()) {
                total = cursorTotal.getDouble(0)
            }
            txtTotal.text = "Valor Total del Inventario: L. ${String.format("%.2f", total)}"
        }

        val queryTop5 = """
            SELECT ${Transacciones.name}, ${Transacciones.price}, ${Transacciones.stock}, (${Transacciones.price} * ${Transacciones.stock}) as valor_total
            FROM ${Transacciones.tbProducts}
            ORDER BY valor_total DESC
            LIMIT 5
        """        .trimIndent()

        db.rawQuery(queryTop5, null)?.use { cursor ->
            listaProductos = ArrayList()
            var count = 1
            while (cursor.moveToNext()) {
                val nombre = cursor.getString(0)
                val valorTotal = cursor.getDouble(3)
                val item = "$count. $nombre - Total: L. ${String.format("%.2f", valorTotal)}"
                listaProductos.add(item)
                count++
            }
        }

        if (::listaProductos.isInitialized) {
            val adp = ArrayAdapter(this, android.R.layout.simple_list_item_1, listaProductos)
            listTopProducts.adapter = adp
        }
    }
}
