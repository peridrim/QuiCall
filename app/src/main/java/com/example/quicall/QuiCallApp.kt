package com.example.quicall

import android.Manifest
import android.content.pm.PackageManager
import android.content.res.Configuration
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfo
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteScaffold
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteScaffoldDefaults
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteType
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import androidx.window.core.layout.WindowSizeClass
import com.example.quicall.data.Constants
import com.example.quicall.data.ContactsDataSource
import com.example.quicall.screens.add_contact.ContactFormPage
import com.example.quicall.screens.starting.StartingPage
import com.example.quicall.screens.starting.StartingPageModal
import com.example.quicall.screens.starting.StartingPageViewModel
import kotlinx.coroutines.launch


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuiCallApp() {
    val navController = rememberNavController()
    val context = LocalContext.current
    val viewModel: StartingPageViewModel = viewModel(
        factory = object : androidx.lifecycle.ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : androidx.lifecycle.ViewModel> create(modelClass: Class<T>): T {
                return StartingPageViewModel(ContactsDataSource(context)) as T
            }
        }
    )
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val scope = rememberCoroutineScope()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val configuration = LocalConfiguration.current
    val isLandscape = configuration.orientation == Configuration.ORIENTATION_LANDSCAPE

    val contactsPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            viewModel.refreshContacts()
        }
    }

    LaunchedEffect(Unit) {
        val hasContactsPermission = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.READ_CONTACTS
        ) == PackageManager.PERMISSION_GRANTED

        if (hasContactsPermission) {
            viewModel.refreshContacts()
        } else {
            contactsPermissionLauncher.launch(Manifest.permission.READ_CONTACTS)
        }
    }

    val executeActualCall: (String) -> Unit = { phoneNumber ->

        if (uiState.dialSheetState) {
            scope.launch {
                sheetState.hide()
                viewModel.removeDialDigits()
            }.invokeOnCompletion { viewModel.onDialShow(false) }
        }
        Toast.makeText(context, phoneNumber, Toast.LENGTH_SHORT).show()
        viewModel.makeCall(context, phoneNumber)
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { isGranted ->
        if (isGranted) {
            val phoneNumber = viewModel.uiState.value.selectedPhoneNumber
            executeActualCall(phoneNumber)
        }
    }

    val onCallAttempt: (String) -> Unit = { phoneNumber ->
        val hasPermission = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.CALL_PHONE
        ) == PackageManager.PERMISSION_GRANTED


        if (hasPermission) {
            executeActualCall(phoneNumber)
        } else {
            permissionLauncher.launch(Manifest.permission.CALL_PHONE)
        }
    }

    val currentSelectedIndex = when {
        currentRoute == Constants.ROUTE_DESTINATION_ADD_CONTACTS -> 1
        uiState.dialSheetState -> 2
        else -> 0
    }
    val windowAdaptiveInfo = currentWindowAdaptiveInfo()
    val windowSizeClass = windowAdaptiveInfo.windowSizeClass
    val isExpanded = windowSizeClass.isWidthAtLeastBreakpoint(
        WindowSizeClass.WIDTH_DP_EXPANDED_LOWER_BOUND
    )

    LaunchedEffect(currentRoute) {
        if (currentRoute == Constants.ROUTE_DESTINATION_CONTACTS)
            viewModel.refreshContacts()
    }

    NavigationSuiteScaffold(
        containerColor = MaterialTheme.colorScheme.background,
        layoutType =
            when {
                currentSelectedIndex == 1 -> NavigationSuiteType.None
                isLandscape -> NavigationSuiteType.NavigationRail
                else -> NavigationSuiteScaffoldDefaults.calculateFromAdaptiveInfo(windowAdaptiveInfo)
            },
        navigationSuiteItems = {
            menuItems.forEachIndexed { index, item ->
                item(
                    selected = index == currentSelectedIndex,
                    onClick = {
                        when (index) {
                            0, 1 -> {
                                navController.navigate(
                                    if (index == 0)
                                        Constants.ROUTE_DESTINATION_CONTACTS
                                    else
                                        Constants.ROUTE_DESTINATION_ADD_CONTACTS
                                ) {
                                    popUpTo(navController.graph.startDestinationId) { saveState = true }
                                    restoreState = true
                                    launchSingleTop = true
                                }
                                viewModel.onDialShow(false)
                            }
                            2 -> {
                                viewModel.onDialShow(true)
                            }
                        }
                    },
                    icon = {
                        Icon(
                            modifier = Modifier.size(dimensionResource(R.dimen.btn_icon_size)),
                            painter = painterResource(item.iconRes),
                            contentDescription = null
                        )
                    },
                    label = {
                        Text(stringResource(item.labelRes))
                    }
                )
            }
        }
    ) {
        Row(modifier = Modifier.fillMaxSize()) {
            NavHost(
                navController = navController,
                startDestination = Constants.ROUTE_DESTINATION_CONTACTS,
                modifier = Modifier.weight(1f).fillMaxHeight()
            ) {
                composable(Constants.ROUTE_DESTINATION_CONTACTS) {
                    StartingPage(
                        Modifier.fillMaxSize(),
                        viewModel = viewModel,
                        navController = navController,
                        onCallAttempt = onCallAttempt
                    )
                }

                composable(route = Constants.ROUTE_DESTINATION_ADD_CONTACTS) {
                    ContactFormPage(
                        Modifier.fillMaxSize(),
                        navController = navController,
                        isEditMode = false
                    )
                }

                composable(
                    route = Constants.ROUTE_DESTINATION_EDIT_CONTACTS,
                    arguments = listOf(navArgument("contactId") { type = NavType.StringType })
                ) { backStackEntry ->
                    val contactId = backStackEntry.arguments?.getString("contactId")
                    ContactFormPage(
                        Modifier.fillMaxSize(),
                        navController = navController,
                        isEditMode = true,
                        contactId = contactId
                    )
                }
            }

            if (uiState.dialSheetState && isExpanded) {
                StartingPageModal(
                    modifier = Modifier
                        .width(320.dp)
                        .fillMaxHeight(),
                    viewModel = viewModel,
                    sheetState = sheetState,
                    onCallAttempt = onCallAttempt,
                    isExpanded = true
                )
            }
        }
    }

    if (uiState.dialSheetState && !isExpanded) {
        StartingPageModal(
            modifier = Modifier.fillMaxWidth(),
            viewModel = viewModel,
            sheetState = sheetState,
            onCallAttempt = onCallAttempt
        )
    }
}