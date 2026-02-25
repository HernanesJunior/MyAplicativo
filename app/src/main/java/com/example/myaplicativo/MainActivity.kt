package com.example.myaplicativo

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField // IMPORT QUE FALTAVA
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myaplicativo.ui.theme.MyAplicativoTheme

// --- MODELOS ---
enum class Categoria(val nome: String, val cor: Color) {
    GERAL("Geral", Color(0xFF95A5A6)),
    FRUTAS("Frutas", Color(0xFFFAB1A0)),
    LIMPEZA("Limpeza", Color(0xFF74B9FF)),
    CARNES("Carnes", Color(0xFFFF7675)),
    PADARIA("Padaria", Color(0xFFFFEAA7))
}

data class ItemCompra(
    val id: Int,
    val nome: String,
    val categoria: Categoria = Categoria.GERAL,
    var isPegue: Boolean = false,
    var preco: String = ""
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyAplicativoTheme {
                MainScreen()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen() {
    var tabIndex by remember { mutableIntStateOf(0) }
    val tabs = listOf("Minha Lista", "Sugestões")

    // AZUL CLARO E DELICADO
    val azulDelicado = Color(0xFFD6EAF8)
    val azulTexto = Color(0xFF2E86C1)

    val listaItens = remember { mutableStateListOf<ItemCompra>() }
    var contadorId by remember { mutableIntStateOf(0) }

    // Cálculo do total - Convertendo a String para número com segurança
    val totalGeral = listaItens.sumOf { it.preco.replace(",", ".").toDoubleOrNull() ?: 0.0 }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = Color(0xFFF7F9FB),
        topBar = {
            Column {
                CenterAlignedTopAppBar(
                    title = { Text("NAF LIST", fontWeight = FontWeight.ExtraBold, color = azulTexto) },
                    colors = TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor = azulDelicado)
                )
                TabRow(
                    selectedTabIndex = tabIndex,
                    containerColor = azulDelicado,
                    contentColor = azulTexto,
                    indicator = { tabPositions ->
                        TabRowDefaults.SecondaryIndicator(
                            Modifier.tabIndicatorOffset(tabPositions[tabIndex]),
                            color = azulTexto
                        )
                    }
                ) {
                    tabs.forEachIndexed { index, title ->
                        Tab(
                            selected = tabIndex == index,
                            onClick = { tabIndex = index },
                            text = { Text(title, fontSize = 15.sp, fontWeight = FontWeight.Bold) }
                        )
                    }
                }
            }
        },
        bottomBar = {
            Surface(
                tonalElevation = 8.dp,
                shadowElevation = 8.dp,
                color = Color.White
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(20.dp).navigationBarsPadding(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("TOTAL:", fontWeight = FontWeight.Bold, color = Color.Gray)
                    Text("R$ ${"%.2f".format(totalGeral)}", fontSize = 24.sp, fontWeight = FontWeight.Black, color = azulTexto)
                }
            }
        }
    ) { innerPadding ->
        Box(modifier = Modifier.padding(innerPadding)) {
            when (tabIndex) {
                0 -> AbaLista(listaItens, { contadorId++ }, azulTexto)
                1 -> AbaSugestoes(onAdd = { n, c -> listaItens.add(ItemCompra(contadorId++, n, c)) }, azulTexto)
            }
        }
    }
}

@Composable
fun AbaLista(lista: MutableList<ItemCompra>, nextId: () -> Int, corTema: Color) {
    var nomeItem by remember { mutableStateOf("") }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            OutlinedTextField(
                value = nomeItem,
                onValueChange = { nomeItem = it },
                label = { Text("Adicionar item...", color = Color.Gray) },
                modifier = Modifier.weight(1f),
                textStyle = TextStyle(color = Color.Black, fontSize = 18.sp, fontWeight = FontWeight.Bold),
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = corTema,
                    unfocusedBorderColor = corTema.copy(alpha = 0.5f)
                )
            )
            Spacer(Modifier.width(8.dp))
            IconButton(
                onClick = { if(nomeItem.isNotBlank()){ lista.add(ItemCompra(nextId(), nomeItem)); nomeItem = "" } },
                modifier = Modifier.size(56.dp).background(corTema, RoundedCornerShape(16.dp))
            ) { Icon(Icons.Default.Add, null, tint = Color.White) }
        }

        Spacer(Modifier.height(16.dp))

        LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            // Ordenação: Itens não pegos primeiro
            val listaOrdenada = lista.sortedBy { it.isPegue }

            items(listaOrdenada, key = { it.id }) { item ->
                ItemCardFull(
                    item = item,
                    corTema = corTema,
                    onUpdate = { novoPreco ->
                        val idx = lista.indexOfFirst { it.id == item.id }
                        if (idx != -1) lista[idx] = lista[idx].copy(preco = novoPreco)
                    },
                    onCheck = { c ->
                        val idx = lista.indexOfFirst { it.id == item.id }
                        if (idx != -1) lista[idx] = lista[idx].copy(isPegue = c)
                    },
                    onDelete = { lista.remove(item) }
                )
            }
        }
    }
}

@Composable
fun ItemCardFull(item: ItemCompra, corTema: Color, onUpdate: (String) -> Unit, onCheck: (Boolean) -> Unit, onDelete: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(2.dp),
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Checkbox(checked = item.isPegue, onCheckedChange = onCheck, colors = CheckboxDefaults.colors(checkedColor = corTema))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    item.nome,
                    fontSize = 19.sp,
                    fontWeight = FontWeight.Bold,
                    color = if(item.isPegue) Color.LightGray else Color.Black,
                    textDecoration = if(item.isPegue) TextDecoration.LineThrough else null
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Preço: R$ ", fontSize = 14.sp, color = Color.Gray)
                    // CORREÇÃO DO ERRO AQUI:
                    BasicTextField(
                        value = item.preco,
                        onValueChange = onUpdate,
                        textStyle = TextStyle(fontSize = 16.sp, fontWeight = FontWeight.Bold, color = corTema),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier
                            .width(100.dp)
                            .background(Color(0xFFF2F2F2), RoundedCornerShape(4.dp))
                            .padding(4.dp)
                    )
                }
            }

            IconButton(onClick = onDelete) { Icon(Icons.Default.Delete, null, tint = Color(0xFFFF7675)) }
        }
    }
}

@Composable
fun AbaSugestoes(onAdd: (String, Categoria) -> Unit, corTema: Color) {
    val sugestoes = listOf("Arroz", "Feijão", "Leite", "Ovos", "Pão", "Café", "Sabonete")
    Column(modifier = Modifier.fillMaxSize().padding(24.dp)) {
        Text("Sugestões Rápidas", fontWeight = FontWeight.Black, fontSize = 22.sp, color = corTema)
        Spacer(Modifier.height(16.dp))
        LazyColumn {
            items(sugestoes) { s ->
                Button(
                    onClick = { onAdd(s, Categoria.GERAL) },
                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = corTema),
                    elevation = ButtonDefaults.buttonElevation(2.dp),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(s, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.weight(1f))
                    Icon(Icons.Default.Add, null)
                }
            }
        }
    }
}