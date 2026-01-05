package com.example.mascot

import com.security.shield.SecurityChecker
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.mascot.ui.theme.MascotTheme
// ✅ AJOUT : Import du SecurityManager
import com.example.mascot.security.SecurityManager

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        SecurityChecker.checkAndProtect(this)

        super.onCreate(savedInstanceState)

        // ⚠️ POINT D'INJECTION : Vérifications de sécurité AU DÉBUT
        performSecurityChecks()

        enableEdgeToEdge()
        setContent {
            MascotTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    Home(
                        modifier = Modifier
                            .padding(innerPadding)
                            .fillMaxHeight()
                    )
                }
            }
        }
    }

    /**
     * ✅ NOUVELLE FONCTION : Effectue les vérifications de sécurité
     */
    private fun performSecurityChecks() {
        try {
            // Étape 1 : Lancer les détections
            val result = SecurityManager.performSecurityChecks(this)

            // Étape 2 : Appliquer la remédiation
            SecurityManager.applyRemediation(this, result)

        } catch (e: Exception) {
            e.printStackTrace()
            // En cas d'erreur lors des vérifications, on ferme par sécurité
            android.os.Process.killProcess(android.os.Process.myPid())
            kotlin.system.exitProcess(1)
        }
    }

    @Composable
    private fun Home(modifier: Modifier = Modifier) {
        IllustrationActionColumn(modifier = modifier) {
            Image(
                painter = painterResource(id = R.drawable.ic_launcher_background),
                contentDescription = "Mascotte",
                alignment = Alignment.Center,
                modifier = Modifier
                    .fillMaxWidth(0.50f)
            )

            Text(
                text = "Êtes-vous prêt à reconnaître des mascottes de logiciels célèbres ?",
                style = MaterialTheme.typography.headlineLarge,
                color = MaterialTheme.colorScheme.tertiary,
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Center
            )

            Button(onClick = {
                val intent = Intent(baseContext, MascotActivity::class.java)
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                baseContext.startActivity(intent)
            }) {
                Text("C'est parti !")
            }
        }
    }

    @Preview(showBackground = true)
    @Composable
    private fun HomePreview() {
        MascotTheme {
            Home()
        }
    }
}