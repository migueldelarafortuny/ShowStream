package es.lasalle.showstream.ui.splash

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import es.lasalle.showstream.R
import es.lasalle.showstream.ui.components.TestTags
import es.lasalle.showstream.ui.theme.BrandRed
import es.lasalle.showstream.ui.theme.Ink
import es.lasalle.showstream.ui.theme.OnInk
import es.lasalle.showstream.ui.theme.OnInkMuted
import es.lasalle.showstream.ui.theme.ShowStreamTheme

@Composable
fun SplashRoute(
    onGoToLogin: () -> Unit,
    onGoToShows: () -> Unit,
    viewModel: SplashViewModel = viewModel(factory = SplashViewModel.Factory),
) {
    LaunchedEffect(viewModel.effect) {
        viewModel.effect.collect { effect ->
            when (effect) {
                SplashEffect.GoToLogin -> onGoToLogin()
                SplashEffect.GoToShows -> onGoToShows()
            }
        }
    }
    SplashScreen()
}

@Composable
fun SplashScreen(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Ink)
            .testTag(TestTags.SPLASH),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Image(
            painter = painterResource(R.drawable.ic_logo),
            contentDescription = stringResource(R.string.logo_description),
            modifier = Modifier.size(width = 160.dp, height = 144.dp),
        )
        Text(
            text = stringResource(R.string.app_name),
            color = OnInk,
            fontSize = 40.sp,
            fontWeight = FontWeight.Black,
            modifier = Modifier.padding(top = 24.dp),
        )
        Text(
            text = stringResource(R.string.app_tagline),
            color = OnInkMuted,
            fontSize = 16.sp,
            modifier = Modifier.padding(top = 8.dp),
        )
        // Barra decorativa de marca (sin semántica: no aporta información)
        Box(
            modifier = Modifier
                .padding(top = 20.dp)
                .size(width = 48.dp, height = 4.dp)
                .background(BrandRed, RoundedCornerShape(2.dp)),
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun SplashPreview() {
    ShowStreamTheme { SplashScreen() }
}
