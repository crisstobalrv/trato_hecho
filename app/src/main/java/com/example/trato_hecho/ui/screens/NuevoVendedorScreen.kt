package com.example.trato_hecho.ui.screens

import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.trato_hecho.ui.components.TratoHechoTopBar
import com.example.trato_hecho.ui.components.ValidatedTextField
import com.example.trato_hecho.ui.viewmodel.NuevoVendedorViewModel

@Composable
fun NuevoVendedorScreen(
    viewModel: NuevoVendedorViewModel,
    vendedorCorreo: String = "",
    onNavigateBack: () -> Unit
) {
    val state by viewModel.state.collectAsState()
    val context = LocalContext.current

    LaunchedEffect(vendedorCorreo) {
        if (vendedorCorreo.isNotBlank()) {
            viewModel.cargarVendedor(vendedorCorreo)
        }
    }

    Scaffold(
        topBar = {
            TratoHechoTopBar(
                titulo = if (state.esEdicion) "Editar Vendedor" else "Registrar Vendedor",
                onNavigateBack = onNavigateBack
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = if (state.esEdicion) "Modificar Cuenta Comercial" else "Nueva Cuenta de Vendedor",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 24.dp)
            )

            ValidatedTextField(
                value = state.nombre,
                onValueChange = { viewModel.onNombreChanged(it) },
                label = "Nombre Completo",
                errorMessage = state.nombreError
            )

            Spacer(modifier = Modifier.height(8.dp))

            ValidatedTextField(
                value = state.correo,
                onValueChange = {
                    if (!state.esEdicion) viewModel.onCorreoChanged(it)
                },
                label = if (state.esEdicion) "Correo (no editable)" else "Correo Corporativo",
                errorMessage = state.correoError,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email)
            )

            Spacer(modifier = Modifier.height(8.dp))

            ValidatedTextField(
                value = state.password,
                onValueChange = { viewModel.onPasswordChanged(it) },
                label = "Contraseña de Acceso",
                errorMessage = state.passwordError,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                visualTransformation = PasswordVisualTransformation()
            )

            Spacer(modifier = Modifier.height(32.dp))

            Button(
                onClick = {
                    val msg = if (state.esEdicion) "Vendedor actualizado" else "Vendedor creado correctamente"
                    viewModel.guardarVendedor(
                        onSuccess = {
                            Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                            onNavigateBack()
                        }
                    )
                },
                enabled = state.isFormValid,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(if (state.esEdicion) "Actualizar Vendedor" else "Guardar Vendedor")
            }
        }
    }
}