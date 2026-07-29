package com.example.expenselogger

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.expenselogger.ui.theme.ExpenseLoggerTheme
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class Receipt(
    val amount: Double,
    val timestamp: String,
    val photo: Bitmap
)

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            ExpenseLoggerTheme {
                Scaffold(
                    modifier = Modifier.fillMaxSize()
                ) { innerPadding ->
                    ExpenseLoggerScreen(
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }
}

@Composable
fun ExpenseLoggerScreen(
    modifier: Modifier = Modifier
) {
    var showAddReceiptScreen by remember {
        mutableStateOf(false)
    }

    var receipts by remember {
        mutableStateOf(listOf<Receipt>())
    }

    if (showAddReceiptScreen) {
        AddReceiptScreen(
            modifier = modifier,
            onSave = { amount, photo ->
                val timestamp = SimpleDateFormat(
                    "dd/MM/yyyy HH:mm",
                    Locale.getDefault()
                ).format(Date())

                val newReceipt = Receipt(
                    amount = amount,
                    timestamp = timestamp,
                    photo = photo
                )

                receipts = receipts + newReceipt
                showAddReceiptScreen = false
            },
            onCancel = {
                showAddReceiptScreen = false
            }
        )
    } else {
        HomeScreen(
            modifier = modifier,
            receipts = receipts,
            onAddReceiptClick = {
                showAddReceiptScreen = true
            }
        )
    }
}

@Composable
fun HomeScreen(
    modifier: Modifier = Modifier,
    receipts: List<Receipt>,
    onAddReceiptClick: () -> Unit
) {
    val runningTotal = receipts.sumOf { receipt ->
        receipt.amount
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp)
    ) {
        Text(
            text = "Expense Logger",
            fontSize = 30.sp
        )

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "Running Total",
            fontSize = 20.sp
        )

        Text(
            text = "£%.2f".format(runningTotal),
            fontSize = 28.sp
        )

        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = onAddReceiptClick,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Add Receipt")
        }

        Spacer(modifier = Modifier.height(24.dp))

        if (receipts.isEmpty()) {
            Text("No receipts added yet")
        } else {
            Text(
                text = "Receipts",
                fontSize = 22.sp
            )

            Spacer(modifier = Modifier.height(12.dp))

            receipts.forEachIndexed { index, receipt ->
                ReceiptCard(
                    receiptNumber = index + 1,
                    receipt = receipt
                )

                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

@Composable
fun ReceiptCard(
    receiptNumber: Int,
    receipt: Receipt
) {
    Card(
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Image(
                bitmap = receipt.photo.asImageBitmap(),
                contentDescription = "Photo of receipt $receiptNumber",
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp),
                contentScale = ContentScale.Crop
            )

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "Receipt $receiptNumber",
                fontSize = 20.sp
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = "Amount: £%.2f".format(receipt.amount)
            )

            Text(
                text = "Saved: ${receipt.timestamp}"
            )
        }
    }
}

@Composable
fun AddReceiptScreen(
    modifier: Modifier = Modifier,
    onSave: (Double, Bitmap) -> Unit,
    onCancel: () -> Unit
) {
    var amount by rememberSaveable {
        mutableStateOf("")
    }

    var errorMessage by rememberSaveable {
        mutableStateOf("")
    }

    var receiptPhoto by remember {
        mutableStateOf<Bitmap?>(null)
    }

    val context = LocalContext.current

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicturePreview()
    ) { bitmap ->
        if (bitmap != null) {
            receiptPhoto = bitmap
            errorMessage = ""
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { permissionGranted ->
        if (permissionGranted) {
            cameraLauncher.launch(null)
        } else {
            errorMessage = "Camera permission is required"
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        verticalArrangement = Arrangement.Top
    ) {
        Text(
            text = "Add Receipt",
            fontSize = 30.sp
        )

        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = {
                val permissionGranted =
                    context.checkSelfPermission(
                        Manifest.permission.CAMERA
                    ) == PackageManager.PERMISSION_GRANTED

                if (permissionGranted) {
                    cameraLauncher.launch(null)
                } else {
                    permissionLauncher.launch(
                        Manifest.permission.CAMERA
                    )
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Take Photo")
        }

        Spacer(modifier = Modifier.height(20.dp))

        if (receiptPhoto == null) {
            Text("No photo selected")
        } else {
            Image(
                bitmap = receiptPhoto!!.asImageBitmap(),
                contentDescription = "Receipt photo preview",
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp),
                contentScale = ContentScale.Crop
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        OutlinedTextField(
            value = amount,
            onValueChange = { newValue ->
                if (
                    newValue.isEmpty() ||
                    newValue.matches(Regex("""\d*\.?\d{0,2}"""))
                ) {
                    amount = newValue
                    errorMessage = ""
                }
            },
            label = {
                Text("Receipt amount")
            },
            prefix = {
                Text("£")
            },
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Decimal
            ),
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        if (errorMessage.isNotEmpty()) {
            Spacer(modifier = Modifier.height(8.dp))
            Text(errorMessage)
        }

        Spacer(modifier = Modifier.height(20.dp))

        Button(
            onClick = {
                val enteredAmount = amount.toDoubleOrNull()
                val selectedPhoto = receiptPhoto

                when {
                    selectedPhoto == null -> {
                        errorMessage = "Please take a receipt photo"
                    }

                    enteredAmount == null || enteredAmount <= 0 -> {
                        errorMessage = "Please enter a valid amount"
                    }

                    else -> {
                        onSave(
                            enteredAmount,
                            selectedPhoto
                        )
                    }
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Save Receipt")
        }

        Spacer(modifier = Modifier.height(12.dp))

        Button(
            onClick = onCancel,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Cancel")
        }
    }
}