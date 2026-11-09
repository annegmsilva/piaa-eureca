
package com.ufcg.piaa_eureca.integration.dto;

public record EurecaMatriculaResponse(
    String matricula_do_estudante,
    String codigo_da_disciplina,
    String nome_da_disciplina,
    String periodo,
    String turma,
    String status,
    String tipo,
    Double media_final,
    String dispensas,
    String matricula_do_docente,
    Integer faltas
) {}
