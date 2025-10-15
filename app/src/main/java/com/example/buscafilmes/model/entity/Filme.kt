package com.example.buscafilmes.model.entity

import java.lang.IllegalArgumentException

data class Filme(
    var id: Int,
    var titulo: String,
    var diretor: String
) {
    init {
        if (titulo.trim().isBlank()) {
            throw IllegalArgumentException("O título não pode ser vazio.")
        }
        if (diretor.trim().isBlank()) {
            throw IllegalArgumentException("O diretor não pode ser vazio.")
        }
    }

}