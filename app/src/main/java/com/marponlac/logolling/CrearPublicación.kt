package com.marponlac.logolling

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun CrearPublicacion(modifier: Modifier = Modifier) {

    Column(modifier = modifier.fillMaxSize().background(color = Color.Black)) {

        Row(modifier = Modifier.fillMaxWidth()
            .padding(10.dp),
            horizontalArrangement = Arrangement.spacedBy(
                20.dp,
                alignment = Alignment.End),
            verticalAlignment = Alignment.CenterVertically)
        {

            Text("Migel", color = Color.White, fontSize = (24.sp) )

            Image(

                painter = painterResource(R.drawable.suitman2_logolling_image_test),

                contentDescription = "Profile Image",
                modifier = Modifier
                    .size(90.dp)
                    .clip(RoundedCornerShape(100))

            )

        }



    }

}