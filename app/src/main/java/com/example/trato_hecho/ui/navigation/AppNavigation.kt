package com.example.trato_hecho.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.trato_hecho.data.local.TratoHechoDatabase
import com.example.trato_hecho.data.repository.ClienteRepository
import com.example.trato_hecho.data.repository.CotizacionRepository
import com.example.trato_hecho.data.repository.IndicadoresRepository
import com.example.trato_hecho.data.repository.VendedorRepository
import com.example.trato_hecho.ui.screens.HomeScreen
import com.example.trato_hecho.ui.screens.ListaClientesScreen
import com.example.trato_hecho.ui.screens.ListaCotizacionesScreen
import com.example.trato_hecho.ui.screens.ListaVendedoresScreen
import com.example.trato_hecho.ui.screens.LoginScreen
import com.example.trato_hecho.ui.screens.NuevaCotizacionScreen
import com.example.trato_hecho.ui.screens.NuevoClienteScreen
import com.example.trato_hecho.ui.screens.NuevoVendedorScreen
import com.example.trato_hecho.ui.viewmodel.CotizacionViewModel
import com.example.trato_hecho.ui.viewmodel.CotizacionViewModelFactory
import com.example.trato_hecho.ui.viewmodel.HomeViewModel
import com.example.trato_hecho.ui.viewmodel.HomeViewModelFactory
import com.example.trato_hecho.ui.viewmodel.ListaClientesViewModel
import com.example.trato_hecho.ui.viewmodel.ListaClientesViewModelFactory
import com.example.trato_hecho.ui.viewmodel.ListaCotizacionesViewModel
import com.example.trato_hecho.ui.viewmodel.ListaCotizacionesViewModelFactory
import com.example.trato_hecho.ui.viewmodel.ListaVendedoresViewModel
import com.example.trato_hecho.ui.viewmodel.ListaVendedoresViewModelFactory
import com.example.trato_hecho.ui.viewmodel.LoginViewModel
import com.example.trato_hecho.ui.viewmodel.LoginViewModelFactory
import com.example.trato_hecho.ui.viewmodel.NuevoClienteViewModel
import com.example.trato_hecho.ui.viewmodel.NuevoClienteViewModelFactory
import com.example.trato_hecho.ui.viewmodel.NuevoVendedorViewModel
import com.example.trato_hecho.ui.viewmodel.NuevoVendedorViewModelFactory

