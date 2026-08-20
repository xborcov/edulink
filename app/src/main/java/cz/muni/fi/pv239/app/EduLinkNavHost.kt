package cz.muni.fi.pv239.app

import android.net.Uri
import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ExitToApp
import androidx.compose.material.icons.automirrored.outlined.HelpOutline
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.PersonOutline
import androidx.compose.material.icons.outlined.School
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.IntOffset
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import androidx.navigation.navOptions
import com.google.firebase.auth.FirebaseAuth
import cz.muni.fi.pv239.R
import cz.muni.fi.pv239.features.authentication.presentation.login.LoginScreen
import cz.muni.fi.pv239.features.authentication.presentation.register.RegisterScreen
import cz.muni.fi.pv239.features.home.presentation.HomeScreen
import cz.muni.fi.pv239.features.materials.presentation.CreateMaterialScreen
import cz.muni.fi.pv239.features.materials.presentation.MaterialPreviewScreen
import cz.muni.fi.pv239.features.materials.presentation.MaterialsScreen
import cz.muni.fi.pv239.features.profile.presentation.ProfileScreen
import cz.muni.fi.pv239.features.quizzes.presentation.screens.CreateQuizScreen
import cz.muni.fi.pv239.features.quizzes.presentation.screens.QuizScreen
import cz.muni.fi.pv239.features.quizzes.presentation.screens.QuizzesScreen
import cz.muni.fi.pv239.features.tutoring.presentation.TutoringScreen
import cz.muni.fi.pv239.features.tutoring.presentation.CreateTutoringScreen
import cz.muni.fi.pv239.features.tutoring.presentation.viewmodel.TutoringViewModel
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import cz.muni.fi.pv239.features.tutoring.data.model.TutoringPostType
import cz.muni.fi.pv239.ui.components.EduLinkNavigationMenu
import cz.muni.fi.pv239.ui.components.EduLinkNavigationMenuItem
import cz.muni.fi.pv239.ui.components.LocalEduLinkLogoClick
import cz.muni.fi.pv239.ui.components.LocalEduLinkProfileClick

private object AppDestination {
    enum class TopLevelSection {
        HOME,
        MATERIALS,
        TUTORING,
        QUIZZES,
        PROFILE,
        LOGIN
    }

    const val homeRoute = "home"
    const val loginRoute = "login"
    const val registerRoute = "register"

    const val listRoute = "materials"
    const val previewArgument = "materialId"
    const val createMaterialRoute = "materials/create"
    const val editMaterialRoute = "materials/edit"
    const val editMaterialRoutePattern = "$editMaterialRoute/{$previewArgument}"
    const val tutoringRoute = "tutoring"
    const val createTutoringOfferRoute = "tutoring/create-offer"
    const val createTutoringRequestRoute = "tutoring/create-request"
    const val updateTutoringPostRoute = "tutoring/update"
    const val tutoringPostArgument = "postId"
    const val updateTutoringPostRoutePattern = "$updateTutoringPostRoute/{$tutoringPostArgument}"

    const val quizzesRoute = "quizzes"
    const val createQuizRoute = "quizzes/create"
    const val quizArgument = "quizId"
    const val createQuizRoutePattern = "$createQuizRoute?$quizArgument={$quizArgument}"

    fun createQuizRoute(quizId: String? = null): String =
        if (quizId != null) "$createQuizRoute?$quizArgument=${Uri.encode(quizId)}" else createQuizRoute

    const val quizRoute = "quizzes/{$quizArgument}"
    const val profileRoute = "profile"
    const val previewRoute = "materials/preview/{$previewArgument}"

    fun previewRoute(materialId: String): String =
        "materials/preview/${Uri.encode(materialId)}"

    fun editMaterialRoute(materialId: String): String =
        "$editMaterialRoute/${Uri.encode(materialId)}"

    fun updateTutoringPostRoute(postId: String): String =
        "$updateTutoringPostRoute/${Uri.encode(postId)}"

    fun quizRoute(quizId: String): String =
        "quizzes/${Uri.encode(quizId)}"

    fun topLevelSectionFor(route: String?): TopLevelSection? = when (route) {
        homeRoute -> TopLevelSection.HOME

        listRoute,
        createMaterialRoute,
        editMaterialRoutePattern,
        previewRoute -> TopLevelSection.MATERIALS

        tutoringRoute,
        createTutoringOfferRoute,
        createTutoringRequestRoute,
        updateTutoringPostRoute -> TopLevelSection.TUTORING

        quizzesRoute,
        createQuizRoute,
        quizRoute -> TopLevelSection.QUIZZES

        profileRoute -> TopLevelSection.PROFILE
        loginRoute,
        registerRoute -> TopLevelSection.LOGIN
        else -> null
    }
}

