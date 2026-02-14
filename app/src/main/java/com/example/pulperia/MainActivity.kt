package com.example.pulperia

import android.content.Intent
import android.os.Bundle
import android.text.TextUtils
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.pulperia.CRUD.Crear
import com.example.pulperia.CRUD.Editar
import com.example.pulperia.CRUD.Eliminar
import com.example.pulperia.CRUD.Leer
import java.util.UUID

class MainActivity : AppCompatActivity() {

    private lateinit var id: EditText
    private lateinit var nombre: EditText
    private lateinit var precio: EditText
    private lateinit var stock: EditText
    private lateinit var barcode: EditText
    private lateinit var minStock: EditText
    
    private lateinit var btncrear: Button
    private lateinit var btnleer: Button
    private lateinit var btnupdate: Button
    private lateinit var btndelete: Button
    private lateinit var btnhistorial: Button
    private lateinit var btnresumen: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // Inicialización tradicional de vistas
        id = findViewById(R.id.txtid)
        nombre = findViewById(R.id.txtnombre)
        precio = findViewById(R.id.txtprecio)
        stock = findViewById(R.id.txtstock)
        barcode = findViewById(R.id.txtbarcode)
        minStock = findViewById(R.id.txtminstock)
        
        btncrear = findViewById(R.id.btncrear)
        btnleer = findViewById(R.id.btnleer)
        btnupdate = findViewById(R.id.btnupdate)
        btndelete = findViewById(R.id.btndelete)
        btnhistorial = findViewById(R.id.btnlist)
        btnresumen = findViewById(R.id.btnresumen)

        btncrear.setOnClickListener { crearProducto() }
        btnleer.setOnClickListener { leerProducto() }
        btnupdate.setOnClickListener { actualizarProducto() }
        btndelete.setOnClickListener { eliminarProducto() }
        
        btnresumen.setOnClickListener {
            val intent = Intent(this, Resumen::class.java)
            startActivity(intent)
        }

        btnhistorial.setOnClickListener {
            val intent = Intent(this, Movimientos::class.java)
            startActivity(intent)
        }
    }

    private fun validarCampos(): Boolean {
        var esValido = true

        val sId = id.text.toString().trim()
        val sNombre = nombre.text.toString().trim()
        val sPrecio = precio.text.toString().trim()
        val sStock = stock.text.toString().trim()

        // Uso de TextUtils (tecnología clásica de Android)
        if (TextUtils.isEmpty(sId)) {
            id.error = "Campo obligatorio"
            esValido = false
        } else {
            try {
                sId.toInt()
            } catch (e: Exception) {
                id.error = "Debe ser número entero"
                esValido = false
            }
        }

        if (TextUtils.isEmpty(sNombre)) {
            nombre.error = "Campo obligatorio"
            esValido = false
        }

        if (TextUtils.isEmpty(sPrecio)) {
            precio.error = "Campo obligatorio"
            esValido = false
        } else {
            try {
                sPrecio.toDouble()
            } catch (e: Exception) {
                precio.error = "Número no válido"
                esValido = false
            }
        }

        if (TextUtils.isEmpty(sStock)) {
            stock.error = "Campo obligatorio"
            esValido = false
        } else {
            try {
                sStock.toInt()
            } catch (e: Exception) {
                stock.error = "Debe ser número entero"
                esValido = false
            }
        }

        return esValido
    }
    
    private fun crearProducto() {
        if (!validarCampos()) return

        try {
            val idInt = id.text.toString().toInt()
            val nombreStr = nombre.text.toString()
            val precioDouble = precio.text.toString().toDouble()
            val stockInt = stock.text.toString().toInt()
            var barcodeStr = barcode.text.toString()
            
            var minStockInt = 0
            if (!TextUtils.isEmpty(minStock.text.toString())) {
                try {
                    minStockInt = minStock.text.toString().toInt()
                } catch (e: Exception) {
                    minStock.error = "Número no válido"
                    return
                }
            }

            if (TextUtils.isEmpty(barcodeStr)) {
                // Cambiado toUpperCase() por uppercase() para evitar el error de depreciación
                barcodeStr = "INT-" + UUID.randomUUID().toString().substring(0, 8).uppercase()
            }

            val crear = Crear(this)
            val resultado = crear.producto(idInt, nombreStr, precioDouble, stockInt, barcodeStr, minStockInt)
            
            if (resultado != -1L) {
                Toast.makeText(this, "Guardado exitoso", Toast.LENGTH_SHORT).show()
                limpiarCampos()
            } else {
                Toast.makeText(this, "Error: ID ya existe", Toast.LENGTH_SHORT).show()
            }
        } catch (e: Exception) {
            Toast.makeText(this, "Error en los datos", Toast.LENGTH_SHORT).show()
        }
    }

    private fun leerProducto() {
        val sId = id.text.toString().trim()
        if (TextUtils.isEmpty(sId)) {
            id.error = "Ingrese ID"
            return
        }

        try {
            val idInt = sId.toInt()
            val leer = Leer(this)
            val producto = leer.producto(idInt)

            if (producto != null) {
                nombre.setText(producto.name)
                precio.setText(producto.price.toString())
                stock.setText(producto.stock.toString())
                barcode.setText(producto.barcode)
                minStock.setText(producto.min_stock.toString())
                limpiarErrores()
            } else {
                Toast.makeText(this, "No encontrado", Toast.LENGTH_SHORT).show()
            }
        } catch (e: Exception) {
            id.error = "ID no válido"
        }
    }

    private fun actualizarProducto() {
        if (!validarCampos()) return

        try {
            val idInt = id.text.toString().toInt()
            val nombreStr = nombre.text.toString()
            val precioDouble = precio.text.toString().toDouble()
            val stockInt = stock.text.toString().toInt()
            val barcodeStr = barcode.text.toString()
            val minStockInt = if (TextUtils.isEmpty(minStock.text.toString())) 0 else minStock.text.toString().toInt()

            val editar = Editar(this)
            val resultado = editar.producto(idInt, nombreStr, precioDouble, stockInt, barcodeStr, minStockInt)
            
            if (resultado > 0) {
                Toast.makeText(this, "Actualizado correctamente", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(this, "No se pudo actualizar", Toast.LENGTH_SHORT).show()
            }
        } catch (e: Exception) {
            Toast.makeText(this, "Error al procesar", Toast.LENGTH_SHORT).show()
        }
    }

    private fun eliminarProducto() {
        val sId = id.text.toString().trim()
        if (TextUtils.isEmpty(sId)) {
            id.error = "Ingrese ID"
            return
        }

        try {
            val idInt = sId.toInt()
            val eliminar = Eliminar(this)
            val resultado = eliminar.producto(idInt)
            
            if (resultado > 0) {
                Toast.makeText(this, "Eliminado correctamente", Toast.LENGTH_SHORT).show()
                limpiarCampos()
            } else {
                Toast.makeText(this, "ID no encontrado", Toast.LENGTH_SHORT).show()
            }
        } catch (e: Exception) {
            id.error = "ID no válido"
        }
    }

    private fun limpiarCampos() {
        id.setText("")
        nombre.setText("")
        precio.setText("")
        stock.setText("")
        barcode.setText("")
        minStock.setText("")
        limpiarErrores()
    }

    private fun limpiarErrores() {
        id.error = null
        nombre.error = null
        precio.error = null
        stock.error = null
        minStock.error = null
    }
}
