package com.example.ui.navigation

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Assignment
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.AddCircleOutline
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.R
import com.example.model.Atendente
import com.example.ui.screens.AnimaisScreen
import com.example.ui.screens.AtendimentosRegistradosScreen
import com.example.ui.screens.CriarContaScreen
import com.example.ui.screens.InicioScreen
import com.example.ui.screens.LoginScreen
import com.example.ui.screens.PagamentosScreen
import com.example.ui.screens.RecebimentoScreen
import com.example.ui.viewmodel.AnimaisViewModel
import com.example.ui.viewmodel.AtendimentosViewModel
import com.example.ui.viewmodel.AuthViewModel
import com.example.ui.viewmodel.InicioViewModel
import com.example.ui.viewmodel.PagamentosViewModel
import com.example.ui.viewmodel.PetShopViewModelFactory
import com.example.ui.viewmodel.RecebimentoViewModel
import kotlinx.coroutines.launch

object Routes {
  const val LOGIN = "login"
  const val CRIAR_CONTA = "criar_conta"
  const val INICIO = "inicio"
  const val RECEBIMENTO = "recebimento"
  const val ANIMAIS = "animais"
  const val PAGAMENTOS = "pagamentos"
  const val ATENDIMENTOS = "atendimentos"
}

private data class DrawerNavItem(
  val route: String,
  val label: String,
  val icon: ImageVector,
  val testTag: String,
)

private val itensMenuLateral =
  listOf(
    DrawerNavItem(Routes.INICIO, "Início", Icons.Filled.Home, "drawer_item_inicio"),
    DrawerNavItem(
      Routes.RECEBIMENTO,
      "Recebimento",
      Icons.Filled.AddCircleOutline,
      "drawer_item_recebimento",
    ),
    DrawerNavItem(Routes.ANIMAIS, "Animais", Icons.Filled.Pets, "drawer_item_animais"),
    DrawerNavItem(
      Routes.PAGAMENTOS,
      "Pagamentos",
      Icons.Filled.Payments,
      "drawer_item_pagamentos",
    ),
    DrawerNavItem(
      Routes.ATENDIMENTOS,
      "Atendimentos registrados",
      Icons.AutoMirrored.Filled.Assignment,
      "drawer_item_atendimentos",
    ),
  )

