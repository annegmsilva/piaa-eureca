package com.ufcg.piaa_eureca;

import com.ufcg.piaa_eureca.integration.client.*;
import com.ufcg.piaa_eureca.integration.dto.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;
import org.springframework.web.server.ResponseStatusException;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.*;
import static org.springframework.test.web.client.response.MockRestResponseCreators.*;

class EurecaClientImplTest {

    private static final String TOKEN_URL =
        "https://eureca-teste.com/tokens";

    private static final String PROFILE_URL =
        "https://eureca-teste.com/profile";

    private RestClient restClient;
    private MockRestServiceServer mockServer;
    private EurecaClientImpl eurecaClient;

    @BeforeEach
    void configurar() {
        RestClient.Builder builder = RestClient.builder();

        mockServer = MockRestServiceServer
            .bindTo(builder)
            .build();

        restClient = builder.build();

        eurecaClient = new EurecaClientImpl(
            restClient,
            TOKEN_URL,
            PROFILE_URL
        );
    }

    @Test
    void deveAutenticarComSucesso() {
        mockServer.expect(requestTo(TOKEN_URL))
            .andExpect(method(HttpMethod.POST))
            .andExpect(content().json("""
                {
                    "credentials": {
                        "username": "aluno",
                        "password": "senha123"
                    }
                }
                """))
            .andRespond(withSuccess("""
                {
                    "token": "token-teste"
                }
                """, MediaType.APPLICATION_JSON));

        EurecaTokenRequest request =
            new EurecaTokenRequest("aluno", "senha123");

        String token = eurecaClient.autenticar(request);

        assertEquals("token-teste", token);

        mockServer.verify();
    }

    @Test
    void deveRetornarErroQuandoCredenciaisForemInvalidas() {
        mockServer.expect(requestTo(TOKEN_URL))
            .andExpect(method(HttpMethod.POST))
            .andRespond(withUnauthorizedRequest());

        EurecaTokenRequest request =
            new EurecaTokenRequest("aluno", "senha-errada");

        ResponseStatusException exception = assertThrows(
            ResponseStatusException.class,
            () -> eurecaClient.autenticar(request)
        );

        assertEquals(401, exception.getStatusCode().value());

        mockServer.verify();
    }

    @Test
    void deveConsultarPerfilComSucesso() {
        mockServer.expect(requestTo(PROFILE_URL))
            .andExpect(method(HttpMethod.GET))
            .andExpect(header(
                "token-de-autenticacao",
                "token-teste"
            ))
            .andRespond(withSuccess("""
                {
                    "historico_de_matriculas": [
                        {
                            "matricula_do_estudante": "124110731",
                            "codigo_da_disciplina": "1305219",
                            "nome_da_disciplina": "DIREITO E CIDADANIA",
                            "periodo": "2024.1",
                            "turma": "02",
                            "status": "Aprovado",
                            "tipo": "Obrigatória Da Grade",
                            "media_final": 9.3,
                            "dispensas": null
                        }
                    ]
                }
                """, MediaType.APPLICATION_JSON));

        var perfil = eurecaClient.consultarPerfilEureca(
            "token-teste"
        );

        assertNotNull(perfil);
        assertNotNull(perfil.historico_de_matriculas());
        assertEquals(
            1,
            perfil.historico_de_matriculas().size()
        );

        mockServer.verify();
    }

    @Test
    void deveRetornarTrueQuandoAlunoEstaNaTurma() {
        mockServer.expect(requestTo(PROFILE_URL))
            .andExpect(method(HttpMethod.GET))
            .andExpect(header(
                "token-de-autenticacao",
                "token-teste"
            ))
            .andRespond(withSuccess("""
                {
                    "historico_de_matriculas": [
                        {
                            "matricula_do_estudante": "124110731",
                            "codigo_da_disciplina": "1305219",
                            "nome_da_disciplina": "DIREITO E CIDADANIA",
                            "periodo": "2024.1",
                            "turma": "02",
                            "status": "Aprovado",
                            "tipo": "Obrigatória Da Grade",
                            "media_final": 9.3,
                            "dispensas": null
                        }
                    ]
                }
                """, MediaType.APPLICATION_JSON));

        boolean resultado = eurecaClient.alunoEstaNaTurma(
            "token-teste",
            "1305219",
            "2024.1",
            "02"
        );

        assertTrue(resultado);

        mockServer.verify();
    }

    @Test
    void deveRetornarFalseQuandoAlunoNaoEstaNaTurma() {
        mockServer.expect(requestTo(PROFILE_URL))
            .andExpect(method(HttpMethod.GET))
            .andRespond(withSuccess("""
                {
                    "historico_de_matriculas": [
                        {
                            "matricula_do_estudante": "124110731",
                            "codigo_da_disciplina": "1305219",
                            "nome_da_disciplina": "DIREITO E CIDADANIA",
                            "periodo": "2024.1",
                            "turma": "02",
                            "status": "Aprovado",
                            "tipo": "Obrigatória Da Grade",
                            "media_final": 9.3,
                            "dispensas": null
                        }
                    ]
                }
                """, MediaType.APPLICATION_JSON));

        boolean resultado = eurecaClient.alunoEstaNaTurma(
            "token-teste",
            "9999999",
            "2024.1",
            "01"
        );

        assertFalse(resultado);

        mockServer.verify();
    }
}

