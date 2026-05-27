package br.edu.mouralacerda.testefirebase

import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.os.Bundle
import android.provider.MediaStore
import android.util.Base64
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import com.google.firebase.Firebase
import com.google.firebase.firestore.firestore
import java.io.ByteArrayOutputStream
import java.util.HashMap
import android.Manifest
import androidx.activity.result.contract.ActivityResultContracts

class MainActivity : AppCompatActivity() {

    val db = Firebase.firestore

    var bitmapFoto: Bitmap? = null

    lateinit var imvFoto: ImageView

    private val cameraLauncher =
        registerForActivityResult(
            ActivityResultContracts.StartActivityForResult()
        ) { result ->

            if (result.resultCode == RESULT_OK) {

                val data = result.data

                val bitmap =
                    data?.extras?.get("data") as Bitmap?

                if (bitmap != null) {

                    bitmapFoto = bitmap

                    imvFoto.setImageBitmap(bitmap)
                }
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        imvFoto = findViewById(R.id.imvFoto)

        if (
            ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.CAMERA
            ) != PackageManager.PERMISSION_GRANTED
        ) {

            ActivityCompat.requestPermissions(
                this,
                arrayOf(Manifest.permission.CAMERA),
                200
            )
        }

        // BOTÃO TIRAR FOTO
        findViewById<Button>(R.id.btnTirarFoto).setOnClickListener {

            val intent =
                Intent(MediaStore.ACTION_IMAGE_CAPTURE)

            cameraLauncher.launch(intent)
        }

        // BOTÃO ENVIAR
        findViewById<Button>(R.id.btnEnviar).setOnClickListener {

            val nome = findViewById<EditText>(R.id.edtNome).text.toString()

            val curso = findViewById<EditText>(R.id.edtCurso).text.toString()

            var fotoBase64 = ""

            if (bitmapFoto != null) {

                fotoBase64 = bitmapToBase64(bitmapFoto!!)
            }

            val dados = HashMap<String, Any>()

            dados.put("nome", nome)
            dados.put("curso", curso)
            dados.put("foto", fotoBase64)

            db.collection("pessoa")
                .add(dados)
                .addOnSuccessListener {

                    Toast.makeText(
                        this,
                        "Sucesso!",
                        Toast.LENGTH_SHORT
                    ).show()
                }
                .addOnFailureListener {

                    Toast.makeText(
                        this,
                        "Falhou!",
                        Toast.LENGTH_SHORT
                    ).show()
                }
        }
    }


    // CONVERTE BITMAP PARA BASE64
    private fun bitmapToBase64(bitmap: Bitmap): String {

        // reduz tamanho
        val resized = Bitmap.createScaledBitmap(
            bitmap,
            800,
            600,
            true
        )

        val baos = ByteArrayOutputStream()

        // compressão JPEG
        resized.compress(
            Bitmap.CompressFormat.JPEG,
            60,
            baos
        )

        val imageBytes = baos.toByteArray()

        return Base64.encodeToString(
            imageBytes,
            Base64.DEFAULT
        )
    }
}