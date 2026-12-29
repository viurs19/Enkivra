package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.model.UserRole
import com.example.ui.screens.doctor.DoctorPortalScreen
import com.example.ui.screens.patient.PatientPortalScreen
import com.example.ui.screens.roles.RoleSelectionScreen
import com.example.ui.screens.secretary.SecretaryPortalScreen
import com.example.ui.state.ClinicViewModel
import com.example.ui.theme.ShifaClinicTheme
import kotlinx.coroutines.flow.collectLatest

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ShifaClinicTheme {
                ShifaClinicRoot()
            }
        }
    }
}

@Composable
fun ShifaClinicRoot(
    viewModel: ClinicViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(Unit) {
        viewModel.events.collectLatest { message ->
            snackbarHostState.showSnackbar(message)
        }
    }

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = MaterialTheme.colorScheme.background,
            snackbarHost = {
                SnackbarHost(
                    hostState = snackbarHostState,
                    modifier = Modifier
                        .navigationBarsPadding()
                        .imePadding()
                )
            }
        ) { _ ->
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.TopCenter
            ) {
                if (uiState.isLoading) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                    }
                } else {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .widthIn(max = 680.dp)
                    ) {
                        Crossfade(
                            targetState = uiState.currentRole,
                            label = "portal_crossfade"
                        ) { role ->
                            when (role) {
                                UserRole.ROLE_SELECT -> RoleSelectionScreen(
                                    onSelectRole = { viewModel.selectRole(it) }
                                )
                                UserRole.DOCTOR -> DoctorPortalScreen(
                                    uiState = uiState,
                                    viewModel = viewModel,
                                    onBackToEntry = { viewModel.returnToEntryScreen() }
                                )
                                UserRole.SECRETARY -> SecretaryPortalScreen(
                                    uiState = uiState,
                                    viewModel = viewModel,
                                    onBackToEntry = { viewModel.returnToEntryScreen() }
                                )
                                UserRole.PATIENT -> PatientPortalScreen(
                                    uiState = uiState,
                                    viewModel = viewModel,
                                    onBackToEntry = { viewModel.returnToEntryScreen() }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