@Composable
fun EduLinkNavHost(
    contentPadding: PaddingValues,
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController()
) {
    val currentBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = currentBackStackEntry?.destination?.route
    val currentSection = AppDestination.topLevelSectionFor(currentRoute)
    var isMenuVisible by remember { mutableStateOf(false) }

    val auth = FirebaseAuth.getInstance()
    val currentUser by produceState(initialValue = auth.currentUser, auth) {
        val listener = FirebaseAuth.AuthStateListener { value = it.currentUser }
        auth.addAuthStateListener(listener)
        awaitDispose { auth.removeAuthStateListener(listener) }
    }
    val startDestination = AppDestination.homeRoute

    val menuHomeLabel = stringResource(R.string.menu_home)
    val menuMaterialsLabel = stringResource(R.string.menu_materials)
    val menuTutoringLabel = stringResource(R.string.menu_tutoring)
    val menuQuizzesLabel = stringResource(R.string.menu_quizzes)
    val menuProfileLabel = stringResource(R.string.menu_profile)
    val menuLoginLabel = stringResource(R.string.menu_login)
    val menuLogoutLabel = stringResource(R.string.menu_logout)

    val navigationItems = remember(currentSection, currentUser) {
        listOf(
            EduLinkNavigationMenuItem(
                label = menuHomeLabel,
                icon = Icons.Outlined.Home,
                isSelected = currentSection == AppDestination.TopLevelSection.HOME,
                onClick = {
                    isMenuVisible = false
                    navController.navigateToTopLevel(AppDestination.homeRoute)
                }
            ),
            EduLinkNavigationMenuItem(
                label = menuMaterialsLabel,
                icon = Icons.Outlined.Description,
                isSelected = currentSection == AppDestination.TopLevelSection.MATERIALS,
                onClick = {
                    isMenuVisible = false
                    navController.navigateToTopLevel(AppDestination.listRoute)
                }
            ),
            EduLinkNavigationMenuItem(
                label = menuTutoringLabel,
                icon = Icons.Outlined.School,
                isSelected = currentSection == AppDestination.TopLevelSection.TUTORING,
                onClick = {
                    isMenuVisible = false
                    navController.navigateToTopLevel(AppDestination.tutoringRoute)
                }
            ),
            EduLinkNavigationMenuItem(
                label = menuQuizzesLabel,
                icon = Icons.AutoMirrored.Outlined.HelpOutline,
                isSelected = currentSection == AppDestination.TopLevelSection.QUIZZES,
                onClick = {
                    isMenuVisible = false
                    navController.navigateToTopLevel(AppDestination.quizzesRoute)
                }
            ),
            if (currentUser != null) {
                EduLinkNavigationMenuItem(
                    label = menuProfileLabel,
                    icon = Icons.Outlined.PersonOutline,
                    isSelected = currentSection == AppDestination.TopLevelSection.PROFILE,
                    onClick = {
                        isMenuVisible = false
                        navController.navigateToTopLevel(AppDestination.profileRoute)
                    }
                )
            } else {
                EduLinkNavigationMenuItem(
                    label = menuLoginLabel,
                    icon = Icons.Outlined.PersonOutline,
                    isSelected = currentSection == AppDestination.TopLevelSection.LOGIN,
                    onClick = {
                        isMenuVisible = false
                        navController.navigateToTopLevel(AppDestination.loginRoute)
                    }
                )
            }
        )
    }

    val logoutItem = remember(currentUser) {
        if (currentUser != null) {
            EduLinkNavigationMenuItem(
                label = menuLogoutLabel,
                icon = Icons.AutoMirrored.Outlined.ExitToApp,
                onClick = {
                    isMenuVisible = false
                    auth.signOut()
                    navController.navigate(AppDestination.homeRoute) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        } else {
            null
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        CompositionLocalProvider(
            LocalEduLinkLogoClick provides {
                navController.navigateToTopLevel(AppDestination.homeRoute)
            },
            LocalEduLinkProfileClick provides {
                navController.navigateToTopLevel(
                    if (currentUser != null) {
                        AppDestination.profileRoute
                    } else {
                        AppDestination.loginRoute
                    }
                )
            }
        ) {
            NavHost(
                navController = navController,
                startDestination = startDestination,
                modifier = Modifier.matchParentSize(),
                enterTransition = {
                    slideIntoContainer(
                        towards = AnimatedContentTransitionScope.SlideDirection.Left,
                        animationSpec = appScreenTransitionSpec()
                    )
                },
                exitTransition = {
                    slideOutOfContainer(
                        towards = AnimatedContentTransitionScope.SlideDirection.Left,
                        animationSpec = appScreenTransitionSpec()
                    )
                },
                popEnterTransition = {
                    slideIntoContainer(
                        towards = AnimatedContentTransitionScope.SlideDirection.Right,
                        animationSpec = appScreenTransitionSpec()
                    )
                },
                popExitTransition = {
                    slideOutOfContainer(
                        towards = AnimatedContentTransitionScope.SlideDirection.Right,
                        animationSpec = appScreenTransitionSpec()
                    )
                }
            ) {
                appGraph(
                    navController = navController,
                    contentPadding = contentPadding,
                    onMenuClick = { isMenuVisible = true }
                )
            }
        }

        EduLinkNavigationMenu(
            isVisible = isMenuVisible,
            items = navigationItems,
            onDismiss = { isMenuVisible = false },
            logoutItem = logoutItem
        )
    }
}

private fun appScreenTransitionSpec() = tween<IntOffset>(
    durationMillis = 120,
    easing = FastOutSlowInEasing
)

private fun NavGraphBuilder.appGraph(
    navController: NavHostController,
    contentPadding: PaddingValues,
    onMenuClick: () -> Unit
) {
    composable(route = AppDestination.loginRoute) {
        LoginScreen(
            contentPadding = contentPadding,
            onLoginSuccess = {
                navController.navigate(AppDestination.homeRoute) {
                    popUpTo(AppDestination.loginRoute) { inclusive = true }
                }
            },
            onNavigateToRegister = {
                navController.navigate(AppDestination.registerRoute)
            },
            onMenuClick = onMenuClick
        )
    }

    composable(route = AppDestination.registerRoute) {
        RegisterScreen(
            contentPadding = contentPadding,
            onRegisterSuccess = {
                navController.navigate(AppDestination.homeRoute)
            },
            onNavigateToLogin = {
                navController.navigate(AppDestination.loginRoute)
            },
            onMenuClick = onMenuClick
        )
    }

    composable(route = AppDestination.homeRoute) {
        val auth = remember { FirebaseAuth.getInstance() }
        val currentUser by produceState(initialValue = auth.currentUser, auth) {
            val listener = FirebaseAuth.AuthStateListener { value = it.currentUser }
            auth.addAuthStateListener(listener)
            awaitDispose { auth.removeAuthStateListener(listener) }
        }
        HomeScreen(
            contentPadding = contentPadding,
            onTutoringClick = {
                navController.navigateToTopLevel(AppDestination.tutoringRoute)
            },
            onMaterialsClick = {
                navController.navigateToTopLevel(AppDestination.listRoute)
            },
            onQuizzesClick = {
                navController.navigateToTopLevel(AppDestination.quizzesRoute)
            },
            onRegisterClick = {
                navController.navigate(AppDestination.registerRoute)
            },
            showRegisterCta = currentUser == null,
            onMenuClick = onMenuClick
        )
    }

    composable(route = AppDestination.listRoute) {
        MaterialsScreen(
            contentPadding = contentPadding,
            onMenuClick = onMenuClick,
            onUploadMaterial = {
                navController.navigate(AppDestination.createMaterialRoute)
            },
            onPreviewMaterial = { materialId ->
                navController.navigate(AppDestination.previewRoute(materialId))
            }
        )
    }

    composable(route = AppDestination.createMaterialRoute) {
        CreateMaterialScreen(
            contentPadding = contentPadding,
            onBackClick = navController::popBackStack,
            onBackToMaterials = {
                navController.navigate(AppDestination.listRoute) {
                    popUpTo(AppDestination.listRoute) { inclusive = true }
                    launchSingleTop = true
                }
            },
            onViewMaterial = { materialId ->
                navController.navigate(AppDestination.listRoute) {
                    popUpTo(AppDestination.listRoute) { inclusive = true }
                    launchSingleTop = true
                }
                navController.navigate(AppDestination.previewRoute(materialId))
            },
            onMenuClick = onMenuClick
        )
    }

    composable(
        route = AppDestination.editMaterialRoutePattern,
        arguments = listOf(
            navArgument(AppDestination.previewArgument) {
                type = NavType.StringType
            }
        )
    ) { backStackEntry ->
        val materialId = backStackEntry.arguments?.getString(AppDestination.previewArgument).orEmpty()

        CreateMaterialScreen(
            contentPadding = contentPadding,
            onBackClick = navController::popBackStack,
            onBackToMaterials = {
                navController.navigate(AppDestination.listRoute) {
                    popUpTo(AppDestination.listRoute) { inclusive = true }
                    launchSingleTop = true
                }
            },
            onViewMaterial = { updatedMaterialId ->
                navController.navigate(AppDestination.previewRoute(updatedMaterialId)) {
                    popUpTo(AppDestination.editMaterialRoute(materialId)) { inclusive = true }
                    launchSingleTop = true
                }
            },
            onMenuClick = onMenuClick
        )
    }

    composable(
        route = AppDestination.previewRoute,
        arguments = listOf(
            navArgument(AppDestination.previewArgument) {
                type = NavType.StringType
            }
        )
    ) { backStackEntry ->
        val materialId = backStackEntry.arguments?.getString(AppDestination.previewArgument).orEmpty()

        MaterialPreviewScreen(
            materialId = materialId,
            contentPadding = contentPadding,
            onBackClick = navController::popBackStack,
            onEditClick = {
                navController.navigate(AppDestination.editMaterialRoute(materialId))
            },
            onMenuClick = onMenuClick
        )
    }

    composable(route = AppDestination.tutoringRoute) {
        TutoringScreen(
            contentPadding = contentPadding,
            onMenuClick = onMenuClick,
            onCreateOfferClick = { navController.navigate(AppDestination.createTutoringOfferRoute) },
            onCreateRequestClick = { navController.navigate(AppDestination.createTutoringRequestRoute) },
            onNavigateToLogin = { navController.navigate(AppDestination.loginRoute) },
            onEditPostClick = { postId -> navController.navigate(AppDestination.updateTutoringPostRoute(postId)) },
        )
    }

    composable(route = AppDestination.createTutoringOfferRoute) {
        CreateTutoringScreen(
            contentPadding = contentPadding,
            onBackClick = navController::popBackStack,
            onSuccess = navController::popBackStack,
            onMenuClick = onMenuClick,
            type = TutoringPostType.OFFER
        )
    }

    composable(route = AppDestination.createTutoringRequestRoute) {
        CreateTutoringScreen(
            contentPadding = contentPadding,
            onBackClick = navController::popBackStack,
            onSuccess = navController::popBackStack,
            onMenuClick = onMenuClick,
            type = TutoringPostType.REQUEST
        )
    }

    composable(
        route = AppDestination.updateTutoringPostRoutePattern,
        arguments = listOf(
            navArgument(AppDestination.tutoringPostArgument) {
                type = NavType.StringType
            }
        )
    ) { backStackEntry ->
        val postId = backStackEntry.arguments?.getString(AppDestination.tutoringPostArgument)
        val viewModel: TutoringViewModel = hiltViewModel()

        LaunchedEffect(postId) {
            viewModel.selectPostForEdit(postId)
        }

        CreateTutoringScreen(
            contentPadding = contentPadding,
            onBackClick = {
                viewModel.clearCurrentPost()
                navController.popBackStack()
            },
            onSuccess = {
                viewModel.clearCurrentPost()
                navController.popBackStack()
            },
            onMenuClick = onMenuClick,
            viewModel = viewModel
        )
    }

    composable(route = AppDestination.quizzesRoute) {
        QuizzesScreen(
            contentPadding = contentPadding,
            onMenuClick = onMenuClick,
            onStartQuiz = { quizId ->
                navController.navigate(AppDestination.quizRoute(quizId))
            },
            onCreateQuiz = { quizId ->
                navController.navigate(AppDestination.createQuizRoute(quizId))
            }
        )
    }

    composable(
        route = AppDestination.createQuizRoutePattern,
        arguments = listOf(
            navArgument(AppDestination.quizArgument) { nullable = true }
        )
    ) {
        CreateQuizScreen(
            contentPadding = contentPadding,
            onBackClick = navController::popBackStack,
            onQuizSaved = navController::popBackStack,
            onMenuClick = onMenuClick
        )
    }

    composable(
        route = AppDestination.quizRoute,
        arguments = listOf(
            navArgument(AppDestination.quizArgument) {
                type = NavType.StringType
            }
        )
    ) { backStackEntry ->
        val quizId = backStackEntry.arguments?.getString(AppDestination.quizArgument) ?: ""
        QuizScreen(
            quizId = quizId,
            contentPadding = contentPadding,
            onBackClick = navController::popBackStack,
            onMenuClick = onMenuClick
        )
    }

    composable(route = AppDestination.profileRoute) {
        ProfileScreen(
            contentPadding = contentPadding,
            onMenuClick = onMenuClick,
            onStartQuiz = { quizId ->
                navController.navigate(AppDestination.quizRoute(quizId))
            },
            onEditQuiz = { quizId ->
                navController.navigate(AppDestination.createQuizRoute(quizId))
            },
            onPreviewMaterial = { materialId ->
                navController.navigate(AppDestination.previewRoute(materialId))
            },
            onEditMaterial = { materialId ->
                navController.navigate(AppDestination.editMaterialRoute(materialId))
            }
        )
    }
}

private fun NavHostController.navigateToTopLevel(route: String) {
    navigate(
        route = route,
        navOptions {
            launchSingleTop = true
            restoreState = true
            popUpTo(graph.startDestinationId) {
                saveState = true
            }
        }
    )
}
