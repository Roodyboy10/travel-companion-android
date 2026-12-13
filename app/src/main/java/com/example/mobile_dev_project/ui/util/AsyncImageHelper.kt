package com.example.mobile_dev_project.ui.util

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil3.ImageLoader
import coil3.compose.AsyncImage
import com.example.mobile_dev_project.R

@Composable
fun AsyncImageHelper(model: Any?, contentDescStrId: Int, imageLoader: ImageLoader, modifier: Modifier = Modifier, height: Dp = 180.dp) {
    var failed by remember(model) { mutableStateOf(false) }
    Column(modifier) {
        AsyncImage(
            model = model,
            imageLoader = imageLoader,
            contentDescription = stringResource(contentDescStrId),
            placeholder = painterResource(R.drawable.drawing_box),
            error = painterResource(R.drawable.drawing_box),
            fallback = painterResource(R.drawable.drawing_box),
            onError = { failed = true
                android.util.Log.d("IMG", "model=$model error=${it.result.throwable}")}, onSuccess = { failed = false },
            contentScale = ContentScale.Fit,
            modifier = Modifier.fillMaxWidth().height(height),
        )
        if (failed || model == null) Text(stringResource(R.string.image_unavailable), style = MaterialTheme.typography.labelSmall,
            modifier = Modifier.padding(8.dp))
    }
}
