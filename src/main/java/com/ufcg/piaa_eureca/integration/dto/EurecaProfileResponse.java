package com.ufcg.piaa_eureca.integration.dto;

import java.util.List;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record EurecaProfileResponse(
    String id,
    String nome,
    String email,
    String matricula,
    String curso,
    String campus,
    List<EurecaMatriculaResponse> historico_de_matriculas
) {}