package com.erhodes.falloutapp

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.erhodes.falloutapp.presentation.CampaignViewModel
import com.erhodes.falloutapp.presentation.CharacterViewModel
import com.erhodes.falloutapp.presentation.ConditionsViewModel
import com.erhodes.falloutapp.presentation.EncounterViewModel
import com.erhodes.falloutapp.presentation.ItemViewModel
import com.erhodes.falloutapp.presentation.LocationViewModel
import com.erhodes.falloutapp.presentation.SettlementUiState
import com.erhodes.falloutapp.presentation.UserViewModel
import com.erhodes.falloutapp.ui.AddEnemyScreen
import com.erhodes.falloutapp.ui.CampaignManagementScreen
import com.erhodes.falloutapp.ui.EncounterListScreen
import com.erhodes.falloutapp.ui.EncounterScreen
import com.erhodes.falloutapp.ui.LocationListScreen
import com.erhodes.falloutapp.ui.LocationScreen
import com.erhodes.falloutapp.ui.ManageConditionsScreen
import com.erhodes.falloutapp.ui.SettlementScreen
import com.erhodes.falloutapp.ui.StoreScreen
import com.erhodes.falloutapp.ui.UserListScreen
import com.erhodes.falloutapp.ui.VehicleScreen
import falloutapp.composeapp.generated.resources.Res
import falloutapp.composeapp.generated.resources.add_enemy
import falloutapp.composeapp.generated.resources.back_button
import falloutapp.composeapp.generated.resources.campaign
import falloutapp.composeapp.generated.resources.encounter_list
import falloutapp.composeapp.generated.resources.encounters
import falloutapp.composeapp.generated.resources.location
import falloutapp.composeapp.generated.resources.locations
import falloutapp.composeapp.generated.resources.manage_conditions
import falloutapp.composeapp.generated.resources.store
import falloutapp.composeapp.generated.resources.user_list
import falloutapp.composeapp.generated.resources.vehicle
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

