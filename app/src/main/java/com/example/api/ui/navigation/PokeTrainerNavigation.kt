package com.example.api.ui.navigation

import android.widget.Toast
import androidx.activity.compose.LocalActivity
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import com.example.api.PokeTrainerApp
import com.example.api.data.AuthEvents
import com.example.api.ui.screens.auth.LoginScreen
import com.example.api.ui.screens.auth.RegisterScreen
import com.example.api.ui.screens.auth.SplashScreen
import com.example.api.ui.screens.pokemon.CreatePokemonScreen
import com.example.api.ui.screens.pokemon.EditPokemonScreen
import com.example.api.ui.screens.pokemon.MyPokemonScreen
import com.example.api.ui.screens.pokemon.PokemonDetailScreen
import com.example.api.ui.screens.profile.ProfileScreen
import com.example.api.ui.screens.trainers.TrainerDetailScreen
import com.example.api.ui.screens.trainers.TrainerScreen

@Composable
fun PokeTrainerNavigation(){
    val container = (LocalContext.current.applicationContext as PokeTrainerApp).container
    val activity = LocalActivity.current

    val backStack = rememberNavBackStack(Splash)
    val navigator = remember(backStack) { Navigator(backStack) }

    val context = LocalContext.current
    LaunchedEffect(Unit) {
        AuthEvents.sessionExpired.collect {
            if (navigator.current !in listOf(Splash, Login, Register)){
                navigator.replaceAll(Login)
                Toast.makeText(context, "Tu sesion expiro, inicia sesion de nuevo", Toast.LENGTH_LONG).show()
            }
        }
    }

    val currentTab = TopLevelDestination.entries.find { it.key == navigator.current }

    Scaffold(
        contentWindowInsets = WindowInsets(0),
        bottomBar = {
            if (currentTab != null){
                NavigationBar {
                    TopLevelDestination.entries.forEach { tab ->
                        NavigationBarItem(
                            selected = tab == currentTab,
                            onClick = {if (tab != currentTab) navigator.switchTab(tab)},
                            icon = { Icon(tab.icon, contentDescription = tab.label) },
                            label = { Text(tab.label) }
                        )
                    }
                }
            }
        }
    ) { padding ->
        NavDisplay(
            modifier = Modifier.padding(padding),
            backStack = backStack,
            onBack = {if (!navigator.goBack()) activity?.finish()},
            entryDecorators = listOf(
                rememberSaveableStateHolderNavEntryDecorator(),
                rememberViewModelStoreNavEntryDecorator()
            ),
            entryProvider = entryProvider {
                entry<Splash>{
                    SplashScreen(
                        tokenManager = container.tokenManager,
                        onResult = {hayToken ->
                            navigator.replaceAll(if (hayToken) MyPokemon else Login)
                        }
                    )
                }
                entry<Login>{
                    LoginScreen(
                        onLoggedIn = {navigator.replaceAll(MyPokemon)},
                        onRegisterClick = {navigator.navigate(Register)}
                    )
                }
                entry<Register>{
                    RegisterScreen(
                        onBack = {navigator.goBack()},
                        onRegistered = {navigator.replaceAll(MyPokemon)}
                    )
                }
                entry<MyPokemon>{
                    MyPokemonScreen(
                        onPokemonClick = {id -> navigator.navigate(PokemonDetail(id))},
                        onAddClick = {navigator.navigate(CreatePokemon)},
                        onLoggedOut = {navigator.replaceAll(Login)}
                    )
                }

                entry<CreatePokemon>{
                    CreatePokemonScreen(
                        onBack = {navigator.goBack()},
                        onSaved = {id -> navigator.replaceTop(PokemonDetail(id))}
                    )
                }

                entry<PokemonDetail>{ key ->
                    PokemonDetailScreen(
                        id = key.id,
                        onBack = {navigator.goBack()},
                        onEdit = {id -> navigator.navigate(EditPokemon(id))},
                        onTrainerClick = {id -> navigator.navigate(TrainerDetail(id))}
                    )
                }

                entry<EditPokemon> { key ->
                    EditPokemonScreen(
                        id = key.id,
                        onBack = {navigator.goBack()}
                    )
                }
                entry<Trainers>{
                    TrainerScreen(
                        onTrainerClick = {id -> navigator.navigate(TrainerDetail(id))}
                    )
                }
                entry<Profile>{
                    ProfileScreen(
                        onSessionClosed = {navigator.replaceAll(Login)}
                    )
                }

                entry<TrainerDetail> { key ->
                    TrainerDetailScreen(
                        id= key.id,
                        onBack = {navigator.goBack()},
                        onPokemonClick = {id -> navigator.navigate(PokemonDetail(id))},
                        onEditProfile = {navigator.switchTab(TopLevelDestination.PROFILE)}
                    )

                }
            }
        )
    }
}