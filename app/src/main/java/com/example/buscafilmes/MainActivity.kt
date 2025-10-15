package com.example.buscafilmes

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.buscafilmes.model.entity.Filme
import com.example.buscafilmes.ui.theme.BuscaFilmesTheme
import com.example.buscafilmes.viewmodel.FilmeViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            BuscaFilmesTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    MainScreen()
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen() {

    var titulo by remember { mutableStateOf("") }
    var diretor by remember { mutableStateOf("") }
    var id by remember { mutableStateOf(0) }
    var textoBotao by remember { mutableStateOf("Salvar") }
    var modoEditar by remember { mutableStateOf(false) }

    val filmeViewModel: FilmeViewModel = viewModel()
    val listaFilmes by filmeViewModel.listaFilmes
    val context = LocalContext.current
    val focusManager = LocalFocusManager.current

    var mostrarCaixaDialogo by remember { mutableStateOf(false) }
    var filmeParaExcluir by remember { mutableStateOf<Filme?>(null) }

    if (mostrarCaixaDialogo && filmeParaExcluir != null) {
        ExcluirFilme(
            onConfirm = {
                filmeViewModel.excluirFilme(filmeParaExcluir!!.id)
                mostrarCaixaDialogo = false
                filmeParaExcluir = null
            },
            onDismiss = {
                mostrarCaixaDialogo = false
                filmeParaExcluir = null
            }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Text(
            text = "Catálogo de Filmes",
            style = MaterialTheme.typography.titleLarge,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        OutlinedTextField(
            value = titulo,
            onValueChange = { titulo = it },
            modifier = Modifier.fillMaxWidth(),
            label = { Text(text = "Título") }
        )

        OutlinedTextField(
            value = diretor,
            onValueChange = { diretor = it },
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp),
            label = { Text(text = "Diretor") }
        )

        Button(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 16.dp, bottom = 24.dp),
            onClick = {
                val retorno = if (modoEditar) {
                    filmeViewModel.atualizarFilme(id, titulo, diretor)
                } else {
                    filmeViewModel.salvarFilme(titulo, diretor)
                }

                Toast.makeText(context, retorno, Toast.LENGTH_SHORT).show()

                if (!retorno.contains("Erro")) {
                    titulo = ""
                    diretor = ""
                    modoEditar = false
                    textoBotao = "Salvar"
                    focusManager.clearFocus()
                }
            }) {
            Text(text = textoBotao)
        }

        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(listaFilmes) { filme ->
                FilmeItem(
                    filme = filme,
                    onEditarClick = {
                        modoEditar = true
                        id = filme.id
                        titulo = filme.titulo
                        diretor = filme.diretor
                        textoBotao = "Atualizar"
                    },
                    onExcluirClick = {
                        filmeParaExcluir = filme
                        mostrarCaixaDialogo = true
                    }
                )
            }
        }
    }
}

@Composable
fun FilmeItem(
    filme: Filme,
    onEditarClick: () -> Unit,
    onExcluirClick: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = filme.titulo,
                style = MaterialTheme.typography.titleMedium
            )
            Text(
                text = "Diretor: ${filme.diretor}",
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(top = 4.dp)
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 16.dp),
                horizontalArrangement = Arrangement.End
            ) {
                TextButton(
                    onClick = onExcluirClick,
                    colors = ButtonDefaults.textButtonColors(
                        contentColor = MaterialTheme.colorScheme.error
                    )
                ) {
                    Text(text = "Excluir")
                }
                Button(onClick = onEditarClick) {
                    Text(text = "Editar")
                }
            }
        }
    }
}

@Composable
fun ExcluirFilme(onConfirm: () -> Unit, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(text = "Confirmar Exclusão") },
        text = { Text(text = "Tem certeza que deseja excluir este filme?") },
        confirmButton = {
            Button(
                onClick = onConfirm,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.error
                )
            ) {
                Text(text = "Sim, Excluir")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(text = "Cancelar")
            }
        }
    )
}