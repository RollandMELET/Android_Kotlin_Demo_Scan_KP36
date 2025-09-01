// MainActivity.kt
package com.example.kp36scanner

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.os.Bundle
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    private lateinit var scanResultTextView: TextView

    private val barcodeReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            println("KP36Scanner: Broadcast reçu - Action: ${intent?.action}")
            intent?.let {
                println("KP36Scanner: Intent non null, action = ${it.action}")
                
                when (it.action) {
                    "com.honeywell.barcodescanner.SCAN" -> {
                        // Standard Honeywell
                        val scannedData = it.getStringExtra("com.honeywell.decode.data") ?: ""
                        val labelType = it.getStringExtra("com.honeywell.decode.label_type") ?: "Unknown"
                        displayScanResult(scannedData, labelType, "Honeywell Standard")
                    }
                    "orgaiot.intent.action.scan", "com.kte.scan.result" -> {
                        // KP36 spécifique - vérifier plusieurs formats de données
                        val scannedData = it.getStringExtra("data") 
                                      ?: it.getStringExtra("code")        // Ajout du champ "code"
                                      ?: it.getStringExtra("barcode_data")
                                      ?: it.getStringExtra("scan_result")
                                      ?: it.getStringExtra("result")
                                      ?: ""
                        val labelType = it.getStringExtra("type") 
                                    ?: it.getStringExtra("barcode_type") 
                                    ?: "KP36"
                        displayScanResult(scannedData, labelType, "KP36 (${it.action})")
                        
                        // Debug - afficher toutes les extras
                        val extras = it.extras
                        println("KP36Scanner: Extras disponibles:")
                        extras?.keySet()?.forEach { key ->
                            println("KP36Scanner:   $key = ${extras.get(key)}")
                        }
                    }
                    else -> {
                        println("KP36Scanner: Action inconnue: ${it.action}")
                    }
                }
            } ?: run {
                println("KP36Scanner: Intent null reçu")
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        scanResultTextView = findViewById(R.id.scanResultTextView)
        
        // Récupère la version de l'application
        val packageInfo = packageManager.getPackageInfo(packageName, 0)
        val versionName = packageInfo.versionName
        
        scanResultTextView.text = "Test Scan pour Rolland\nKP36 Scanner v$versionName\n\nScannez un code-barres avec le KP36..."

        // Enregistre le receiver du scanner KP36
        val filter = IntentFilter()
        filter.addAction("com.honeywell.barcodescanner.SCAN") // Standard Honeywell
        filter.addAction("orgaiot.intent.action.scan")        // KP36 spécifique
        filter.addAction("com.kte.scan.result")               // KP36 alternatif
        registerReceiver(barcodeReceiver, filter)
        println("KP36Scanner: BroadcastReceiver enregistré pour plusieurs actions de scan")
    }

    override fun onDestroy() {
        super.onDestroy()
        unregisterReceiver(barcodeReceiver)
    }

    private fun displayScanResult(scannedData: String, labelType: String, source: String) {
        println("KP36Scanner: Données scannées = '$scannedData', Type = '$labelType', Source = '$source'")
        
        val formattedData = formatControlCharacters(scannedData)
        val packageInfo = packageManager.getPackageInfo(packageName, 0)
        val versionName = packageInfo.versionName
        val displayText = "Test Scan pour Rolland\nKP36 Scanner v$versionName\n\nSource: $source\nType: $labelType\nDonnées brutes: $scannedData\nCaractères de contrôle: $formattedData"
        
        scanResultTextView.text = displayText
        println("KP36Scanner: Texte affiché mis à jour")
    }

    private fun formatControlCharacters(rawData: String): String {
        var formattedData = rawData
        
        // 1. Caractères GS1 spéciaux
        formattedData = formattedData.replace("]C1", "<FNC1>")
        
        // 2. Caractères de contrôle ASCII
        formattedData = formattedData
            .replace("\u0000", "<NUL>")     // ASCII 0
            .replace("\u0004", "<EOT>")     // ASCII 4 - End of Transmission (GS1)
            .replace("\t", "<TAB>")         // ASCII 9
            .replace("\n", "<LF>")          // ASCII 10
            .replace("\r", "<CR>")          // ASCII 13
            .replace("\u001B", "<ESC>")     // ASCII 27
            .replace("\u001C", "<FS>")      // ASCII 28 - File Separator
            .replace("\u001D", "<GS>")      // ASCII 29 - Group Separator (GS1)
            .replace("\u001E", "<RS>")      // ASCII 30 - Record Separator (GS1)
            .replace("\u001F", "<US>")      // ASCII 31 - Unit Separator
            .replace(" ", "<SPACE>")        // ASCII 32 - Espace visible
            .replace("\u007F", "<DEL>")     // ASCII 127
        
        return formattedData
    }
}
