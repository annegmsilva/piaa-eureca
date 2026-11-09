package com.ufcg.piaa_eureca.integration.client;

import com.ufcg.piaa_eureca.integration.dto.EurecaTokenRequest;
import com.ufcg.piaa_eureca.integration.dto.EurecaProfileResponse;

public interface EurecaClient {

    String autenticar(EurecaTokenRequest request);

    EurecaProfileResponse consultarPerfilEureca(String token);

    boolean alunoEstaNaTurma(
        String token,
        String codigoDisciplina,
        String periodo,
        String turma
    );

}