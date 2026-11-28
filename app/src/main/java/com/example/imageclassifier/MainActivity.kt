package com.example.imageclassifier

import android.net.Uri
import android.os.Bundle
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.label.ImageLabeling
import com.google.mlkit.vision.label.defaults.ImageLabelerOptions

class MainActivity : AppCompatActivity() {

    private val labeler = ImageLabeling.getClient(ImageLabelerOptions.DEFAULT_OPTIONS)

    private lateinit var imageView: ImageView
    private lateinit var tvResult: TextView

    private val pickImage =
        registerForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
            if (uri != null) classify(uri)
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        imageView = findViewById(R.id.imageView)
        tvResult = findViewById(R.id.tvResult)
        findViewById<Button>(R.id.btnPick).setOnClickListener {
            pickImage.launch("image/*")
        }
    }

    private fun classify(uri: Uri) {
        imageView.setImageURI(uri)
        tvResult.text = "Classifying..."

        try {
            val image = InputImage.fromFilePath(this, uri)
            labeler.process(image)
                .addOnSuccessListener { labels ->
                    tvResult.text = if (labels.isEmpty()) {
                        "No labels found."
                    } else {
                        labels.take(5).joinToString("\n") {
                            "${it.text} — ${(it.confidence * 100).toInt()}%"
                        }
                    }
                }
                .addOnFailureListener { e ->
                    tvResult.text = "Error: ${e.message}"
                }
        } catch (e: Exception) {
            tvResult.text = "Error: ${e.message}"
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        labeler.close()
    }
}
```

## 8. `.github/workflows/build.yml`
```yaml
name: Build APK
on:
  push:
  workflow_dispatch:

jobs:
  build:
    runs-on: ubuntu-latest
    steps:
      - uses: actions/checkout@v4
      - uses: actions/setup-java@v4
        with:
          distribution: temurin
          java-version: 17
      - uses: gradle/actions/setup-gradle@v4
        with:
          gradle-version: "8.7"
      - run: gradle assembleDebug
      - uses: actions/upload-artifact@v4
        with:
          name: app-debug
          path: app/build/outputs/apk/debug/app-debug.apk