@Composable
fun PetShopApp(
  viewModelFactory: PetShopViewModelFactory,
  navController: NavHostController = rememberNavController(),
) {
  val authViewModel: AuthViewModel = viewModel(factory = viewModelFactory)
  val inicioViewModel: InicioViewModel = viewModel(factory = viewModelFactory)
  val recebimentoViewModel: RecebimentoViewModel = viewModel(factory = viewModelFactory)
  val animaisViewModel: AnimaisViewModel = viewModel(factory = viewModelFactory)
  val pagamentosViewModel: PagamentosViewModel = viewModel(factory = viewModelFactory)
  val atendimentosViewModel: AtendimentosViewModel = viewModel(factory = viewModelFactory)

  val atendenteAutenticado by authViewModel.atendenteAutenticado.collectAsStateWithLifecycle()
  val navBackStackEntry by navController.currentBackStackEntryAsState()
  val rotaAtual = navBackStackEntry?.destination?.route

  // Garante que apenas atendentes autenticados acessem as telas internas
  LaunchedEffect(atendenteAutenticado, rotaAtual) {
    val ehTelaPublica = rotaAtual == Routes.LOGIN || rotaAtual == Routes.CRIAR_CONTA
    if (atendenteAutenticado == null && rotaAtual != null && !ehTelaPublica) {
      navController.navigate(Routes.LOGIN) {
        popUpTo(0) { inclusive = true }
        launchSingleTop = true
      }
    }
  }

  val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
  val scope = rememberCoroutineScope()

  val navegarParaInterna: (String) -> Unit = { destino ->
    scope.launch { drawerState.close() }
    if (rotaAtual != destino) {
      navController.navigate(destino) {
        popUpTo(Routes.INICIO) { saveState = true }
        launchSingleTop = true
        restoreState = true
      }
    }
  }

  val sairDaConta: () -> Unit = {
    scope.launch { drawerState.close() }
    authViewModel.sairDaConta()
    navController.navigate(Routes.LOGIN) {
      popUpTo(0) { inclusive = true }
      launchSingleTop = true
    }
  }

  NavHost(
    navController = navController,
    startDestination = Routes.LOGIN,
  ) {
    composable(Routes.LOGIN) {
      val loginState by authViewModel.loginUiState.collectAsStateWithLifecycle()
      LoginScreen(
        uiState = loginState,
        onEmailChange = authViewModel::onLoginEmailChange,
        onSenhaChange = authViewModel::onLoginSenhaChange,
        onEntrarClick = {
          authViewModel.entrar {
            navController.navigate(Routes.INICIO) {
              popUpTo(Routes.LOGIN) { inclusive = true }
              launchSingleTop = true
            }
          }
        },
        onCriarContaClick = {
          authViewModel.limparErrosCadastro()
          navController.navigate(Routes.CRIAR_CONTA)
        },
      )
    }

    composable(Routes.CRIAR_CONTA) {
      val cadastroState by authViewModel.cadastroUiState.collectAsStateWithLifecycle()
      CriarContaScreen(
        uiState = cadastroState,
        onNomeChange = authViewModel::onCadastroNomeChange,
        onEmailChange = authViewModel::onCadastroEmailChange,
        onSenhaChange = authViewModel::onCadastroSenhaChange,
        onConfirmarSenhaChange = authViewModel::onCadastroConfirmarSenhaChange,
        onCriarContaClick = {
          authViewModel.criarConta {
            navController.navigate(Routes.INICIO) {
              popUpTo(Routes.LOGIN) { inclusive = true }
              launchSingleTop = true
            }
          }
        },
        onVoltarLoginClick = { navController.popBackStack() },
      )
    }

    composable(Routes.INICIO) {
      val atendente = atendenteAutenticado ?: return@composable
      val resumo by inicioViewModel.resumoUiState.collectAsStateWithLifecycle()
      TelaInternaComDrawer(
        titulo = "Início",
        rotaAtual = Routes.INICIO,
        atendente = atendente,
        drawerState = drawerState,
        onAbrirDrawer = { scope.launch { drawerState.open() } },
        onVoltarParaInicio = null,
        onNavegar = navegarParaInterna,
        onSair = sairDaConta,
      ) { innerModifier ->
        InicioScreen(
          atendente = atendente,
          resumo = resumo,
          onAbrirRecebimento = { navegarParaInterna(Routes.RECEBIMENTO) },
          onAbrirAnimais = { navegarParaInterna(Routes.ANIMAIS) },
          onAbrirPagamentos = { navegarParaInterna(Routes.PAGAMENTOS) },
          onAbrirAtendimentos = { navegarParaInterna(Routes.ATENDIMENTOS) },
          onSairDaConta = sairDaConta,
          modifier = innerModifier,
        )
      }
    }

    composable(Routes.RECEBIMENTO) {
      val atendente = atendenteAutenticado ?: return@composable
      val uiState by recebimentoViewModel.uiState.collectAsStateWithLifecycle()
      val tutores by recebimentoViewModel.tutoresCadastrados.collectAsStateWithLifecycle()
      TelaInternaComDrawer(
        titulo = "Recebimento",
        rotaAtual = Routes.RECEBIMENTO,
        atendente = atendente,
        drawerState = drawerState,
        onAbrirDrawer = { scope.launch { drawerState.open() } },
        onVoltarParaInicio = { navController.popBackStack(Routes.INICIO, inclusive = false) },
        onNavegar = navegarParaInterna,
        onSair = sairDaConta,
      ) { innerModifier ->
        RecebimentoScreen(
          atendente = atendente,
          uiState = uiState,
          tutoresCadastrados = tutores,
          onTutorNomeChange = recebimentoViewModel::onTutorNomeChange,
          onTutorTelefoneChange = recebimentoViewModel::onTutorTelefoneChange,
          onSelecionarTutorExistente = recebimentoViewModel::selecionarTutorExistente,
          onDesvincularTutorExistente = recebimentoViewModel::desvincularTutorExistente,
          onAnimalNomeChange = recebimentoViewModel::onAnimalNomeChange,
          onAnimalPorteChange = recebimentoViewModel::onAnimalPorteChange,
          onAnimalServicoToggle = recebimentoViewModel::onAnimalServicoToggle,
          onTentativaCombinacaoInvalida = recebimentoViewModel::informarCombinacaoInvalida,
          onAlternarExpansaoAnimal = recebimentoViewModel::alternarExpansaoAnimal,
          onAdicionarAnimal = recebimentoViewModel::adicionarAnimal,
          onRemoverAnimal = recebimentoViewModel::removerAnimal,
          onRegistrarClick = { recebimentoViewModel.registrarAtendimento(atendente) },
          onFecharConfirmacao = recebimentoViewModel::fecharConfirmacaoRegistro,
          modifier = innerModifier,
        )
      }
    }

    composable(Routes.ANIMAIS) {
      val atendente = atendenteAutenticado ?: return@composable
      val uiState by animaisViewModel.uiState.collectAsStateWithLifecycle()
      TelaInternaComDrawer(
        titulo = "Animais",
        rotaAtual = Routes.ANIMAIS,
        atendente = atendente,
        drawerState = drawerState,
        onAbrirDrawer = { scope.launch { drawerState.open() } },
        onVoltarParaInicio = { navController.popBackStack(Routes.INICIO, inclusive = false) },
        onNavegar = navegarParaInterna,
        onSair = sairDaConta,
      ) { innerModifier ->
        AnimaisScreen(
          uiState = uiState,
          onSelecionarFiltro = animaisViewModel::selecionarFiltro,
          onSolicitarRetirada = animaisViewModel::solicitarRetirada,
          onConfirmarRetirada = animaisViewModel::confirmarRetirada,
          onCancelarRetirada = animaisViewModel::cancelarConfirmacaoRetirada,
          modifier = innerModifier,
        )
      }
    }

    composable(Routes.PAGAMENTOS) {
      val atendente = atendenteAutenticado ?: return@composable
      val uiState by pagamentosViewModel.uiState.collectAsStateWithLifecycle()
      TelaInternaComDrawer(
        titulo = "Pagamentos",
        rotaAtual = Routes.PAGAMENTOS,
        atendente = atendente,
        drawerState = drawerState,
        onAbrirDrawer = { scope.launch { drawerState.open() } },
        onVoltarParaInicio = { navController.popBackStack(Routes.INICIO, inclusive = false) },
        onNavegar = navegarParaInterna,
        onSair = sairDaConta,
      ) { innerModifier ->
        PagamentosScreen(
          uiState = uiState,
          onSelecionarAtendimento = pagamentosViewModel::selecionarAtendimento,
          onGerarCodigoPix = pagamentosViewModel::gerarCodigoPix,
          onCopiarCodigoEConfirmar = pagamentosViewModel::copiarCodigoEIniciarSimulacao,
          modifier = innerModifier,
        )
      }
    }

    composable(Routes.ATENDIMENTOS) {
      val atendente = atendenteAutenticado ?: return@composable
      val atendimentos by atendimentosViewModel.atendimentos.collectAsStateWithLifecycle()
      TelaInternaComDrawer(
        titulo = "Atendimentos registrados",
        rotaAtual = Routes.ATENDIMENTOS,
        atendente = atendente,
        drawerState = drawerState,
        onAbrirDrawer = { scope.launch { drawerState.open() } },
        onVoltarParaInicio = { navController.popBackStack(Routes.INICIO, inclusive = false) },
        onNavegar = navegarParaInterna,
        onSair = sairDaConta,
      ) { innerModifier ->
        AtendimentosRegistradosScreen(
          atendimentos = atendimentos,
          modifier = innerModifier,
        )
      }
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TelaInternaComDrawer(
  titulo: String,
  rotaAtual: String,
  atendente: Atendente,
  drawerState: androidx.compose.material3.DrawerState,
  onAbrirDrawer: () -> Unit,
  onVoltarParaInicio: (() -> Unit)?,
  onNavegar: (String) -> Unit,
  onSair: () -> Unit,
  content: @Composable (Modifier) -> Unit,
) {
  ModalNavigationDrawer(
    drawerState = drawerState,
    drawerContent = {
      ModalDrawerSheet(modifier = Modifier.fillMaxWidth(0.82f)) {
        Column(
          modifier =
            Modifier.fillMaxWidth()
              .background(MaterialTheme.colorScheme.primary)
              .padding(horizontal = 20.dp, vertical = 22.dp),
        ) {
          Image(
            painter = painterResource(id = R.drawable.img_petshop_icon_fg_1796256602163),
            contentDescription = "Ícone Pet Shop",
            contentScale = ContentScale.Crop,
            modifier = Modifier.size(52.dp).clip(RoundedCornerShape(14.dp)),
          )
          Spacer(modifier = Modifier.height(12.dp))
          Text(
            text = "Pet Shop – Banho e Tosa",
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onPrimary,
          )
          Spacer(modifier = Modifier.height(4.dp))
          Text(
            text = atendente.nome,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.95f),
          )
          Text(
            text = atendente.email,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.8f),
          )
        }

        Spacer(modifier = Modifier.height(10.dp))

        itensMenuLateral.forEach { item ->
          NavigationDrawerItem(
            label = { Text(item.label) },
            selected = rotaAtual == item.route,
            onClick = { onNavegar(item.route) },
            icon = { Icon(item.icon, contentDescription = null) },
            modifier =
              Modifier.padding(NavigationDrawerItemDefaults.ItemPadding).testTag(item.testTag),
          )
        }

        Spacer(modifier = Modifier.weight(1f))
        HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp))
        Spacer(modifier = Modifier.height(8.dp))

        NavigationDrawerItem(
          label = { Text("Sair da conta") },
          selected = false,
          onClick = onSair,
          icon = { Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null) },
          modifier =
            Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
              .padding(bottom = 12.dp)
              .testTag("drawer_item_sair"),
        )
      }
    },
  ) {
    Scaffold(
      contentWindowInsets = WindowInsets.safeDrawing,
      containerColor = MaterialTheme.colorScheme.background,
      topBar = {
        TopAppBar(
          title = {
            Text(
              text = titulo,
              style = MaterialTheme.typography.titleLarge,
            )
          },
          colors =
            TopAppBarDefaults.topAppBarColors(
              containerColor = MaterialTheme.colorScheme.primary,
              titleContentColor = MaterialTheme.colorScheme.onPrimary,
              navigationIconContentColor = MaterialTheme.colorScheme.onPrimary,
              actionIconContentColor = MaterialTheme.colorScheme.onPrimary,
            ),
          navigationIcon = {
            if (onVoltarParaInicio != null) {
              IconButton(
                onClick = onVoltarParaInicio,
                modifier = Modifier.testTag("topbar_voltar_button"),
              ) {
                Icon(
                  imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                  contentDescription = "Voltar ao Início",
                )
              }
            } else {
              IconButton(
                onClick = onAbrirDrawer,
                modifier = Modifier.testTag("topbar_menu_button"),
              ) {
                Icon(
                  imageVector = Icons.Filled.Menu,
                  contentDescription = "Abrir menu de navegação",
                )
              }
            }
          },
          actions = {
            if (onVoltarParaInicio != null) {
              IconButton(
                onClick = onAbrirDrawer,
                modifier = Modifier.testTag("topbar_drawer_button"),
              ) {
                Icon(
                  imageVector = Icons.Filled.Menu,
                  contentDescription = "Abrir menu de navegação",
                )
              }
            }
          },
        )
      },
    ) { innerPadding ->
      Box(modifier = Modifier.padding(innerPadding)) {
        content(Modifier)
      }
    }
  }
}
