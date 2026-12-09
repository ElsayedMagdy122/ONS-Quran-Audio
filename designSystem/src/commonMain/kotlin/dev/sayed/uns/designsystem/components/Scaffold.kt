package dev.sayed.uns.designsystem.components

import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import dev.sayed.uns.designsystem.theme.Theme
import dev.sayed.uns.designsystem.theme.UNSTheme
import uns.designsystem.generated.resources.Res
import uns.designsystem.generated.resources.ic_home_not_selected
import uns.designsystem.generated.resources.ic_home_selected
import uns.designsystem.generated.resources.ic_library_not_selected
import uns.designsystem.generated.resources.ic_library_selected
import uns.designsystem.generated.resources.ic_more_not_selected
import uns.designsystem.generated.resources.ic_more_selected
import uns.designsystem.generated.resources.ic_search_not_selected
import uns.designsystem.generated.resources.ic_search_selected


@Composable
fun Scaffold(
    modifier: Modifier = Modifier,
    backgroundColor: Color = Theme.color.surfaces.surface,
    statusBarColor: Color = backgroundColor,
    fullScreen: Boolean = false,
    topBar: @Composable () -> Unit = {},
    bottomBar: (@Composable () -> Unit)? = null,
    snackbar: @Composable () -> Unit = {},
    bottomSheet: @Composable () -> Unit = {},
    dialog: @Composable () -> Unit = {},
    isBottomBarVisible: Boolean = true,
    content: @Composable (PaddingValues) -> Unit,
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(if (fullScreen) backgroundColor else statusBarColor)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(backgroundColor)
                .let {
                    if (!fullScreen) {
                        it.statusBarsPadding()
                    } else {
                        it
                    }
                }
        ) {
            topBar()
            
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) {
                content(PaddingValues(0.dp))
            }

            if (bottomBar != null) {
                AnimatedVisibility(
                    visible = isBottomBarVisible,
                    enter = slideInVertically(animationSpec = tween(300)) { it },
                    exit = slideOutVertically(animationSpec = tween(300)) { it },
                ) {
                    Box(modifier = Modifier.navigationBarsPadding()) {
                        bottomBar()
                    }
                }
            }
        }

        // Snackbar
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(horizontal = 16.dp)
                .padding(bottom = if (isBottomBarVisible && bottomBar != null) 80.dp + 8.dp else 24.dp + 16.dp)
                .fillMaxWidth()
        ) {
            snackbar()
        }

        // Bottom Sheet
        Box(
            modifier = Modifier
                .fillMaxSize(),
            contentAlignment = Alignment.BottomCenter
        ) {
            bottomSheet()
        }

        // Dialog
        Box(
            modifier = Modifier
                .fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            dialog()
        }
    }
}

@Preview
@Composable
fun ScaffoldPreview() {
    UNSTheme {
        Scaffold(
            topBar = {
               AppBar(
                    onBackClick = {},
                    title ="UNS"
                )
            },
            bottomBar = {
                BottomNavigation {
                    BottomNavigationItem(
                        selected = true,
                        onClick = {},
                        unColoredIcon = Res.drawable.ic_home_not_selected,
                        coloredIcon = Res.drawable.ic_home_selected,
                        label = "Home"
                    )
                    BottomNavigationItem(
                        selected = false,
                        onClick = {},
                        unColoredIcon = Res.drawable.ic_search_not_selected,
                        coloredIcon = Res.drawable.ic_search_selected,
                        label = "Search"
                    )
                    BottomNavigationItem(
                        selected = false,
                        onClick = {},
                        unColoredIcon = Res.drawable.ic_library_not_selected,
                        coloredIcon = Res.drawable.ic_library_selected,
                        label = "Library"
                    )
                    BottomNavigationItem(
                        selected = false,
                        onClick = {},
                        unColoredIcon = Res.drawable.ic_more_not_selected,
                        coloredIcon = Res.drawable.ic_more_selected,
                        label = "More"
                    )
                }
            },
            snackbar = {
                Text("SnackBar Area")
            },
            content = {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text("Main Content Area")
                }
            }
        )
    }
}