@Composable
fun AppNavigation() {
    val navController = rememberNavController()
    val context = LocalContext.current

    val database = TratoHechoDatabase.getDatabase(context)
    val clienteRepository = ClienteRepository(database.clienteDao())
    val cotizacionRepository = CotizacionRepository(database.cotizacionDao())
    val vendedorRepository = VendedorRepository(database.vendedorDao())
    val indicadoresRepository = IndicadoresRepository()

    NavHost(navController = navController, startDestination = Routes.Login.route) {

        // 0. Login real (Admin por usuario 'admin', Vendedor por correo)
        composable(Routes.Login.route) {
            val viewModelFactory = LoginViewModelFactory(vendedorRepository)
            val viewModel: LoginViewModel = viewModel(factory = viewModelFactory)

            LoginScreen(
                viewModel = viewModel,
                onLoginSuccess = {
                    navController.navigate(Routes.Home.route) {
                        popUpTo(Routes.Login.route) { inclusive = true }
                    }
                }
            )
        }

        // 1. Dashboard / Home separado por rol
        composable(Routes.Home.route) {
            val viewModelFactory = HomeViewModelFactory(
                clienteRepository,
                cotizacionRepository,
                vendedorRepository,
                indicadoresRepository
            )
            val viewModel: HomeViewModel = viewModel(factory = viewModelFactory)

            HomeScreen(
                viewModel = viewModel,
                onNavigateToVendedores = {
                    navController.navigate(Routes.Vendedores.route)
                },
                onNavigateToNuevoVendedor = {
                    navController.navigate(Routes.NuevoVendedor.route)
                },
                onNavigateToClientes = {
                    navController.navigate(Routes.Clientes.route)
                },
                onNavigateToNuevoCliente = {
                    navController.navigate(Routes.NuevoCliente.route)
                },
                onNavigateToCotizaciones = {
                    navController.navigate(Routes.Cotizaciones.route)
                },
                onNavigateToNuevaCotizacion = {
                    navController.navigate(Routes.NuevaCotizacion.route)
                },
                onLogout = {
                    navController.navigate(Routes.Login.route) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }

        // 2. Lista de Vendedores (Exclusivo Admin)
        composable(Routes.Vendedores.route) {
            val viewModelFactory = ListaVendedoresViewModelFactory(vendedorRepository)
            val viewModel: ListaVendedoresViewModel = viewModel(factory = viewModelFactory)

            ListaVendedoresScreen(
                viewModel = viewModel,
                onNavigateToNuevoVendedor = {
                    navController.navigate(Routes.NuevoVendedor.route)
                },
                onNavigateToEditarVendedor = { correo ->
                    navController.navigate("${Routes.NuevoVendedor.route}?vendedorCorreo=$correo")
                },
                onNavigateBack = { navController.popBackStack() }
            )
        }

        // 3. Formulario Nuevo / Editar Vendedor (Exclusivo Admin)
        composable(
            route = "${Routes.NuevoVendedor.route}?vendedorCorreo={vendedorCorreo}",
            arguments = listOf(
                navArgument("vendedorCorreo") {
                    type = NavType.StringType
                    defaultValue = ""
                }
            )
        ) { backStackEntry ->
            val vendedorCorreo = backStackEntry.arguments?.getString("vendedorCorreo") ?: ""
            val viewModelFactory = NuevoVendedorViewModelFactory(vendedorRepository)
            val viewModel: NuevoVendedorViewModel = viewModel(factory = viewModelFactory)

            NuevoVendedorScreen(
                viewModel = viewModel,
                vendedorCorreo = vendedorCorreo,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        // 4. Lista de Clientes (Vendedor)
        composable(Routes.Clientes.route) {
            val viewModelFactory = ListaClientesViewModelFactory(clienteRepository)
            val viewModel: ListaClientesViewModel = viewModel(factory = viewModelFactory)

            ListaClientesScreen(
                viewModel = viewModel,
                onNavigateToNuevoCliente = {
                    navController.navigate(Routes.NuevoCliente.route)
                },
                onNavigateToEditarCliente = { rut ->
                    navController.navigate("${Routes.NuevoCliente.route}?clienteRut=$rut")
                },
                onNavigateToNuevaCotizacion = {
                    navController.navigate(Routes.Cotizaciones.route)
                },
                onNavigateBack = { navController.popBackStack() }
            )
        }

        // 5. Formulario Nuevo / Editar Cliente (Vendedor)
        composable(
            route = "${Routes.NuevoCliente.route}?clienteRut={clienteRut}",
            arguments = listOf(
                navArgument("clienteRut") {
                    type = NavType.StringType
                    defaultValue = ""
                }
            )
        ) { backStackEntry ->
            val clienteRut = backStackEntry.arguments?.getString("clienteRut") ?: ""
            val viewModelFactory = NuevoClienteViewModelFactory(clienteRepository)
            val viewModel: NuevoClienteViewModel = viewModel(factory = viewModelFactory)

            NuevoClienteScreen(
                viewModel = viewModel,
                clienteRut = clienteRut,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        // 6. Lista de Cotizaciones (Vendedor)
        composable(Routes.Cotizaciones.route) {
            val viewModelFactory = ListaCotizacionesViewModelFactory(cotizacionRepository)
            val viewModel: ListaCotizacionesViewModel = viewModel(factory = viewModelFactory)

            ListaCotizacionesScreen(
                viewModel = viewModel,
                onNavigateToNuevaCotizacion = {
                    navController.navigate(Routes.NuevaCotizacion.route)
                },
                onNavigateToEditarCotizacion = { id ->
                    navController.navigate("${Routes.NuevaCotizacion.route}?cotizacionId=$id")
                },
                onNavigateBack = { navController.popBackStack() }
            )
        }

        // 7. Formulario Nueva / Editar Cotización (Vendedor)
        composable(
            route = "${Routes.NuevaCotizacion.route}?cotizacionId={cotizacionId}",
            arguments = listOf(
                navArgument("cotizacionId") {
                    type = NavType.IntType
                    defaultValue = -1
                }
            )
        ) { backStackEntry ->
            val cotizacionId = backStackEntry.arguments?.getInt("cotizacionId") ?: -1
            val viewModelFactory = CotizacionViewModelFactory(cotizacionRepository)
            val viewModel: CotizacionViewModel = viewModel(factory = viewModelFactory)

            NuevaCotizacionScreen(
                viewModel = viewModel,
                cotizacionId = cotizacionId,
                onNavigateBack = { navController.popBackStack() }
            )
        }
    }
}