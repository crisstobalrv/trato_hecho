package com.example.trato_hecho.ui.screens

import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.trato_hecho.ui.components.TratoHechoTopBar
import com.example.trato_hecho.ui.viewmodel.ListaVendedoresViewModel

@Composable
fun ListaVendedoresScreen(
    viewModel: ListaVendedoresViewModel,
    onNavigateToNuevoVendedor: () -> Unit,
    onNavigateToEditarVendedor: (String) -> Unit,
    onNavigateBack: () -> Unit
) {
    val vendedores by viewModel.vendedores.collectAsState()
    val context = LocalContext.current

    Scaffold(
        topBar = {
            TratoHechoTopBar(
                titulo = "Equipo de Vendedores",
                onNavigateBack = onNavigateBack,
                actions = {
                    IconButton(onClick = {
                        viewModel.sincronizar()
                        Toast.makeText(context, "Sincronizando vendedores...", Toast.LENGTH_SHORT).show()
                    }) {
                        Icon(Icons.Filled.Refresh, contentDescription = "Sincronizar")
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = onNavigateToNuevoVendedor) {
                Icon(Icons.Filled.Add, contentDescription = "Agregar Vendedor")
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp)
        ) {
            Text(
                text = "Vendedores Habilitados",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 8.dp)
            )

            if (vendedores.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("No hay vendedores registrados.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(vendedores) { vendedor ->
                        Card(
                            onClick = { onNavigateToEditarVendedor(vendedor.correo) },
                            modifier = Modifier.fillMaxWidth(),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Badge,
                                    contentDescription = null,
                                    modifier = Modifier.size(40.dp),
                                    tint = MaterialTheme.colorScheme.primary
                                )
                                Spacer(modifier = Modifier.width(16.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(text = vendedor.nombre, fontWeight = FontWeight.Bold)
                                    Text(text = vendedor.correo, style = MaterialTheme.typography.bodyMedium)
                                    Text(
                                        text = "Toca la tarjeta para editar",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.secondary
                                    )
                                }
                                IconButton(onClick = {
                                    viewModel.eliminarVendedor(vendedor)
                                    Toast.makeText(context, "Vendedor eliminado", Toast.LENGTH_SHORT).show()
                                }) {
                                    Icon(
                                        imageVector = Icons.Filled.Delete,
                                        contentDescription = "Eliminar vendedor",
                                        tint = MaterialTheme.colorScheme.error
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}