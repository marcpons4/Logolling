package com.marponlac.logolling

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.ui.text.font.FontWeight


@Composable
fun CrearPublicacion(modifier: Modifier = Modifier) {

    var serviceName by rememberSaveable{mutableStateOf("Servicio a prestar")}

    //Necesita Optener Categorias
    val posibleCategories = arrayOf("Albañileria","Enseñanza","Mecanica")

    //Necesita Optener Ciudad de Perfil
    val ciudad = ("Valencia")

    var categoris = rememberSaveable{ mutableStateListOf(*Array(3) {"Categoria"}) }

    var expanderCategories = rememberSaveable{ mutableStateListOf(*Array(categoris.size) {false}) }

    var cuadradosTabla = rememberSaveable{ mutableStateListOf(*Array(15) {"1"}) }


    Column(modifier = modifier.fillMaxSize()
        .background(color = Color.Black)
        .padding(horizontal = 30.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {

        Row(modifier = Modifier.fillMaxWidth()
            .padding(10.dp),
            horizontalArrangement = Arrangement.spacedBy(
                20.dp,
                alignment = Alignment.End),
            verticalAlignment = Alignment.CenterVertically)
        {

            Text("Miguel", color = Color.White, fontSize = (24.sp) )

            Image(

                painter = painterResource(R.drawable.suitman2_logolling_image_test),

                contentDescription = "Profile Image",
                modifier = Modifier
                    .size(90.dp)
                    .clip(RoundedCornerShape(100))

            )

        }

        MiTextFieldBackgrowndLess(serviceName,
            label = "Servicio a prestar",
            30) {serviceName = it}

        Row(modifier = Modifier
            .fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp, alignment = Alignment.Start)) {

            for (i in categoris.indices) {
                Button(
                    onClick = { expanderCategories[i] = true },
                    shape = RoundedCornerShape(25),
                    colors = ButtonDefaults.buttonColors(Color(0xffAF5EAC))) {
                    Text(categoris[i])
                    MyDropDownMenu(
                        expander = expanderCategories[i],
                        posibleCategories = posibleCategories,
                        onUserChangeBoolean = { expanderCategories[i] = it },
                        onUserChangeString = { categoris[i] = it }

                    )
                }
            }

        }

        Row(modifier = Modifier
            .fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp, alignment = Alignment.Start)) {

            Text(ciudad, color = Color.White,
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color(0xffAF5EAC))
                    .padding(horizontal = 20.dp, vertical = 9.dp)
                    )

        }

        Box(modifier = Modifier
            .width(320.dp)
            .height(160.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(Color.LightGray)) {


            Icon(imageVector = Icons.Default.AddPhotoAlternate,
                contentDescription = "",
                modifier = Modifier
                    .align(Alignment.Center)
                    .size(80.dp)
            )

        }

        Text("Descripción:",
            color = Color.White,
            fontSize = 25.sp,
            modifier = Modifier.fillMaxWidth()

        )

        Text("Lorem ipsum dolor sit amet consectetur adipiscing elit. Sit amet consectetur adipiscing elit quisque faucibus ex. Adipiscing elit quisque faucibus ex sapien vitae pellentesque.",
            color = Color.White)
        /*
        Column() {
            Row(modifier = Modifier.fillMaxWidth()) {

                Box(modifier = Modifier.fillMaxWidth().weight(2f)) {Text("")}
                Box(modifier = Modifier.fillMaxWidth().weight(1f)) {Text("L")}
                Box(modifier = Modifier.fillMaxWidth().weight(1f)) {Text("M")}
                Box(modifier = Modifier.fillMaxWidth().weight(1f)) {Text("X")}
                Box(modifier = Modifier.fillMaxWidth().weight(1f)) {Text("J")}
                Box(modifier = Modifier.fillMaxWidth().weight(1f)) {Text("V")}

            }
            Row(modifier = Modifier.fillMaxWidth()) {

                Column () {

                    Box(modifier = Modifier.fillMaxWidth().weight(2f)) { Text("8:00-13:00") }
                    Box(modifier = Modifier.fillMaxWidth().weight(2f)) { Text("13:00-18:00") }
                    Box(modifier = Modifier.fillMaxWidth().weight(2f)) { Text("18:00-23:00") }

                    FlowRow(maxItemsInEachRow = 5, maxLines = 3) {



                    }

                }


            }

        }
        */

    }

}

@Composable
fun MiTextField(nombre:String,label: String, onUserChange:(String) -> Unit) {
    TextField(
        value = nombre,
        label = { Text(label) },
        onValueChange = {onUserChange(it)},
        modifier = Modifier)
}

@Composable
fun MiTextFieldBackgrowndLess(nombre:String, label: String, scale: Int = 20, onUserChange:(String) -> Unit) {
    TextField(
        value = nombre,
        label = { Text(label) },
        textStyle = TextStyle(fontSize = scale.sp),
        onValueChange = { onUserChange(it) },
        modifier = Modifier,
        colors = TextFieldDefaults.colors(
            focusedContainerColor = Color.Transparent,
            unfocusedContainerColor = Color.Transparent,
            focusedTextColor = Color.White,
            unfocusedTextColor = Color.White
        )
    )
}



@Composable
fun MiTextFieldSigleLine(nombre:String,label: String, onUserChange:(String) -> Unit) {
    TextField(
        value = nombre,
        label = { Text(label) },
        onValueChange = { onUserChange(it) },
        singleLine = true,
        modifier = Modifier.fillMaxWidth()
    )

}

@Composable
fun MyDropDownMenu(expander: Boolean, posibleCategories: Array<String>, onUserChangeBoolean:(Boolean) -> Unit, onUserChangeString:(String) -> Unit) {

    DropdownMenu(
        expanded = expander,
        onDismissRequest = {onUserChangeBoolean(false)}
    ) {
        for (i in posibleCategories) {

            DropdownMenuItem(
                text = {Text(i)},
                onClick = {onUserChangeString(i)}
            )

        }
    }

}
/*
@Composable
fun botonTabla(cuadrado:Int, onValueChange:(Int)-> Unit) {

    Button(onClick = {if (cuadrado <= 3) onValueChange(cuadrado+1)  else onValueChange(1)},
        modifier = Modifier.fillMaxSize()
            .background(when (cuadrado) {

                1 -> Color.Red
                2 -> Color.Yellow
                else -> Color.Green

            }
            )
        ) { }

}

*/