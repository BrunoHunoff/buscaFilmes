package com.example.buscafilmes.viewmodel

import android.util.Log
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import com.example.buscafilmes.model.entity.Filme

class FilmeViewModel: ViewModel() {

    var listaFilmes = mutableStateOf(listOf<Filme>())
        private set

    fun salvarFilme(titulo: String, diretor: String) : String {

        try {
            var filme = Filme(
                listaFilmes.value.size + 1,
                titulo,
                diretor
            )

            if(listaFilmes.value.any { filmeExistente -> filmeExistente.diretor.equals(filme.diretor) && filmeExistente.titulo.equals(filme.titulo)})
            {
                return "Filme já cadastrado"
            }


        Log.d("FilmeViewModel", filme.titulo)

        listaFilmes.value += filme

        Log.d("FilmeViewModel", "Tamanho da lista: " + listaFilmes.value.size)

        } catch (e: Exception)
        {
            return e.message ?: "Erro ao cadastrar filme";
        }

        return "Filme salvo com sucesso!"
    }

    fun excluirFilme(id: Int) {
        listaFilmes.value = listaFilmes.value.filter { it.id != id }
    }

    fun atualizarFilme(id: Int, novoTitulo: String, novoDiretor: String) : String {
        if (novoTitulo.trim().isBlank() || novoDiretor.trim().isBlank()) {
            return "Erro: Título e diretor não podem ser vazios."
        }

        val filmeDuplicadoExiste = listaFilmes.value.any { filme ->
            filme.id != id &&
                    filme.titulo.equals(novoTitulo.trim(), ignoreCase = true) &&
                    filme.diretor.equals(novoDiretor.trim(), ignoreCase = true)
        }

        if (filmeDuplicadoExiste) {
            return "Erro: Já existe outro filme com este título e diretor."
        }

        listaFilmes.value = listaFilmes.value.map { filmeAtual ->
            if (filmeAtual.id == id) {
                filmeAtual.copy(titulo = novoTitulo, diretor = novoDiretor)
            } else {
                filmeAtual
            }
        }

        return "Filme atualizado com sucesso!"
    }
}