package com.mycompany.bd2.censoia.model;

import java.util.List;

// Versão do Murilo (comentada): public record Resultado(List<String> colunas, List<List<String>> linhas) {
// Versão da Sarah (ativa, com o campo truncado):
public record Resultado(List<String> colunas, List<List<String>> linhas, boolean truncado) {
}