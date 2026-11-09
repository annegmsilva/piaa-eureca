
package com.ufcg.piaa_eureca.integration.client;

import com.ufcg.piaa_eureca.integration.dto.EurecaTokenRequest;
import com.ufcg.piaa_eureca.integration.dto.EurecaTokenResponse;
import com.ufcg.piaa_eureca.integration.dto.EurecaProfileResponse;
import com.ufcg.piaa_eureca.integration.dto.EurecaMatriculaResponse;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Map;
import java.util.Objects;

@Service
public class EurecaClientImpl implements EurecaClient {

    private static final Logger log =
        LoggerFactory.getLogger(EurecaClientImpl.class);

    private static final String EURECA_HEADER_TOKEN =
        "token-de-autenticacao";

    private final RestClient restClient;
    private final String eurecaTokenUrl;
    private final String eurecaProfileUrl;

    public EurecaClientImpl(
        RestClient eurecaRestClient,
        @Value("${eureca.url.tokens}") String eurecaTokenUrl,
        @Value("${eureca.url.profile}") String eurecaProfileUrl
    ) {
        this.restClient = eurecaRestClient;
        this.eurecaTokenUrl = eurecaTokenUrl;
        this.eurecaProfileUrl = eurecaProfileUrl;
    }

    @Override
    public String autenticar(EurecaTokenRequest request) {
        try {
            EurecaTokenResponse response = restClient.post()
                .uri(eurecaTokenUrl)
                .contentType(MediaType.APPLICATION_JSON)
                .accept(MediaType.APPLICATION_JSON)
                .body(Map.of(
                    "credentials",
                    Map.of(
                        "username", request.usuario(),
                        "password", request.senha()
                    )
                ))
                .retrieve()
                .onStatus(
                    status -> status.value() == HttpStatus.UNAUTHORIZED.value(),
                    (req, res) -> {
                        throw new ResponseStatusException(
                            HttpStatus.UNAUTHORIZED,
                            "Credenciais inválidas."
                        );
                    }
                )
                .onStatus(
                    HttpStatusCode::isError,
                    (req, res) -> {
                        throw new ResponseStatusException(
                            HttpStatus.BAD_GATEWAY,
                            "Erro ao comunicar com o provedor de identidade."
                        );
                    }
                )
                .body(EurecaTokenResponse.class);

            if (response == null ||
                response.token() == null ||
                response.token().isBlank()) {
                throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Credenciais inválidas."
                );
            }

            return response.token();

        } catch (ResponseStatusException ex) {
            throw ex;
        } catch (Exception ex) {
            log.error("Erro ao autenticar na Eureca", ex);
            throw new ResponseStatusException(
                HttpStatus.BAD_GATEWAY,
                "Erro ao comunicar com o provedor de autenticação."
            );
        }
    }

    @Override
    public EurecaProfileResponse consultarPerfilEureca(String eurecaToken) {
        try {
            EurecaProfileResponse perfil = restClient.get()
                .uri(eurecaProfileUrl)
                .header(EURECA_HEADER_TOKEN, eurecaToken)
                .retrieve()
                .onStatus(
                    HttpStatusCode::isError,
                    (req, res) -> {
                        throw new ResponseStatusException(
                            HttpStatus.BAD_GATEWAY,
                            "Erro ao obter perfil institucional."
                        );
                    }
                )
                .body(EurecaProfileResponse.class);

            if (perfil == null) {
                throw new ResponseStatusException(
                    HttpStatus.BAD_GATEWAY,
                    "Perfil institucional indisponível na Eureca."
                );
            }

            return perfil;

        } catch (ResponseStatusException ex) {
            throw ex;
        } catch (Exception ex) {
            log.error("Erro ao consultar perfil na Eureca", ex);
            throw new ResponseStatusException(
                HttpStatus.BAD_GATEWAY,
                "Erro ao obter perfil institucional."
            );
        }
    }

    @Override
    public boolean alunoEstaNaTurma(String eurecaToken, String codigoDisciplina, String periodo, String turma) {
        EurecaProfileResponse perfil = consultarPerfilEureca(eurecaToken);

        List<EurecaMatriculaResponse> matriculas =
            perfil.historico_de_matriculas();

        if (matriculas == null || matriculas.isEmpty()) {
            return false;
        }

        return matriculas.stream().anyMatch(matricula ->
            Objects.equals(
                matricula.codigo_da_disciplina(),
                codigoDisciplina
            )
            && Objects.equals(matricula.periodo(), periodo)
            && Objects.equals(matricula.turma(), turma)
        );
    }
}
