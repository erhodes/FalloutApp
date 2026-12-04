package com.erhodes.falloutapp

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Place
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.erhodes.falloutapp.presentation.*
import com.erhodes.falloutapp.ui.*
import com.erhodes.falloutapp.util.popBackTo
import com.erhodes.falloutapp.util.popScreens
import falloutapp.composeapp.generated.resources.*
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

enum class FalloutScreen(val title: StringResource) {
    CharacterList(title = Res.string.character_list),
    CharacterCreation(title = Res.string.character_creation),
    CharacterScreen(title = Res.string.character_screen),
    AddItemScreen(title = Res.string.acquire_item),
    BonusSkillsScreen(title = Res.string.bonus_skills),
    PerkSelectScreen(title = Res.string.select_perk),
    LearnRecipeScreen(title = Res.string.learn_recipe),
    ManageConditionsScreen(title = Res.string.manage_conditions),
    Login(title = Res.string.login),
    EncounterScreen(title = Res.string.encounters),
    LocationScreen(title = Res.string.location_screen),
    StoreScreen(title = Res.string.store),
    VehicleScreen(title = Res.string.vehicle)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FalloutAppBar(
    currentScreen: FalloutScreen,
    canNavigateBack: Boolean,
    navigateUp: () -> Unit,
    actions: @Composable RowScope.() -> Unit = {}
) {
    TopAppBar(
        title = { Text(stringResource(currentScreen.title)) },
        actions = actions,
        navigationIcon = {
            if (canNavigateBack) {
                IconButton(onClick = navigateUp) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = stringResource(Res.string.back_button)
                    )
                }
            }
        }
    )
}

