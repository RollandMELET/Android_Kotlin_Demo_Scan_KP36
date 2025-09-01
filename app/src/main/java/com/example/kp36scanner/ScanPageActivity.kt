// ScanPageActivity.kt
package com.example.kp36scanner

import android.app.Activity
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.net.Uri
import android.os.Bundle
import android.provider.MediaStore
import android.text.Editable
import android.text.TextWatcher
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class ScanPageActivity : AppCompatActivity() {

    private lateinit var scanResultTextView: TextView
    private lateinit var editText: EditText
    private lateinit var imageView: ImageView
    private lateinit var okButton: Button

    private var scannedData: String? = null
    private var photoUri: Uri? = null
    private var enteredText: String? = null

    private val CAMERA_REQUEST_CODE = 1001

    private val barcodeReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            intent?.let {
                if (it.action == "com.honeywell.barcodescanner.SCAN") {
                    scannedData = it.getStringExtra("com.honeywell.decode.data") ?: ""
                    val labelType = it.getStringExtra("com.honeywell.decode.label_type") ?: "Unknown"
                    scanResultTextView.text = "Test Scan pour Rolland\nLabel: $labelType\nData: ${scannedData?.toCharArray()?.joinToString(" ") { c -> c.code.toString() }}"
                    checkOkButton()
                }
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_scan_page)

        scanResultTextView = findViewById(R.id.scanResultTextView)
        editText = findViewById(R.id.editText)
        imageView = findViewById(R.id.imageView)
        okButton = findViewById(R.id.okButton)

        okButton.isEnabled = false
        okButton.setOnClickListener {
            // Ici tu peux enregistrer les données ou les envoyer à ton serveur
            val buttonIndex = intent.getIntExtra("buttonIndex", 0)
            // Exemple de stockage ou debug
            println("Bouton $buttonIndex -> Scan: $scannedData, Texte: $enteredText, Photo: $photoUri")
            finish()
        }

        // Gestion texte
        editText.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: Editable?) {
                enteredText = s.toString()
                checkOkButton()
            }
        })

        // Gestion photo
        findViewById<Button>(R.id.photoButton).setOnClickListener {
            val cameraIntent = Intent(MediaStore.ACTION_IMAGE_CAPTURE)
            startActivityForResult(cameraIntent, CAMERA_REQUEST_CODE)
        }

        // Enregistre le receiver du scanner
        val filter = IntentFilter("com.honeywell.barcodescanner.SCAN")
        registerReceiver(barcodeReceiver, filter)
    }

    override fun onDestroy() {
        super.onDestroy()
        unregisterReceiver(barcodeReceiver)
    }

    private fun checkOkButton() {
        okButton.isEnabled = !scannedData.isNullOrEmpty() || !enteredText.isNullOrEmpty() || photoUri != null
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == CAMERA_REQUEST_CODE && resultCode == Activity.RESULT_OK) {
            val bitmap = data?.extras?.get("data") as? android.graphics.Bitmap
            imageView.setImageBitmap(bitmap)
            photoUri = data?.data
            checkOkButton()
        }
    }
}
