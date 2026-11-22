package com.mycompany.bd2.censoia.model;

import java.util.List;

public record Resultado(List<String> colunas, List<List<String>> linhas) {
}