@Composable
fun FalloutApp(
    characterViewModel: CharacterViewModel = viewModel { CharacterViewModel() },
    itemViewModel: ItemViewModel = viewModel { ItemViewModel() },
    creationViewModel: CharacterCreationViewModel = viewModel { CharacterCreationViewModel() },
    loginStateViewModel: LoginStateViewModel = viewModel { LoginStateViewModel() },
    conditionsViewModel: ConditionsViewModel = viewModel { ConditionsViewModel() },
    remoteEncounterViewModel: RemoteEncounterViewModel = viewModel { RemoteEncounterViewModel() },
    remoteLocationViewModel: RemoteLocationViewModel = viewModel { RemoteLocationViewModel() },
    navController: NavHostController = rememberNavController()
) {
    // Get current back stack entry
    val backStackEntry by navController.currentBackStackEntryAsState()
    // Get the name of the current screen
    val currentScreen = FalloutScreen.entries.firstOrNull { it.name == backStackEntry?.destination?.route } ?: FalloutScreen.CharacterScreen

    LaunchedEffect(Unit) {
        loginStateViewModel.automaticLogin()
    }
    // Hoisted so the app bar can tell when the current screen is scrolled to the top.
    val scrollState = rememberScrollState()
    val atTop by remember { derivedStateOf { scrollState.value == 0 } }

    // The Login screen hosts the campaign view; refresh campaign data on the way in.
    val openLogin: () -> Unit = {
        loginStateViewModel.syncCampaign()
        navController.navigate(FalloutScreen.Login.name) { launchSingleTop = true }
    }

    Scaffold(
        topBar = {
            FalloutAppBar(
                currentScreen = currentScreen,
                canNavigateBack = navController.previousBackStackEntry != null,
                navigateUp = { navController.popScreens() },
                actions = {
                    if (currentScreen == FalloutScreen.CharacterScreen) {
                        // Only offered at the top of the character screen; fades out on scroll down.
                        AnimatedVisibility(visible = atTop, enter = fadeIn(), exit = fadeOut()) {
                            IconButton(onClick = openLogin) {
                                Icon(
                                    imageVector = Icons.Filled.Place,
                                    contentDescription = stringResource(Res.string.open_campaign)
                                )
                            }
                        }
                    }
                }
            )
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = FalloutScreen.CharacterList.name,
            modifier = Modifier.fillMaxSize()
                .verticalScroll(scrollState)
                .padding(innerPadding)
        ) {
            composable(route = FalloutScreen.CharacterList.name) {
                val characterList = remember { characterViewModel.characters }
                val connected by loginStateViewModel.loginState.collectAsState()
                CharacterListScreen(
                    characters = characterList,
                    connected = connected,
                    onSelect = {
                        characterViewModel.setActiveCharacter(it)
                        navController.navigate(FalloutScreen.CharacterScreen.name)
                    },
                    onDeleteClicked = { characterViewModel.onDeleteCharacterClicked(it) },
                    onNewCharacter = {
                        creationViewModel.startNewCreation()
                        navController.navigate(FalloutScreen.CharacterCreation.name)
                    },
                    onLogin = openLogin
                )
            }
            composable(route = FalloutScreen.CharacterCreation.name) {
                val uiState by creationViewModel.creationUiState.collectAsState()
                CharacterCreationScreen(
                    uiState = uiState,
                    onIncrement = { creationViewModel.incrementStat(it) },
                    onDecrement = { creationViewModel.decrementStat(it) },
                    onMajorClicked = { creationViewModel.onMajorClicked(it) },
                    onMinorClicked = { creationViewModel.onMinorClicked(it) },
                    onComplete = {
                        val newChar = creationViewModel.addCharacter(it, uiState)
                        characterViewModel.setActiveCharacter(newChar)
                        characterViewModel.resetBonusSkillsState(newChar.intelligence, false)
                        navController.navigate(FalloutScreen.BonusSkillsScreen.name)
                    }
                )
            }
            composable(route = FalloutScreen.CharacterScreen.name) {
                val uiState by characterViewModel.activeCharacterState.collectAsState()

                CharacterScreen(
                    state = uiState,
                    onTakeDamage = { characterViewModel.onDamageCharacterClicked(it) },
                    onHealDamage = { characterViewModel.onHealCharacterClicked(it) },
                    onRepair = { characterViewModel.onRepairArmorClicked(it) },
                    onModifyStress = { characterViewModel.onModifyStressClicked(it) },
                    onModifyFear = { characterViewModel.onModifyFearClicked(it) },
                    onModifyFatigue = { characterViewModel.onModifyFatigueClicked(it) },
                    onModifyRadiation = { characterViewModel.onModifyRadiationClicked(it) },
                    onGainMilestone = {
                        characterViewModel.resetBonusSkillsState(1, true)
                        navController.navigate(FalloutScreen.BonusSkillsScreen.name)
                    },
                    onAddPerk = { navController.navigate(FalloutScreen.PerkSelectScreen.name) },
                    onRemovePerk = { characterViewModel.onRemovePerk(it) },
                    onLearnRecipe = { navController.navigate(FalloutScreen.LearnRecipeScreen.name) },
                    onRemoveRecipe = { characterViewModel.onRemoveRecipe(it) },
                    onCraftRecipe = { characterViewModel.onCraftRecipe(it) },
                    onAddCraftedToLoadout = { characterViewModel.addCraftedItemToLoadout(it) },
                    onAddCraftedToInventory = { characterViewModel.addCraftedItemToInventory(it) },
                    onEquipItem = { characterViewModel.equipItemToCharacter(it) },
                    onUnequipItem = { characterViewModel.unequipItemFromCharacter(it) },
                    onDiscardItem = { characterViewModel.removeItemFromActiveCharacter(it) },
                    onIncreaseItem = { item, count -> characterViewModel.increaseStackCountForActiveCharacter(item, count) },
                    onDecreaseItem = { item, count -> characterViewModel.decreaseStackCountForActiveCharacter(item, count) },
                    onAddItem = {
                        navController.navigate(FalloutScreen.AddItemScreen.name)
                    },
                    onEditName = {
                        characterViewModel.onEditNameClicked(it)
                    },
                    onModifyCondition = { condition, amount ->
                        characterViewModel.onModifyConditionClicked(condition, amount)
                    },
                    onManageConditions = {
                        navController.navigate(FalloutScreen.ManageConditionsScreen.name)
                    }
                )
            }
            composable(route = FalloutScreen.AddItemScreen.name) {
                AcquireItemScreen(
                    items = itemViewModel.getAvailableItems(),
                    selectedTier = itemViewModel.filterTier,
                    onTierChanged = { itemViewModel.updateFilterTier(it) },
                    onAcquireItem = {
                        characterViewModel.addNewItemToActiveCharacter(it)
                        navController.popScreens()
                    }
                )
            }
            composable(route = FalloutScreen.ManageConditionsScreen.name) {
                ManageConditionsScreen(
                    conditionTemplates = conditionsViewModel.getManageableConditions(),
                    onAddCondition = {
                        characterViewModel.onAddConditionClicked(it)
                        navController.popScreens()
                    }
                )
            }
            composable(route = FalloutScreen.BonusSkillsScreen.name) {
                val uiState by characterViewModel.gainSkillsUiState.collectAsState()
                GainSkillsScreen(
                    uiState = uiState,
                    onIncreaseClicked = { characterViewModel.onIncreaseSkillClicked(it) },
                    onDecreaseClicked = { characterViewModel.onDecreaseSkillClicked(it) },
                    onFinalizeClicked = {
                        characterViewModel.onIncreaseSkillsFinalized()
                        if (uiState.milestone) {
                            navController.popScreens()
                        } else {
                            navController.popBackTo(FalloutScreen.CharacterList.name)
                        }
                    }
                )
            }
            composable(route = FalloutScreen.PerkSelectScreen.name) {
                PerkSelectScreen(
                    state = characterViewModel.activeCharacterState.value,
                    perks = characterViewModel.getAllPerks(),
                    onSelect = {
                        characterViewModel.onPerkSelected(it)
                        navController.popScreens()
                    }
                )
            }
            composable(route = FalloutScreen.LearnRecipeScreen.name) {
                LearnRecipeScreen(
                    state = characterViewModel.activeCharacterState.value,
                    recipes = characterViewModel.getAllRecipes(),
                    onSelect = {
                        characterViewModel.onRecipeSelected(it)
                        navController.popScreens()
                    }
                )
            }
            composable(route = FalloutScreen.Login.name) {
                val loginState = loginStateViewModel.loginState.collectAsState()
                val savedName = loginStateViewModel.savedUsername.collectAsState()
                val savedAddress = loginStateViewModel.savedServerAddress.collectAsState()
                val connectExpanded = loginStateViewModel.connectExpanded.collectAsState()
                val campaign = loginStateViewModel.campaignFlow.collectAsState()
                val campaignJoined = loginStateViewModel.campaignJoined.collectAsState()
                LoginScreen(
                    loggedIn = loginState.value,
                    characters = characterViewModel.characters,
                    initialName = savedName.value,
                    initialAddress = savedAddress.value,
                    connectExpanded = connectExpanded.value,
                    onConnectExpandedChange = { loginStateViewModel.setConnectExpanded(it) },
                    // Campaign id is empty until real data has been fetched ("Loading"/"ERROR").
                    campaignName = campaign.value.takeIf { it.id.isNotEmpty() }?.name,
                    campaignJoined = campaignJoined.value,
                    onLogin = { name, address ->
                        loginStateViewModel.login(name, address)
                    },
                    onJoinCampaign = { character ->
                        loginStateViewModel.joinCampaign(character)
                    },
                    // Fetch the latest remote state before showing it.
                    onActiveEncounterClicked = {
                        loginStateViewModel.getActiveEncounter()
                        navController.navigate(FalloutScreen.EncounterScreen.name)
                    },
                    onActiveLocationClicked = {
                        loginStateViewModel.getActiveLocation()
                        navController.navigate(FalloutScreen.LocationScreen.name)
                    }
                )
            }
            composable(route = FalloutScreen.EncounterScreen.name) {
                val encounterState by remoteEncounterViewModel.activeEncounterState.collectAsState()
                EncounterScreen(
                    state = encounterState,
                    readOnly = true
                )
            }
            composable(route = FalloutScreen.LocationScreen.name) {
                val locationState by remoteLocationViewModel.activeLocationState.collectAsState()
                LocationScreen(
                    state = locationState,
                    // The GM owns the location, so nothing here is editable - but a store in it can
                    // still be opened and bought from.
                    onOpenStore = { id ->
                        remoteLocationViewModel.onOpenStore(id)
                        navController.navigate(FalloutScreen.StoreScreen.name)
                    },
                    onOpenVehicle = { id ->
                        remoteLocationViewModel.onOpenVehicle(id)
                        navController.navigate(FalloutScreen.VehicleScreen.name)
                    },
                    readOnly = true
                )
            }
            composable(route = FalloutScreen.VehicleScreen.name) {
                val vehicleState by remoteLocationViewModel.activeVehicleState.collectAsState()
                val message by remoteLocationViewModel.vehicleMessage.collectAsState()
                val state = vehicleState
                // The GM can move or delete the vehicle, or move the party on, while this is open.
                if (state == null) {
                    Text("This vehicle is no longer here.")
                } else {
                    VehicleScreen(
                        state = state,
                        templates = itemViewModel.getAvailableItems(),
                        message = message,
                        onDismissMessage = { remoteLocationViewModel.onDismissVehicleMessage() },
                        onAddItem = { templateId, quantity ->
                            remoteLocationViewModel.onAddVehicleItem(templateId, quantity)
                        },
                        // Players can add cargo; removing it is the GM's call.
                        canAddItems = true,
                        canRemoveItems = false
                    )
                }
            }
            composable(route = FalloutScreen.StoreScreen.name) {
                val storeState by remoteLocationViewModel.activeStoreState.collectAsState()
                val buyers by remoteLocationViewModel.buyers.collectAsState()
                val message by remoteLocationViewModel.purchaseMessage.collectAsState()
                val state = storeState
                // The GM can delete the store or move the party on while this screen is open.
                if (state == null) {
                    Text("This store is no longer here.")
                } else {
                    StoreScreen(
                        state = state,
                        buyers = buyers,
                        message = message,
                        onDismissMessage = { remoteLocationViewModel.onDismissPurchaseMessage() },
                        onBuy = { entryIndex, _ -> remoteLocationViewModel.onBuy(entryIndex) },
                        canBuy = true
                    )
                }
            }
        }
    }
}