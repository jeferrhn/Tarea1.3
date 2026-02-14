package com.example.pulperia

import android.database.Cursor
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.ListView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.pulperia.CRUD.Editar
import com.example.pulperia.CRUD.Leer
import com.example.pulperia.CRUD.Registrar
import com.example.pulperia.Configuracion.Transacciones
import com.example.pulperia.Models.productos
import com.example.pulperia.SQLiteconexiones.SQLiteconexion

class Movimientos : AppCompatActivity() {

    private lateinit var conexion: SQLiteconexion
    private lateinit var lista: ListView
    private lateinit var adp: ArrayAdapter<String>
    private var lproducts = ArrayList<productos>()

    private lateinit var txtIdMovimiento: EditText
    private lateinit var txtQuantity: EditText
    private lateinit var btnActualizar: Button
    private lateinit var btnRegresar: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_movimientos)

        conexion = SQLiteconexion(this, Transacciones.dbname, null, Transacciones.dbversion)
        lista = findViewById(R.id.tblmovimientos)
        txtIdMovimiento = findViewById(R.id.txtid_movimiento)
        txtQuantity = findViewById(R.id.txtquantity)
        btnActualizar = findViewById(R.id.btnactualizar)
        btnRegresar = findViewById(R.id.btnRegresarMov)

        obtenerProductos()

        btnActualizar.setOnClickListener {
            registrarMovimiento()
        }

        btnRegresar.setOnClickListener {
            finish() // Regresa a la pantalla principal
        }

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
    }

    private fun registrarMovimiento() {
        val idStr = txtIdMovimiento.text.toString()
        val quantityChangeStr = txtQuantity.text.toString()

        if (idStr.isEmpty() || quantityChangeStr.isEmpty()) {
            Toast.makeText(this, "Debe ingresar el ID y la cantidad del movimiento", Toast.LENGTH_SHORT).show()
            return
        }

        val productoId = idStr.toInt()
        val quantityChange = quantityChangeStr.toInt()

        val leer = Leer(this)
        val producto = leer.producto(productoId)

        if (producto == null) {
            Toast.makeText(this, "Producto no encontrado", Toast.LENGTH_SHORT).show()
            return
        }

        val newStock = producto.stock + quantityChange
        
        if (newStock < 0) {
            Toast.makeText(this, "Error: El stock no puede ser negativo", Toast.LENGTH_SHORT).show()
            return
        }

        val editar = Editar(this)
        val resultadoUpdate = editar.producto(
            id = producto.id,
            nombre = producto.name,
            precio = producto.price,
            stock = newStock,
            barcode = producto.barcode,
            minStock = producto.min_stock
        )

        if (resultadoUpdate > 0) {
            val type = if (quantityChange > 0) "Entrada" else "Salida"
            val registrar = Registrar(this)
            registrar.movimiento(
                productId = productoId,
                quantityChange = quantityChange,
                type = type,
                notes = "Movimiento registrado desde pantalla Movimientos"
            )

            // Reto: Alertar si el stock es mínimo
            if (newStock <= producto.min_stock) {
                Toast.makeText(this, "¡ALERTA!: Stock mínimo alcanzado para ${producto.name} ($newStock)", Toast.LENGTH_LONG).show()
                registrarAlerta(productoId, "Stock Mínimo", "El producto alcanzó un stock de $newStock")
            }

            Toast.makeText(this, "Movimiento registrado correctamente", Toast.LENGTH_SHORT).show()
            txtIdMovimiento.text.clear()
            txtQuantity.text.clear()
            obtenerProductos()
        } else {
            Toast.makeText(this, "Error al registrar movimiento", Toast.LENGTH_SHORT).show()
        }
    }

    private fun registrarAlerta(productId: Int, type: String, message: String) {
        val db = conexion.writableDatabase
        val values = android.content.ContentValues().apply {
            put(Transacciones.product_id, productId)
            put(Transacciones.alert_type, type)
            put(Transacciones.message, message)
            put(Transacciones.status, "Activa")
        }
        db.insert(Transacciones.tbAlerts, null, values)
        db.close()
    }

    private fun obtenerProductos() {
        val db = conexion.readableDatabase
        lproducts.clear()
        val cursor = db.rawQuery("SELECT * FROM ${Transacciones.tbProducts}", null)

        while (cursor.moveToNext()) {
            lproducts.add(cursorToProducto(cursor))
        }
        cursor.close()
        db.close()

        llenarLista()
    }

    private fun llenarLista() {
        val arrProducts = lproducts.map { 
            "ID: ${it.id} | ${it.name}\nStock: ${it.stock} (Min: ${it.min_stock}) | L. ${String.format("%.2f", it.price)}" 
        }
        adp = ArrayAdapter(this, android.R.layout.simple_list_item_1, arrProducts)
        lista.adapter = adp
    }

    private fun cursorToProducto(cursor: Cursor): productos {
        return productos().apply {
            setId(cursor.getInt(cursor.getColumnIndexOrThrow(Transacciones.id)))
            setName(cursor.getString(cursor.getColumnIndexOrThrow(Transacciones.name)))
            setPrice(cursor.getDouble(cursor.getColumnIndexOrThrow(Transacciones.price)))
            setStock(cursor.getInt(cursor.getColumnIndexOrThrow(Transacciones.stock)))
            setBarcode(cursor.getString(cursor.getColumnIndexOrThrow(Transacciones.barcode)))
            setMin_stock(cursor.getInt(cursor.getColumnIndexOrThrow(Transacciones.min_stock)))
            setCreated_at(cursor.getString(cursor.getColumnIndexOrThrow(Transacciones.created_at)))
        }
    }
}