// For server only screens
enum class ServerScreen(val title: StringResource) {
    UserListScreen(title = Res.string.user_list),
    EncounterScreen(title = Res.string.encounters),
    AddEnemyScreen(title = Res.string.add_enemy),
    CampaignScreen(title = Res.string.campaign),
    EncounterListScreen(title = Res.string.encounter_list),
    LocationListScreen(title = Res.string.locations),
    LocationScreen(title = Res.string.location),
    StoreScreen(title = Res.string.store),
    VehicleScreen(title = Res.string.vehicle),
    ManageConditionsScreen(title = Res.string.manage_conditions)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ServerApp(
    userViewModel: UserViewModel = viewModel { UserViewModel() },
    characterViewModel: CharacterViewModel = viewModel { CharacterViewModel() },
    encounterViewModel: EncounterViewModel = viewModel { EncounterViewModel() },
    locationViewModel: LocationViewModel = viewModel { LocationViewModel() },
    campaignViewModel: CampaignViewModel = viewModel { CampaignViewModel() },
    itemViewModel: ItemViewModel = viewModel { ItemViewModel() },
    conditionsViewModel: ConditionsViewModel = viewModel { ConditionsViewModel() },
    navController: NavHostController = rememberNavController()
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Fallout Server") },
                navigationIcon = {
                    IconButton(onClick = { navController.navigateUp() }) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(Res.string.back_button)
                        )
                    }
                }
            )
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = ServerScreen.CampaignScreen.name,
            modifier = Modifier.fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(innerPadding)
        ) {
            composable(route = ServerScreen.UserListScreen.name) {
                val users by userViewModel.users.collectAsState()
                val groups by userViewModel.userCharacterGroups.collectAsState()
                UserListScreen(
                    users = users,
                    groups = groups,
                    onDeleteClicked = { characterViewModel.onDeleteCharacterClicked(it) }
                )
            }
            composable(route = ServerScreen.EncounterScreen.name) {
                val encounterState by encounterViewModel.activeEncounterState.collectAsState()
                EncounterScreen(
                    state = encounterState,
                    onAddEnemyClicked = {
                        navController.navigate(ServerScreen.AddEnemyScreen.name)
                    },
                    onTakeDamage = { index, amount -> encounterViewModel.onTakeDamage(index, amount) },
                    onHealDamage = { index, amount -> encounterViewModel.onHealDamage(index, amount) },
                    onRepair = { index, amount -> encounterViewModel.onRepairArmor(index, amount) },
                    onModifyFear = { index, amount -> encounterViewModel.onModifyFear(index, amount) },
                    onModifyCondition = { index, condition, amount ->
                        encounterViewModel.onModifyCondition(index, condition, amount)
                    },
                    onManageConditions = { index ->
                        encounterViewModel.onManageConditions(index)
                        navController.navigate(ServerScreen.ManageConditionsScreen.name)
                    },
                    onRemoveEnemy = { index -> encounterViewModel.onRemoveEnemy(index) },
                    onRenameEnemy = { index, newName -> encounterViewModel.onRenameEnemy(index, newName) },
                    onRenameEncounter = { newName -> encounterViewModel.onRenameEncounter(newName) },
                    onSaveClicked = { encounterViewModel.onSaveEncounter() },
                )
            }
            composable(route = ServerScreen.AddEnemyScreen.name) {
                AddEnemyScreen(
                    onEnemySelected = {
                        encounterViewModel.onAddEnemy(it)
                        navController.popBackStack()
                    }
                )
            }
            composable(route = ServerScreen.ManageConditionsScreen.name) {
                ManageConditionsScreen(
                    conditionTemplates = conditionsViewModel.getManageableConditions(),
                    onAddCondition = {
                        encounterViewModel.onAddCondition(it)
                        navController.popBackStack()
                    }
                )
            }
            composable(route = ServerScreen.CampaignScreen.name) {
                val campaignState by campaignViewModel.activeCampaignState.collectAsState()
                CampaignManagementScreen(
                    campaignState,
                    onEncountersClicked = { navController.navigate(ServerScreen.EncounterListScreen.name) },
                    onLocationsClicked = { navController.navigate(ServerScreen.LocationListScreen.name) }
                )
            }
            composable(route = ServerScreen.EncounterListScreen.name) {
                val encounters by encounterViewModel.savedEncounters.collectAsState()
                LaunchedEffect(Unit) { encounterViewModel.loadSavedEncounters() }
                EncounterListScreen(
                    encounters = encounters,
                    onSelect = { encounter ->
                        encounterViewModel.onSelectEncounter(encounter)
                        navController.navigate(ServerScreen.EncounterScreen.name)
                    },
                    onNewEncounter = {
                        encounterViewModel.onNewEncounter()
                        navController.navigate(ServerScreen.EncounterScreen.name)
                    }
                )
            }
            composable(route = ServerScreen.LocationListScreen.name) {
                val locations by locationViewModel.savedLocations.collectAsState()
                val currentLocationId by locationViewModel.currentLocationId.collectAsState()
                LaunchedEffect(Unit) { locationViewModel.loadSavedLocations() }
                LocationListScreen(
                    locations = locations,
                    currentLocationId = currentLocationId,
                    onSelect = { location ->
                        locationViewModel.onSelectLocation(location)
                        navController.navigate(ServerScreen.LocationScreen.name)
                    },
                    onSetCurrent = { location -> locationViewModel.onSetCurrentCampaignLocation(location) },
                    onNewLocation = {
                        locationViewModel.onNewLocation()
                        navController.navigate(ServerScreen.LocationScreen.name)
                    }
                )
            }
            composable(route = ServerScreen.LocationScreen.name) {
                val locationState by locationViewModel.activeLocationState.collectAsState()
                val moveDestinations by locationViewModel.moveDestinations.collectAsState()
                // The move dialog lists saved locations, so make sure they're loaded even if this
                // screen was reached without going through the location list.
                LaunchedEffect(Unit) { locationViewModel.loadSavedLocations() }
                val onMoveFeature = { featureId: String, locationId: String ->
                    locationViewModel.onMoveFeature(featureId, locationId)
                }
                val onOpenVehicle = { id: String ->
                    locationViewModel.onOpenVehicle(id)
                    navController.navigate(ServerScreen.VehicleScreen.name)
                }
                val state = locationState
                if (state is SettlementUiState) {
                    SettlementScreen(
                        state = state,
                        onEditLocation = { name, description ->
                            locationViewModel.onEditLocation(name, description)
                        },
                        onAddFeature = { type, name, description ->
                            locationViewModel.onAddFeature(type, name, description)
                        },
                        onRemoveFeature = { id -> locationViewModel.onRemoveFeature(id) },
                        onOpenStore = { id ->
                            locationViewModel.onOpenStore(id)
                            navController.navigate(ServerScreen.StoreScreen.name)
                        },
                        onOpenVehicle = onOpenVehicle,
                        moveDestinations = moveDestinations,
                        onMoveFeature = onMoveFeature
                    )
                } else {
                    LocationScreen(
                        state = state,
                        onEditLocation = { name, description ->
                            locationViewModel.onEditLocation(name, description)
                        },
                        onAddFeature = { type, name, description ->
                            locationViewModel.onAddFeature(type, name, description)
                        },
                        onRemoveFeature = { id -> locationViewModel.onRemoveFeature(id) },
                        onOpenStore = { id ->
                            locationViewModel.onOpenStore(id)
                            navController.navigate(ServerScreen.StoreScreen.name)
                        },
                        onOpenVehicle = onOpenVehicle,
                        moveDestinations = moveDestinations,
                        onMoveFeature = onMoveFeature
                    )
                }
            }
            composable(route = ServerScreen.StoreScreen.name) {
                val storeState by locationViewModel.activeStoreState.collectAsState()
                val buyers by locationViewModel.buyers.collectAsState()
                val message by locationViewModel.purchaseMessage.collectAsState()
                val state = storeState
                // The store can go away under the back stack - deleted from the location screen, or
                // a different location selected - so this route has to cope with nothing to show.
                if (state == null) {
                    Text("No store selected.")
                } else {
                    StoreScreen(
                        state = state,
                        buyers = buyers,
                        templates = itemViewModel.getAvailableItems(),
                        message = message,
                        onDismissMessage = { locationViewModel.onDismissPurchaseMessage() },
                        onBuy = { entryIndex, buyerIndex ->
                            locationViewModel.onBuy(entryIndex, buyerIndex)
                        },
                        onAddStock = { templateId, quantity, price ->
                            locationViewModel.onAddStock(templateId, quantity, price)
                        },
                        onAddDefaults = { locationViewModel.onAddDefaultStock() },
                        onSortStock = { locationViewModel.onSortStock() },
                        onEditStock = { entryIndex, quantity, price ->
                            locationViewModel.onEditStock(entryIndex, quantity, price)
                        },
                        onRemoveStock = { entryIndex ->
                            locationViewModel.onRemoveStock(entryIndex)
                        },
                        canBuy = true,
                        canEditStock = true
                    )
                }
            }
            composable(route = ServerScreen.VehicleScreen.name) {
                val vehicleState by locationViewModel.activeVehicleState.collectAsState()
                val message by locationViewModel.vehicleMessage.collectAsState()
                val state = vehicleState
                // Like a store, the vehicle can go away under the back stack - moved, deleted, or a
                // different location selected.
                if (state == null) {
                    Text("No vehicle selected.")
                } else {
                    VehicleScreen(
                        state = state,
                        templates = itemViewModel.getAvailableItems(),
                        message = message,
                        onDismissMessage = { locationViewModel.onDismissVehicleMessage() },
                        onAddItem = { templateId, quantity ->
                            locationViewModel.onAddVehicleItem(templateId, quantity)
                        },
                        onRemoveItem = { index -> locationViewModel.onRemoveVehicleItem(index) },
                        canAddItems = true,
                        canRemoveItems = true
                    )
                }
            }
        }
    }
}
